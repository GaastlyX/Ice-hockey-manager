import random
import uuid
from threading import Lock

from locust import HttpUser, task, between
from locust.clients import HttpSession

JWT_TOKEN = input("Enter a valid JWT Bearer token (from http://localhost:8090/swagger-ui.html):")
lock = Lock()

class WebsiteUser(HttpUser):
    wait_time = between(0.05, 0.2)
    host = "http://localhost:8080"

    def on_start(self):
        headers = {
            "Authorization": f"Bearer {JWT_TOKEN}",
            "Content-Type": "application/json"
        }

        self.core_service = HttpSession(
            base_url="http://localhost:8080",
            request_event=self.environment.events.request,
            user=self
        )
        self.core_service.headers.update(headers)

        self.history_service = HttpSession(
            base_url="http://localhost:8082",
            request_event=self.environment.events.request,
            user=self
        )
        self.history_service.headers.update(headers)

        self.player_ids = []
        self.team_ids = []

        league_resp = self.core_service.get("/api/leagues/latest", name="GET /api/leagues/latest")
        self.league_id = league_resp.json().get("id") if league_resp.status_code == 200 else None

        self.refresh_data()

    # =========================================================
    # HELPERS
    # =========================================================

    def refresh_data(self):
        players_resp = self.core_service.get("/api/players", name="GET /api/players")
        if players_resp.status_code == 200:
            try:
                self.player_ids = [p["id"] for p in players_resp.json()]
            except Exception:
                self.player_ids = []

        if self.league_id:
            standings_resp = self.core_service.get(
                f"/api/leagues/{self.league_id}/standings",
                name="GET /api/leagues/:id/standings"
            )
            if standings_resp.status_code == 200:
                try:
                    self.team_ids = [s["teamId"] for s in standings_resp.json()]
                except Exception:
                    self.team_ids = []

    def random_player_id(self):
        if not self.player_ids:
            self.refresh_data()
        return random.choice(self.player_ids) if self.player_ids else None

    def random_team_id(self):
        return random.choice(self.team_ids) if self.team_ids else None

    # =========================================================
    # SHOWCASE TASKS
    # =========================================================

    @task(5)
    def get_all_players(self):
        self.core_service.get("/api/players", name="GET /api/players")

    @task(3)
    def get_player_by_id(self):
        player_id = self.random_player_id()
        if not player_id:
            return
        self.core_service.get(f"/api/players/{player_id}", name="GET /api/players/:id")

    @task(2)
    def get_player_rating(self):
        player_id = self.random_player_id()
        if not player_id:
            return
        self.core_service.get(f"/api/players/{player_id}/rating", name="GET /api/players/:id/rating")

    @task(2)
    def get_top_players(self):
        positions = ["GOALKEEPER", "DEFENDER", "FORWARD"]
        params = {
            "position": random.choice(positions),
            "limit": random.randint(5, 20)
        }
        self.core_service.get("/api/players/top", params=params, name="GET /api/players/top")

    @task(1)
    def create_player(self):
        first_names = ["Connor", "David", "Martin", "Jakub", "Sidney"]
        last_names = ["McDavid", "Pastrnak", "Necas", "Krejci", "Crosby"]
        positions = ["GOALKEEPER", "DEFENDER", "FORWARD"]

        payload = {
            "name": f"{random.choice(first_names)} {random.choice(last_names)}",
            "nationality": random.choice(["Canadian", "Czech", "Swedish", "Finnish"]),
            "position": random.choice(positions),
            "age": random.randint(18, 38),
            "shootingAccuracy": random.randint(50, 100),
            "speed": random.randint(50, 100),
            "endurance": random.randint(50, 100),
            "defensiveAbility": random.randint(50, 100),
            "currentForm": random.randint(50, 100),
            "salary": 500000
        }

        response = self.core_service.post("/api/players", json=payload, name="POST /api/players")
        if response.status_code in [200, 201]:
            try:
                self.player_ids.append(response.json()["id"])
            except Exception:
                pass

    @task(1)
    def update_player(self):
        player_id = self.random_player_id()
        if not player_id:
            return

        payload = {
            "shootingAccuracy": random.randint(60, 100),
            "speed": random.randint(60, 100),
            "endurance": random.randint(60, 100),
            "defensiveAbility": random.randint(60, 100),
            "currentForm": random.randint(60, 100)
        }
        self.core_service.put(f"/api/players/{player_id}", json=payload, name="PUT /api/players/:id")

    @task(1)
    def get_free_agents(self):
        self.core_service.get("/api/teams/free-agents", name="GET /api/teams/free-agents")

    @task(1)
    def create_team(self):
        city_names = ["Prague", "Brno", "Ostrava", "Toronto", "Boston"]
        mascots = ["Wolves", "Bears", "Falcons", "Titans", "Knights"]

        payload = {
            "name": f"{random.choice(city_names)} {random.choice(mascots)}",
            "initialBudget": 5000000
        }

        response = self.core_service.post("/api/teams", json=payload, name="POST /api/teams")
        if response.status_code in [200, 201]:
            try:
                self.team_ids.append(response.json()["id"])
            except Exception:
                pass

    @task(1)
    def get_league_standings(self):
        self.core_service.get(
            f"/api/leagues/{self.league_id}/standings",
            name="GET /api/leagues/:id/standings"
        )

    @task(1)
    def get_matches_by_league(self):
        self.core_service.get(
            f"/api/matches/league/{self.league_id}",
            name="GET /api/matches/league/:leagueId"
        )

    # =========================================================
    # HISTORY SERVICE SHOWCASE TASKS
    # =========================================================

    @task(3)
    def get_all_transfers(self):
        self.history_service.get("/api/history/transfers", name="GET /api/history/transfers")

    @task(2)
    def get_transfers_by_team(self):
        team_id = self.random_team_id()
        if not team_id:
            return
        self.history_service.get(
            f"/api/history/transfers/team/{team_id}",
            name="GET /api/history/transfers/team/:teamId"
        )

    @task(2)
    def get_transfers_by_player(self):
        player_id = self.random_player_id()
        if not player_id:
            return
        self.history_service.get(
            f"/api/history/transfers/player/{player_id}",
            name="GET /api/history/transfers/player/:playerId"
        )

    @task(2)
    def get_team_stats(self):
        team_id = self.random_team_id()
        if not team_id:
            return
        self.history_service.get(
            f"/api/history/teams/{team_id}/stats",
            name="GET /api/history/teams/:teamId/stats"
        )

    @task(1)
    def get_head_to_head_stats(self):
        team_id = self.random_team_id()
        if not team_id or len(self.team_ids) < 2:
            return
        opponent_id = random.choice([t for t in self.team_ids if t != team_id])
        self.history_service.get(
            f"/api/history/teams/{team_id}/stats/vs/{opponent_id}",
            name="GET /api/history/teams/:teamId/stats/vs/:opponentId"
        )

    @task(2)
    def get_team_match_history(self):
        team_id = self.random_team_id()
        if not team_id:
            return
        self.history_service.get(
            f"/api/history/teams/{team_id}/matches",
            name="GET /api/history/teams/:teamId/matches"
        )

    @task(1)
    def get_head_to_head_matches(self):
        team_id = self.random_team_id()
        if not team_id or len(self.team_ids) < 2:
            return
        opponent_id = random.choice([t for t in self.team_ids if t != team_id])
        self.history_service.get(
            f"/api/history/teams/{team_id}/matches/vs/{opponent_id}",
            name="GET /api/history/teams/:teamId/matches/vs/:opponentId"
        )

    # =========================================================
    # COMPLEX MULTI-STEP WORKFLOWS
    # =========================================================

    @task(2)
    def complete_team_management_workflow(self):
        """
        Multi-step workflow: Create a team, assign multiple players,
        retrieve free agents, then check team standings.
        Simulates a manager building and managing a team roster.
        """
        city_names = ["Prague", "Brno", "Ostrava", "Toronto", "Boston"]
        mascots = ["Wolves", "Bears", "Falcons", "Titans", "Knights"]

        create_team_response = self.core_service.post(
            "/api/teams",
            json={
                "name": f"{random.choice(city_names)} {random.choice(mascots)}",
                "initialBudget": 5000000
            },
            name="POST /api/teams (workflow)"
        )

        if create_team_response.status_code not in [200, 201]:
            return

        try:
            team_id = create_team_response.json().get("id")
        except Exception:
            return

        if not team_id:
            return

        positions = ["GOALKEEPER", "DEFENDER", "FORWARD"]
        first_names = ["Connor", "David", "Martin", "Jakub", "Sidney"]
        last_names = ["McDavid", "Pastrnak", "Necas", "Krejci", "Crosby"]

        for _ in range(3):
            player_response = self.core_service.post(
                "/api/players",
                json={
                    "name": f"{random.choice(first_names)} {random.choice(last_names)}",
                    "nationality": random.choice(["Canadian", "Czech", "Swedish", "Finnish"]),
                    "position": random.choice(positions),
                    "age": random.randint(20, 35),
                    "shootingAccuracy": random.randint(65, 95),
                    "speed": random.randint(65, 95),
                    "endurance": random.randint(65, 95),
                    "defensiveAbility": random.randint(65, 95),
                    "currentForm": random.randint(65, 95),
                    "salary": 500000
                },
                name="POST /api/players (workflow)"
            )

            if player_response.status_code not in [200, 201]:
                continue

            try:
                player_id = player_response.json().get("id")
            except Exception:
                continue

            self.core_service.post(
                "/api/teams/players/add",
                json={"teamId": team_id, "playerId": player_id},
                name="POST /api/teams/players/add (workflow)"
            )

        self.core_service.get("/api/teams/free-agents", name="GET /api/teams/free-agents (workflow)")
        self.core_service.get(
            f"/api/leagues/{self.league_id}/standings",
            name="GET /api/leagues/:id/standings (workflow)"
        )

        if team_id not in self.team_ids:
            self.team_ids.append(team_id)

    @task(1)
    def complete_match_simulation_workflow(self):
        """
        Multi-step workflow: Schedule a match, record its result,
        then query detailed history and statistics via history service.
        Simulates the complete match lifecycle from scheduling to analysis.
        """
        # There would be only 1 (or only a few) league admins in the system
        if not lock.acquire(False):
            return
        try:
            # Prerequisites: need at least 2 teams
            if len(self.team_ids) < 2:
                self.refresh_data()
                if len(self.team_ids) < 2:
                    return

            # Step 1: Finish current league (start it first if still PENDING)
            latest_resp = self.core_service.get("/api/leagues/latest", name="GET /api/leagues/latest (workflow)")
            if latest_resp.status_code == 200:
                state = latest_resp.json().get("state")
                if state == "PENDING":
                    self.core_service.post("/api/leagues/start", name="POST /api/leagues/start (workflow)")
                if state in ("PENDING", "ACTIVE"):
                    self.core_service.post("/api/leagues/finish", name="POST /api/leagues/finish (workflow)")

            new_league_payload = {
                "name": f"Season {random.randint(2026, 2027)}",
                "settings": {
                    "salaryCap": 82500000,
                    "minRosterSize": 18,
                    "maxRosterSize": 25,
                    "transferWindowStart": "2026-01-01",
                    "transferWindowEnd": "2026-02-01"
                }
            }

            create_league_response = self.core_service.post(
                "/api/leagues",
                json=new_league_payload,
                name="POST /api/leagues (workflow)"
            )

            if create_league_response.status_code not in [200, 201]:
                return

            try:
                new_league = create_league_response.json()
                league_id = new_league.get("id")
                self.league_id = league_id
            except Exception:
                return

            if not league_id:
                return

            # Step 2: Select two different teams
            home_team = random.choice(self.team_ids)
            away_team = random.choice([t for t in self.team_ids if t != home_team])

            # Step 3: Enroll teams
            self.core_service.post(
                f"/api/leagues/{league_id}/teams/{home_team}",
                name="POST /api/leagues/:leagueId/teams/:teamId (workflow)"
            )
            self.core_service.post(
                f"/api/leagues/{league_id}/teams/{away_team}",
                name="POST /api/leagues/:leagueId/teams/:teamId (workflow)"
            )

            # Step 4: Start the league to trigger match scheduling and simulation
            self.core_service.post("/api/leagues/start", name="POST /api/leagues/start (workflow)")

            match_response = self.core_service.get(
                f"/api/matches/league/{league_id}",
                name="GET /api/matches/league/:leagueId (workflow)"
            )
            if match_response.status_code != 200:
                return

            try:
                matches = match_response.json()
                match_id = matches[0].get("id") if isinstance(matches, list) and len(matches) > 0 else None
            except Exception:
                return

            if not match_id:
                return

            # Step 5: Query history for home team
            self.history_service.get(
                f"/api/history/teams/{home_team}/matches",
                name="GET /api/history/teams/:teamId/matches (workflow)"
            )

            # Step 6: Get match statistics between the two teams
            self.history_service.get(
                f"/api/history/teams/{home_team}/stats/vs/{away_team}",
                name="GET /api/history/teams/:teamId/stats/vs/:opponentId (workflow)"
            )
        finally:
            lock.release()
