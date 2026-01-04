package cortex.user.api.commands;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import cortex.user.api.DTOs.TokenDto;
import cortex.user.api.domain.Group;
import cortex.user.api.domain.User;
import cortex.user.api.exceptions.BadRequestException;
import cortex.user.api.exceptions.NotFoundException;
import cortex.user.api.mediator.RequestHandler;
import cortex.user.api.repositories.UserRepository;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;

import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;

@Component
@RequiredArgsConstructor
public class LoginCommandHandler implements RequestHandler<LoginCommand, TokenDto> {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${jwt.secret}")
    private String secret;

    @Override
    public TokenDto handle(LoginCommand command) {
        User user = userRepository.findByUsername(command.username())
                .orElseThrow(() -> new NotFoundException("Invalid username or password"));
        // 1. Validate password
        if (!passwordEncoder.matches(command.password(), user.getPassword())) {
            throw new BadRequestException("Invalid username or password");
        }
        // 2. Extract groups from user
        List<String> groups = user.getGroups()
                .stream()
                .map(Group::getName)
                .toList();
        // 3. Build JWT
        var token = Jwts.builder()
                .setSubject(command.username())
                .claim("auth", String.join(",", groups)) // your groups claim
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + 86400000)) // 24 hours
                .signWith(Keys.hmacShaKeyFor(secret.getBytes()), SignatureAlgorithm.HS256)
                .compact();
        return new TokenDto(token);

    }

}
