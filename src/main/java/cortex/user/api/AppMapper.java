package cortex.user.api;


import java.util.Set;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import cortex.user.api.DTOs.GroupDto;
import cortex.user.api.DTOs.UserDto;
import cortex.user.api.domain.Group;
import cortex.user.api.domain.User;

@Mapper(componentModel = "spring")
public interface AppMapper {

    // Entity → DTO
    @Mapping(target = "groups", source = "groups")
    UserDto toDto(User user);

    // Group → GroupDto (ignore users to avoid recursion!)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    GroupDto toDto(Group group);

    Set<GroupDto> toGroupDtos(Set<Group> groups);
}