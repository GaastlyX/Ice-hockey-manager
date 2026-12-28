package cz.muni.fi.pa165.icehockeymanager.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Request payload for registering a new user")
public record RegisterUserRequest(

        @Schema(description = "Login username", example = "manager_bears")
        @NotBlank
        @Size(max = 50)
        String username,

        @Schema(description = "Plain-text password (will be BCrypt-encoded)", example = "s3cr3t!")
        @NotBlank
        @Size(min = 6, max = 72)
        String password,

        @Schema(description = "Email address", example = "manager@example.com")
        @NotBlank
        @Email
        String email
) {
}