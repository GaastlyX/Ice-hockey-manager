package cz.muni.fi.pa165.icehockeymanager.common.event;

import java.io.Serializable;
import java.util.UUID;

public record PlayerStatLine(UUID playerId, UUID teamId, int goals, int assists) implements Serializable {}