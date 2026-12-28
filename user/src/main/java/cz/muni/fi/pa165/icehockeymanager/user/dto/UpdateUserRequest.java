package cz.muni.fi.pa165.icehockeymanager.user.dto;

import cz.muni.fi.pa165.icehockeymanager.user.domain.UserRole;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Request payload for updating a user")
public record UpdateUserRequest(

        @Schema(description = "New email address", example = "new@example.com")
        @NotBlank
        @Email
        String email,

        @Schema(description = "User role", example = "ADMIN")
        @NotNull
        UserRole role
) {
}
