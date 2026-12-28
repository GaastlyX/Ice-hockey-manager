package cz.muni.fi.pa165.icehockeymanager.user.dto;

import cz.muni.fi.pa165.icehockeymanager.user.domain.UserRole;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

@Schema(description = "Application user profile")
public record UserDto(

        @Schema(description = "Unique user ID")
        UUID id,

        @Schema(description = "Login username", example = "manager_lions")
        String username,

        @Schema(description = "User email address", example = "manager@example.com")
        String email,

        @Schema(description = "User role: ADMIN or MANAGER")
        UserRole role
) {
}
