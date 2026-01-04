package cortex.user.api.DTOs;

import java.util.Set;

public record UserDto(
        Long id,
        String username,
        String email,
        Set<GroupDto> groups) { }