package cortex.user.api.queries;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import cortex.user.api.DTOs.GroupDto;
import cortex.user.api.DTOs.UserDto;
import cortex.user.api.mediator.RequestHandler;

@Component
public class UsersPaginatedQueryHandler
        implements RequestHandler<UsersPaginatedQuery, ObjectPageResult<UserDto>> {

    private final JdbcTemplate jdbcTemplate;

    public UsersPaginatedQueryHandler(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public ObjectPageResult<UserDto> handle(UsersPaginatedQuery query) {

        String sql = """
                    SELECT
                        u.id   AS user_id,
                        u.username,
                        u.email,
                        g.id   AS group_id,
                        g.name AS group_name
                    FROM users u
                    LEFT JOIN user_groups ug ON u.id = ug.user_id
                    LEFT JOIN groups g ON ug.group_id = g.id
                    ORDER BY u.id
                    LIMIT ? OFFSET ?
                """;

        String countSql = "SELECT COUNT(*) FROM users";

        int totalElements = jdbcTemplate.queryForObject(countSql, Integer.class);
        int totalPages = (int) Math.ceil((double) totalElements / query.size());

        List<UserDto> users = jdbcTemplate.query(
                sql,
                rs -> {

                    Map<Long, UserDto> map = new LinkedHashMap<>();

                    while (rs.next()) {
                        long userId = rs.getLong("user_id");
                        String username = rs.getString("username");
                        String email    = rs.getString("email");
                        UserDto user = map.computeIfAbsent(userId, id -> 
                            new UserDto(
                                id,
                                username,
                                email,
                                new HashSet<>()));

                        Long groupId = rs.getLong("group_id");
                        if (!rs.wasNull()) {
                            user.groups().add(
                                    new GroupDto(
                                            groupId,
                                            rs.getString("group_name")));
                        }
                    }

                    return new ArrayList<>(map.values());
                },
                query.size(),
                query.page() * query.size());

        return new ObjectPageResult<>(
                users,
                totalElements,
                totalPages,
                query.page(),
                query.size());
    }

}