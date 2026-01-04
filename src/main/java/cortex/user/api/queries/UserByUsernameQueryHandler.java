package cortex.user.api.queries;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;
import java.util.HashSet;
import cortex.user.api.DTOs.GroupDto;

import cortex.user.api.DTOs.UserDto;
import cortex.user.api.mediator.RequestHandler;

@Component
public class UserByUsernameQueryHandler implements RequestHandler<UserByUsernameQuery, UserDto> {
    private final JdbcTemplate jdbcTemplate;

    public UserByUsernameQueryHandler(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public UserDto handle(UserByUsernameQuery query) {
        String sql = "SELECT u.id AS user_id, u.username, u.email, g.id AS group_id, g.name AS group_name " +
                "FROM users u " +
                "LEFT JOIN user_groups ug ON u.id = ug.user_id " +
                "LEFT JOIN groups g ON ug.group_id = g.id " +
                "WHERE u.username = ?";

        List<UserRow> rows = jdbcTemplate.query(sql, (rs, rowNum) -> new UserRow(
                rs.getLong("user_id"),
                rs.getString("username"),
                rs.getString("email"),
                rs.getObject("group_id") != null ? rs.getLong("group_id") : null,
                rs.getString("group_name")),
                query.username());

        if (rows.isEmpty())
            return null;

        UserRow first = rows.get(0);
        Set<GroupDto> groups = new HashSet<>();
        for (UserRow row : rows) {
            if (row.groupId != null && row.groupName != null) {
                groups.add(new GroupDto(row.groupId, row.groupName));
            }
        }
        return new UserDto(first.userId, first.username, first.email, groups);
    }

    private static class UserRow {
        final Long userId;
        final String username;
        final String email;
        final Long groupId;
        final String groupName;

        UserRow(Long userId, String username, String email, Long groupId, String groupName) {
            this.userId = userId;
            this.username = username;
            this.email = email;
            this.groupId = groupId;
            this.groupName = groupName;
        }
    }
}
