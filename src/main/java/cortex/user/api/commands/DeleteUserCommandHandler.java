package cortex.user.api.commands;


import org.springframework.stereotype.Component;

import cortex.user.api.AppMapper;
import cortex.user.api.DTOs.UserDto;
import cortex.user.api.domain.User;
import cortex.user.api.exceptions.BadRequestException;
import cortex.user.api.exceptions.NotFoundException;
import cortex.user.api.mediator.RequestHandler;
import cortex.user.api.repositories.UserRepository;

@Component
public class DeleteUserCommandHandler 
implements RequestHandler<DeleteUserCommand, UserDto> {

    private final UserRepository userRepository;
    private final AppMapper mapper;
    public DeleteUserCommandHandler(
            UserRepository userRepository,
            AppMapper mapper) {
        this.userRepository = userRepository;
        this.mapper = mapper;
    }
    @Override
    public UserDto handle(DeleteUserCommand command) {
        User user;
        if (command.id() != null) {
            // find by id
            user = userRepository.findById(command.id())
            .orElseThrow(()-> new NotFoundException("User not found with id: " + command.id()));
        } else if (command.username() != null) {
            // find by username
            user = userRepository.findByUsername(command.username())
            .orElseThrow(() -> new NotFoundException("User not found with username: " + command.username()));
        } else if (command.email() != null) {
            // find by email
            user = userRepository.findByEmail(command.email())
            .orElseThrow(() -> new NotFoundException("User not found with email: " + command.email()));
        } else {
            throw new BadRequestException("At least one identifier must be provided");
        }
        userRepository.delete(user);
        return mapper.toDto(user);
    }
    
}
