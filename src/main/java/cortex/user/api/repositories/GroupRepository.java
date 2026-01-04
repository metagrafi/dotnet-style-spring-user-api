package cortex.user.api.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import cortex.user.api.domain.Group;

public interface GroupRepository extends JpaRepository<Group, Long> {
    Optional<Group> findByName(String name);
}
