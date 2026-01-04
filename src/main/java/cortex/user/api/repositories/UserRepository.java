package cortex.user.api.repositories;


import org.springframework.data.jpa.repository.JpaRepository;

import cortex.user.api.domain.User;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);
}