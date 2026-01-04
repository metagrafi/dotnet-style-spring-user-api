package cortex.user.api.commands;

import java.util.HashSet;
import java.util.Set;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import cortex.user.api.AppMapper;
import cortex.user.api.DTOs.UserDto;
import cortex.user.api.mediator.RequestHandler;
import cortex.user.api.repositories.GroupRepository;
import cortex.user.api.repositories.UserRepository;
import cortex.user.api.domain.User;
import cortex.user.api.exceptions.NotFoundException;
import cortex.user.api.domain.Group;

@Component
public class UpdateUserCommandHandler
        implements RequestHandler<UpdateUserCommand, UserDto> {

    private final UserRepository userRepository;
    private final GroupRepository groupRepository;
    private final PasswordEncoder passwordEncoder;
    private final AppMapper mapper;

    public UpdateUserCommandHandler(
            UserRepository userRepository,
            GroupRepository groupRepository,
            PasswordEncoder passwordEncoder,
            AppMapper mapper) {
        this.userRepository = userRepository;
        this.mapper = mapper;
        this.groupRepository = groupRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public UserDto handle(UpdateUserCommand command) {
        User user = userRepository.findByUsername(command.username())
                .orElseThrow(() -> new NotFoundException("User not found: " + command.username()));
        user.setUsername(command.username());
        user.setEmail(command.email());
        user.setPassword(passwordEncoder.encode(command.password()));
        Set<Group> mergedGroups = new HashSet<>(user.getGroups());
        if (command.groups() != null) {
            for (String groupName : command.groups()) {
                Group group = groupRepository.findByName(groupName)
                        .orElseThrow(() -> new NotFoundException("Group not found: " + groupName));
                mergedGroups.add(group);
            }
        }
        user.setGroups(mergedGroups);
        var saved = userRepository.save(user);
        return mapper.toDto(saved);
    }

}
