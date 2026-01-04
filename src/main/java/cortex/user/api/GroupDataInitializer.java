package cortex.user.api;

import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import cortex.user.api.domain.Group;
import cortex.user.api.repositories.GroupRepository;
@Configuration
public class GroupDataInitializer {

    @Bean
    public CommandLineRunner initGroups(GroupRepository groupRepository) {
        return args -> {
            if (groupRepository.count() == 0) {
                groupRepository.saveAll(List.of(
                    Group.builder().name("admin").build(),
                    Group.builder().name("mind").build(),
                    Group.builder().name("mind-reader").build()
                ));
                System.out.println(">>> Groups initialized");
            }
        };
    }
}

