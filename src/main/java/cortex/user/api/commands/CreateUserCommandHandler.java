package cortex.user.api.commands;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import cortex.user.api.AppMapper;
import cortex.user.api.DTOs.UserDto;
import cortex.user.api.domain.User;
import cortex.user.api.exceptions.NotFoundException;
import cortex.user.api.mediator.RequestHandler;
import cortex.user.api.repositories.GroupRepository;
import cortex.user.api.repositories.UserRepository;

@Component
public class CreateUserCommandHandler
        implements RequestHandler<CreateUserCommand, UserDto> {

    private final UserRepository userRepository;
    private final GroupRepository groupRepository;
    private final PasswordEncoder passwordEncoder;
    private final AppMapper mapper;

    public CreateUserCommandHandler(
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
    public UserDto handle(CreateUserCommand command) {
        User user = new User();
        // username must be unique, but we rely on DB constraint to enforce it
        user.setUsername(command.username());
        // email must be unique, but we rely on DB constraint to enforce it
        user.setEmail(command.email());
        user.setPassword(passwordEncoder.encode(command.password()));
        user.setGroups(command.groups().stream()
                .map(groupName -> groupRepository.findByName(groupName)
                        .orElseThrow(() -> new NotFoundException("Group not found: " + groupName)))
                .collect(java.util.stream.Collectors.toSet()));

        var saved = userRepository.save(user);
        return mapper.toDto(saved);
    }
}
