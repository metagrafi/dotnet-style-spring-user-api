package cortex.user.api.commands;

import java.util.Set;

import cortex.user.api.DTOs.UserDto;
import cortex.user.api.mediator.Request;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;

public record CreateUserCommand(
        @NotBlank 
        @Size(min = 4, message = "Username must be at least 4 characters long") 
        @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "Username must not contain special characters") 
        String username,

        @NotBlank @Size(min = 8, message = "Password must be at least 8 characters long") 
        @Pattern(regexp = "^(?=.*[A-Z])(?=.*\\d)(?=.*[!@#$%^&*()_+=\\-\\[\\]{};':\"\\\\|,.<>/?]).{8,}$", message = "Password must contain at least: 8 characters, one uppercase letter, one digit, one special character") 
        String password,

        @NotBlank @Email(message = "Email should be valid") 
        String email,

        @NotEmpty(message = "At least one group must be specified") 
        Set<String> groups) implements Request<UserDto> {
}
