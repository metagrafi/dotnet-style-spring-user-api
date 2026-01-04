package cortex.user.api.commands;

import cortex.user.api.DTOs.UserDto;
import cortex.user.api.mediator.Request;

public record DeleteUserCommand(
    Long id,
    String username,
    String email
) implements Request<UserDto> {}