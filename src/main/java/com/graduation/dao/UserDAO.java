package com.graduation.dao;

import com.graduation.model.User;

import java.sql.SQLException;
import java.util.List;

/**
 * 用户数据访问对象
 */
public class UserDAO extends BaseDAO {

    /**
     * 根据用户名和密码查询用户
     * @param username 用户名
     * @param password 密码（MD5加密后）
     * @return 用户对象，不存在则返回null
     */
    public User findByUsernameAndPassword(String username, String password) throws SQLException {
        String sql = "SELECT * FROM user WHERE username = ? AND password = ?";
        return executeQueryOne(sql, new Object[]{username, password}, User.class);
    }

    /**
     * 根据用户名查询用户
     * @param username 用户名
     * @return 用户对象，不存在则返回null
     */
    public User findByUsername(String username) throws SQLException {
        String sql = "SELECT * FROM user WHERE username = ?";
        return executeQueryOne(sql, new Object[]{username}, User.class);
    }

    /**
     * 根据ID查询用户
     * @param userId 用户ID
     * @return 用户对象，不存在则返回null
     */
    public User findById(Integer userId) throws SQLException {
        String sql = "SELECT * FROM user WHERE user_id = ?";
        return executeQueryOne(sql, new Object[]{userId}, User.class);
    }

    /**
     * 查询所有用户
     * @return 用户列表
     */
    public List<User> findAll() throws SQLException {
        String sql = "SELECT * FROM user ORDER BY create_time DESC";
        return executeQuery(sql, null, User.class);
    }

    /**
     * 根据角色查询用户
     * @param role 角色
     * @return 用户列表
     */
    public List<User> findByRole(String role) throws SQLException {
        String sql = "SELECT * FROM user WHERE role = ? ORDER BY create_time DESC";
        return executeQuery(sql, new Object[]{role}, User.class);
    }

    /**
     * 分页查询用户
     * @param page 页码
     * @param pageSize 每页大小
     * @return 用户列表
     */
    public List<User> findByPage(int page, int pageSize) throws SQLException {
        String sql = "SELECT * FROM user ORDER BY create_time DESC";
        return executeQueryPage(sql, null, User.class, page, pageSize);
    }

    /**
     * 根据角色分页查询用户
     * @param role 角色
     * @param page 页码
     * @param pageSize 每页大小
     * @return 用户列表
     */
    public List<User> findByRoleAndPage(String role, int page, int pageSize) throws SQLException {
        String sql = "SELECT * FROM user WHERE role = ? ORDER BY create_time DESC";
        return executeQueryPage(sql, new Object[]{role}, User.class, page, pageSize);
    }

    /**
     * 统计用户总数
     * @return 用户总数
     */
    public int count() throws SQLException {
        String sql = "SELECT COUNT(*) FROM user";
        Object result = executeScalar(sql, null);
        return result != null ? ((Number) result).intValue() : 0;
    }

    /**
     * 根据角色统计用户数量
     * @param role 角色
     * @return 用户数量
     */
    public int countByRole(String role) throws SQLException {
        String sql = "SELECT COUNT(*) FROM user WHERE role = ?";
        Object result = executeScalar(sql, new Object[]{role});
        return result != null ? ((Number) result).intValue() : 0;
    }

    /**
     * 插入用户
     * @param user 用户对象
     * @return 自增ID
     */
    public int insert(User user) throws SQLException {
        String sql = "INSERT INTO user (username, password, real_name, role, major, class_name, phone, email) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        return executeInsert(sql, new Object[]{
            user.getUsername(),
            user.getPassword(),
            user.getRealName(),
            user.getRole(),
            user.getMajor(),
            user.getClassName(),
            user.getPhone(),
            user.getEmail()
        });
    }

    /**
     * 更新用户
     * @param user 用户对象
     * @return 影响的行数
     */
    public int update(User user) throws SQLException {
        String sql = "UPDATE user SET real_name = ?, major = ?, class_name = ?, phone = ?, email = ? WHERE user_id = ?";
        return executeUpdate(sql, new Object[]{
            user.getRealName(),
            user.getMajor(),
            user.getClassName(),
            user.getPhone(),
            user.getEmail(),
            user.getUserId()
        });
    }

    /**
     * 更新密码
     * @param userId 用户ID
     * @param newPassword 新密码（MD5加密后）
     * @return 影响的行数
     */
    public int updatePassword(Integer userId, String newPassword) throws SQLException {
        String sql = "UPDATE user SET password = ? WHERE user_id = ?";
        return executeUpdate(sql, new Object[]{newPassword, userId});
    }

    /**
     * 删除用户
     * @param userId 用户ID
     * @return 影响的行数
     */
    public int delete(Integer userId) throws SQLException {
        String sql = "DELETE FROM user WHERE user_id = ?";
        return executeUpdate(sql, new Object[]{userId});
    }

    /**
     * 检查用户名是否存在
     * @param username 用户名
     * @return 是否存在
     */
    public boolean existsByUsername(String username) throws SQLException {
        String sql = "SELECT COUNT(*) FROM user WHERE username = ?";
        Object result = executeScalar(sql, new Object[]{username});
        return result != null && ((Number) result).intValue() > 0;
    }
}
