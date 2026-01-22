package com.graduation.dao;

import com.graduation.model.Recommendation;

import java.sql.SQLException;
import java.util.List;

/**
 * 推荐数据访问对象
 */
public class RecommendationDAO extends BaseDAO {

    /**
     * 根据学生ID查询推荐列表（关联课题和教师信息）
     * @param studentId 学生ID
     * @return 推荐列表
     */
    public List<Recommendation> findByStudentId(Integer studentId) throws SQLException {
        String sql = "SELECT r.*, p.title AS project_name, u.real_name AS teacher_name " +
                     "FROM recommendation r " +
                     "LEFT JOIN project p ON r.project_id = p.project_id " +
                     "LEFT JOIN user u ON p.teacher_id = u.user_id " +
                     "WHERE r.student_id = ? ORDER BY r.score DESC";
        return executeQuery(sql, new Object[]{studentId}, Recommendation.class);
    }

    /**
     * 根据ID查询推荐记录
     * @param recId 推荐ID
     * @return 推荐记录
     */
    public Recommendation findById(Integer recId) throws SQLException {
        String sql = "SELECT r.*, p.title AS project_name, u.real_name AS teacher_name " +
                     "FROM recommendation r " +
                     "LEFT JOIN project p ON r.project_id = p.project_id " +
                     "LEFT JOIN user u ON p.teacher_id = u.user_id " +
                     "WHERE r.rec_id = ?";
        return executeQueryOne(sql, new Object[]{recId}, Recommendation.class);
    }

    /**
     * 查询所有推荐记录
     * @return 推荐列表
     */
    public List<Recommendation> findAll() throws SQLException {
        String sql = "SELECT r.*, p.title AS project_name, u.real_name AS teacher_name " +
                     "FROM recommendation r " +
                     "LEFT JOIN project p ON r.project_id = p.project_id " +
                     "LEFT JOIN user u ON p.teacher_id = u.user_id " +
                     "ORDER BY r.create_time DESC";
        return executeQuery(sql, null, Recommendation.class);
    }

    /**
     * 插入推荐记录
     * @param recommendation 推荐对象
     * @return 自增ID
     */
    public int insert(Recommendation recommendation) throws SQLException {
        String sql = "INSERT INTO recommendation (student_id, project_id, score, reason) VALUES (?, ?, ?, ?)";
        return executeInsert(sql, new Object[]{
            recommendation.getStudentId(),
            recommendation.getProjectId(),
            recommendation.getScore(),
            recommendation.getReason()
        });
    }

    /**
     * 批量插入推荐记录
     * @param recommendations 推荐列表
     * @throws SQLException SQL异常
     */
    public void batchInsert(List<Recommendation> recommendations) throws SQLException {
        for (Recommendation rec : recommendations) {
            insert(rec);
        }
    }

    /**
     * 删除学生的所有推荐记录
     * @param studentId 学生ID
     * @return 影响的行数
     */
    public int deleteByStudentId(Integer studentId) throws SQLException {
        String sql = "DELETE FROM recommendation WHERE student_id = ?";
        return executeUpdate(sql, new Object[]{studentId});
    }

    /**
     * 统计学生的推荐记录数
     * @param studentId 学生ID
     * @return 推荐数量
     */
    public int countByStudentId(Integer studentId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM recommendation WHERE student_id = ?";
        Object result = executeScalar(sql, new Object[]{studentId});
        return result != null ? ((Number) result).intValue() : 0;
    }

    /**
     * 检查推荐记录是否存在
     * @param studentId 学生ID
     * @param projectId 课题ID
     * @return 是否存在
     */
    public boolean exists(Integer studentId, Integer projectId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM recommendation WHERE student_id = ? AND project_id = ?";
        Object result = executeScalar(sql, new Object[]{studentId, projectId});
        return result != null && ((Number) result).intValue() > 0;
    }
}
