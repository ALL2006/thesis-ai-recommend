package com.graduation.dao;

import com.graduation.model.Defense;

import java.sql.SQLException;
import java.util.List;

/**
 * 答辩数据访问对象
 */
public class DefenseDAO extends BaseDAO {

    /**
     * 根据ID查询答辩
     * @param defenseId 答辩ID
     * @return 答辩对象
     */
    public Defense findById(Integer defenseId) throws SQLException {
        String sql = "SELECT d.*, p.title AS project_name, u.real_name AS student_name " +
                     "FROM defense d " +
                     "LEFT JOIN project p ON d.project_id = p.project_id " +
                     "LEFT JOIN user u ON d.student_id = u.user_id " +
                     "WHERE d.defense_id = ?";
        return executeQueryOne(sql, new Object[]{defenseId}, Defense.class);
    }

    /**
     * 根据学生ID查询答辩
     * @param studentId 学生ID
     * @return 答辩对象
     */
    public Defense findByStudentId(Integer studentId) throws SQLException {
        String sql = "SELECT d.*, p.title AS project_name, u.real_name AS student_name " +
                     "FROM defense d " +
                     "LEFT JOIN project p ON d.project_id = p.project_id " +
                     "LEFT JOIN user u ON d.student_id = u.user_id " +
                     "WHERE d.student_id = ?";
        return executeQueryOne(sql, new Object[]{studentId}, Defense.class);
    }

    /**
     * 根据课题ID查询答辩列表
     * @param projectId 课题ID
     * @return 答辩列表
     */
    public List<Defense> findByProjectId(Integer projectId) throws SQLException {
        String sql = "SELECT d.*, p.title AS project_name, u.real_name AS student_name " +
                     "FROM defense d " +
                     "LEFT JOIN project p ON d.project_id = p.project_id " +
                     "LEFT JOIN user u ON d.student_id = u.user_id " +
                     "WHERE d.project_id = ? ORDER BY d.defense_date, d.defense_time";
        return executeQuery(sql, new Object[]{projectId}, Defense.class);
    }

    /**
     * 根据状态查询答辩列表
     * @param status 状态
     * @return 答辩列表
     */
    public List<Defense> findByStatus(String status) throws SQLException {
        String sql = "SELECT d.*, p.title AS project_name, u.real_name AS student_name " +
                     "FROM defense d " +
                     "LEFT JOIN project p ON d.project_id = p.project_id " +
                     "LEFT JOIN user u ON d.student_id = u.user_id " +
                     "WHERE d.status = ? ORDER BY d.defense_date, d.defense_time";
        return executeQuery(sql, new Object[]{status}, Defense.class);
    }

    /**
     * 查询所有答辩
     * @return 答辩列表
     */
    public List<Defense> findAll() throws SQLException {
        String sql = "SELECT d.*, p.title AS project_name, u.real_name AS student_name " +
                     "FROM defense d " +
                     "LEFT JOIN project p ON d.project_id = p.project_id " +
                     "LEFT JOIN user u ON d.student_id = u.user_id " +
                     "ORDER BY d.defense_date, d.defense_time";
        return executeQuery(sql, null, Defense.class);
    }

    /**
     * 按日期查询答辩列表
     * @param date 日期
     * @return 答辩列表
     */
    public List<Defense> findByDate(java.sql.Date date) throws SQLException {
        String sql = "SELECT d.*, p.title AS project_name, u.real_name AS student_name " +
                     "FROM defense d " +
                     "LEFT JOIN project p ON d.project_id = p.project_id " +
                     "LEFT JOIN user u ON d.student_id = u.user_id " +
                     "WHERE d.defense_date = ? ORDER BY d.defense_time";
        return executeQuery(sql, new Object[]{date}, Defense.class);
    }

    /**
     * 按教室查询答辩列表
     * @param room 教室
     * @return 答辩列表
     */
    public List<Defense> findByRoom(String room) throws SQLException {
        String sql = "SELECT d.*, p.title AS project_name, u.real_name AS student_name " +
                     "FROM defense d " +
                     "LEFT JOIN project p ON d.project_id = p.project_id " +
                     "LEFT JOIN user u ON d.student_id = u.user_id " +
                     "WHERE d.defense_room = ? ORDER BY d.defense_date, d.defense_time";
        return executeQuery(sql, new Object[]{room}, Defense.class);
    }

    /**
     * 统计答辩总数
     * @return 答辩总数
     */
    public int count() throws SQLException {
        String sql = "SELECT COUNT(*) FROM defense";
        Object result = executeScalar(sql, null);
        return result != null ? ((Number) result).intValue() : 0;
    }

    /**
     * 根据状态统计答辩数
     * @param status 状态
     * @return 答辩数
     */
    public int countByStatus(String status) throws SQLException {
        String sql = "SELECT COUNT(*) FROM defense WHERE status = ?";
        Object result = executeScalar(sql, new Object[]{status});
        return result != null ? ((Number) result).intValue() : 0;
    }

    /**
     * 插入答辩记录
     * @param defense 答辩对象
     * @return 自增ID
     */
    public int insert(Defense defense) throws SQLException {
        String sql = "INSERT INTO defense (project_id, student_id, defense_date, defense_time, defense_room, status) VALUES (?, ?, ?, ?, ?, ?)";
        return executeInsert(sql, new Object[]{
            defense.getProjectId(),
            defense.getStudentId(),
            defense.getDefenseDate(),
            defense.getDefenseTime(),
            defense.getDefenseRoom(),
            defense.getStatus()
        });
    }

    /**
     * 更新答辩安排
     * @param defense 答辩对象
     * @return 影响的行数
     */
    public int update(Defense defense) throws SQLException {
        String sql = "UPDATE defense SET defense_date = ?, defense_time = ?, defense_room = ?, status = ? WHERE defense_id = ?";
        return executeUpdate(sql, new Object[]{
            defense.getDefenseDate(),
            defense.getDefenseTime(),
            defense.getDefenseRoom(),
            defense.getStatus(),
            defense.getDefenseId()
        });
    }

    /**
     * 录入答辩成绩
     * @param defenseId 答辩ID
     * @param score 成绩
     * @param comment 评语
     * @return 影响的行数
     */
    public int updateScore(Integer defenseId, java.math.BigDecimal score, String comment) throws SQLException {
        String sql = "UPDATE defense SET score = ?, comment = ?, status = 'completed' WHERE defense_id = ?";
        return executeUpdate(sql, new Object[]{score, comment, defenseId});
    }

    /**
     * 更新答辩状态
     * @param defenseId 答辩ID
     * @param status 新状态
     * @return 影响的行数
     */
    public int updateStatus(Integer defenseId, String status) throws SQLException {
        String sql = "UPDATE defense SET status = ? WHERE defense_id = ?";
        return executeUpdate(sql, new Object[]{status, defenseId});
    }

    /**
     * 删除答辩记录
     * @param defenseId 答辩ID
     * @return 影响的行数
     */
    public int delete(Integer defenseId) throws SQLException {
        String sql = "DELETE FROM defense WHERE defense_id = ?";
        return executeUpdate(sql, new Object[]{defenseId});
    }
}
