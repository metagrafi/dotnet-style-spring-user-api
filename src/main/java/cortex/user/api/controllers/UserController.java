package cortex.user.api.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import cortex.user.api.DTOs.TokenDto;
import cortex.user.api.DTOs.UserDto;
import cortex.user.api.commands.CreateUserCommand;
import cortex.user.api.commands.LoginCommand;
import cortex.user.api.mediator.Mediator;
import cortex.user.api.queries.ObjectPageResult;
import cortex.user.api.queries.UsersPaginatedQuery;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequestMapping("/api/users")
public class UserController {
    
    private final Mediator mediator;
    public UserController(Mediator mediator) {
        this.mediator = mediator;
    }

    @PostMapping("/create")
    public ResponseEntity<UserDto> create(@Valid @RequestBody CreateUserCommand command) {
        UserDto saved = mediator.send(command);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @GetMapping
    public ResponseEntity<ObjectPageResult<UserDto>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        UsersPaginatedQuery query = new UsersPaginatedQuery(page, size);

        return ResponseEntity.ok(mediator.send(query));
    }

    @PostMapping("/token")
    public ResponseEntity<TokenDto> login(@Valid @RequestBody LoginCommand command) {
        TokenDto saved = mediator.send(command);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }
}
