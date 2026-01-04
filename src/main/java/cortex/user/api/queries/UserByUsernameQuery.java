package cortex.user.api.queries;

import cortex.user.api.DTOs.UserDto;
import cortex.user.api.mediator.Request;

public record UserByUsernameQuery (
        String username
) implements Request<UserDto> {}