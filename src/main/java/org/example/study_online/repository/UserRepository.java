package org.example.study_online.repository;

import org.example.study_online.entity.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class UserRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /**
     * 查询总记录数（支持按账号模糊查询）
     */
    public int count(String account) {
        String sql = "SELECT COUNT(*) FROM sys_user WHERE account LIKE ?";
        String keyword = "%" + (account == null ? "" : account) + "%";
        return jdbcTemplate.queryForObject(sql, Integer.class, keyword);
    }

    /**
     * 分页查询用户列表（每页 10 条）
     */
    public List<User> findPage(String account, int offset, int pageSize) {
        String sql = """
                SELECT id, account, name, role,password
                FROM sys_user
                WHERE account LIKE ?
                ORDER BY id
                LIMIT ?, ?
                """;

        String keyword = "%" + (account == null ? "" : account) + "%";
        return jdbcTemplate.query(
                sql,
                new BeanPropertyRowMapper<>(User.class),
                keyword,
                offset,
                pageSize
        );
    }

    public User findByAccount(String account) {
        String sql = "SELECT id, account, password, name, role, create_time, avatar FROM sys_user WHERE account = ?";
        try {
            return jdbcTemplate.queryForObject(
                    sql,
                    (rs, rowNum) -> {
                        User user = new User();
                        user.setId(rs.getInt("id"));
                        user.setAccount(rs.getString("account"));
                        user.setPassword(rs.getString("password"));
                        user.setName(rs.getString("name"));
                        user.setRole(rs.getString("role"));
                        user.setAvatar(rs.getString("avatar"));
                        return user;
                    },
                    account
            );
        } catch (Exception e) {
            return null;
        }
    }

    public List<User> findPageByKeyword(String keyword, int offset, int limit) {
        String sql = """
        SELECT * FROM sys_user
        WHERE account LIKE ? OR name LIKE ?
        ORDER BY id
        LIMIT ? OFFSET ?
    """;

        String likeKeyword = "%" + keyword + "%";

        return jdbcTemplate.query(
                sql,
                new BeanPropertyRowMapper<>(User.class),
                likeKeyword,
                likeKeyword,
                limit,
                offset
        );
    }

    public int countByKeyword(String keyword) {
        String sql = """
        SELECT COUNT(*) FROM sys_user
        WHERE account LIKE ? OR name LIKE ?
    """;

        String likeKeyword = "%" + keyword + "%";

        return jdbcTemplate.queryForObject(
                sql,
                Integer.class,
                likeKeyword,
                likeKeyword
        );
    }

    public void add(User user) {
        String sql = "INSERT INTO sys_user(account,password,name,role) VALUES (?,?,?,?)";
        jdbcTemplate.update(
                sql,
                user.getAccount(),
                user.getPassword(),
                user.getName(),
                user.getRole()
        );
    }

    public void deleteById(Integer id) {
        String sql = "DELETE FROM sys_user WHERE id = ?";
        jdbcTemplate.update(sql, id);
    }

    public List<User> findAll() {
        String sql = "SELECT * FROM sys_user ORDER BY id";
        return jdbcTemplate.query(
                sql,
                new BeanPropertyRowMapper<>(User.class)
        );
    }

    public void update(User user) {
        String sql = "UPDATE sys_user SET account = ?, name = ?, role = ?, password = ?, avatar = ? WHERE id = ?";
        jdbcTemplate.update(sql,
                user.getAccount(),
                user.getName(),
                user.getRole(),
                user.getPassword(),
                user.getAvatar(),
                user.getId());
    }

}
