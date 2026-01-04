
package cortex.user.api.queries;

import jakarta.validation.constraints.Min;

import cortex.user.api.DTOs.UserDto;
import cortex.user.api.mediator.Request;

public record UsersPaginatedQuery(
        @Min(value = 0, message = "Page must be >= 0")
        int page,
        @Min(value = 1, message = "Size must be > 0")
        int size
) implements Request<ObjectPageResult<UserDto>> {}