package com.graduation.dao;

import com.graduation.model.Selection;

import java.sql.SQLException;
import java.util.List;

/**
 * 选题数据访问对象
 */
public class SelectionDAO extends BaseDAO {

    /**
     * 根据ID查询选题（关联课题、学生、教师信息）
     * @param selectionId 选题ID
     * @return 选题对象
     */
    public Selection findById(Integer selectionId) throws SQLException {
        String sql = "SELECT s.*, p.title AS project_name, u.real_name AS student_name " +
                     "FROM selection s " +
                     "LEFT JOIN project p ON s.project_id = p.project_id " +
                     "LEFT JOIN user u ON s.student_id = u.user_id " +
                     "WHERE s.selection_id = ?";
        return executeQueryOne(sql, new Object[]{selectionId}, Selection.class);
    }

    /**
     * 根据学生ID查询选题列表
     * @param studentId 学生ID
     * @return 选题列表
     */
    public List<Selection> findByStudentId(Integer studentId) throws SQLException {
        String sql = "SELECT s.*, p.title AS project_name, u.real_name AS student_name, " +
                     "t.real_name AS teacher_name FROM selection s " +
                     "LEFT JOIN project p ON s.project_id = p.project_id " +
                     "LEFT JOIN user u ON s.student_id = u.user_id " +
                     "LEFT JOIN user t ON p.teacher_id = t.user_id " +
                     "WHERE s.student_id = ? ORDER BY s.select_time DESC";
        return executeQuery(sql, new Object[]{studentId}, Selection.class);
    }

    /**
     * 根据课题ID查询选题列表
     * @param projectId 课题ID
     * @return 选题列表
     */
    public List<Selection> findByProjectId(Integer projectId) throws SQLException {
        String sql = "SELECT s.*, p.title AS project_name, u.real_name AS student_name " +
                     "FROM selection s " +
                     "LEFT JOIN project p ON s.project_id = p.project_id " +
                     "LEFT JOIN user u ON s.student_id = u.user_id " +
                     "WHERE s.project_id = ? ORDER BY s.select_time DESC";
        return executeQuery(sql, new Object[]{projectId}, Selection.class);
    }

    /**
     * 根据教师ID查询选题列表（通过课题）
     * @param teacherId 教师ID
     * @return 选题列表
     */
    public List<Selection> findByTeacherId(Integer teacherId) throws SQLException {
        String sql = "SELECT s.*, p.title AS project_name, u.real_name AS student_name " +
                     "FROM selection s " +
                     "LEFT JOIN project p ON s.project_id = p.project_id " +
                     "LEFT JOIN user u ON s.student_id = u.user_id " +
                     "WHERE p.teacher_id = ? ORDER BY s.select_time DESC";
        return executeQuery(sql, new Object[]{teacherId}, Selection.class);
    }

    /**
     * 查询所有选题
     * @return 选题列表
     */
    public List<Selection> findAll() throws SQLException {
        String sql = "SELECT s.*, p.title AS project_name, u.real_name AS student_name, " +
                     "t.real_name AS teacher_name FROM selection s " +
                     "LEFT JOIN project p ON s.project_id = p.project_id " +
                     "LEFT JOIN user u ON s.student_id = u.user_id " +
                     "LEFT JOIN user t ON p.teacher_id = t.user_id " +
                     "ORDER BY s.select_time DESC";
        return executeQuery(sql, null, Selection.class);
    }

    /**
     * 根据状态查询选题
     * @param status 状态
     * @return 选题列表
     */
    public List<Selection> findByStatus(String status) throws SQLException {
        String sql = "SELECT s.*, p.title AS project_name, u.real_name AS student_name " +
                     "FROM selection s " +
                     "LEFT JOIN project p ON s.project_id = p.project_id " +
                     "LEFT JOIN user u ON s.student_id = u.user_id " +
                     "WHERE s.status = ? ORDER BY s.select_time DESC";
        return executeQuery(sql, new Object[]{status}, Selection.class);
    }

    /**
     * 查询学生已批准的选题
     * @param studentId 学生ID
     * @return 选题对象，没有则返回null
     */
    public Selection findApprovedByStudentId(Integer studentId) throws SQLException {
        String sql = "SELECT s.*, p.title AS project_name, u.real_name AS student_name " +
                     "FROM selection s " +
                     "LEFT JOIN project p ON s.project_id = p.project_id " +
                     "LEFT JOIN user u ON s.student_id = u.user_id " +
                     "WHERE s.student_id = ? AND s.status = 'approved'";
        return executeQueryOne(sql, new Object[]{studentId}, Selection.class);
    }

    /**
     * 检查学生是否已选某课题
     * @param studentId 学生ID
     * @param projectId 课题ID
     * @return 是否已选
     */
    public boolean existsSelection(Integer studentId, Integer projectId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM selection WHERE student_id = ? AND project_id = ? AND status != 'cancelled'";
        Object result = executeScalar(sql, new Object[]{studentId, projectId});
        return result != null && ((Number) result).intValue() > 0;
    }

    /**
     * 统计选题总数
     * @return 选题总数
     */
    public int count() throws SQLException {
        String sql = "SELECT COUNT(*) FROM selection";
        Object result = executeScalar(sql, null);
        return result != null ? ((Number) result).intValue() : 0;
    }

    /**
     * 统计某课题的选题数
     * @param projectId 课题ID
     * @return 选题数
     */
    public int countByProjectId(Integer projectId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM selection WHERE project_id = ? AND status = 'approved'";
        Object result = executeScalar(sql, new Object[]{projectId});
        return result != null ? ((Number) result).intValue() : 0;
    }

    /**
     * 统计某学生的已批准选题数
     * @param studentId 学生ID
     * @return 选题数
     */
    public int countApprovedByStudentId(Integer studentId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM selection WHERE student_id = ? AND status = 'approved'";
        Object result = executeScalar(sql, new Object[]{studentId});
        return result != null ? ((Number) result).intValue() : 0;
    }

    /**
     * 插入选题
     * @param selection 选题对象
     * @return 自增ID
     */
    public int insert(Selection selection) throws SQLException {
        String sql = "INSERT INTO selection (project_id, student_id, status) VALUES (?, ?, ?)";
        return executeInsert(sql, new Object[]{
            selection.getProjectId(),
            selection.getStudentId(),
            selection.getStatus()
        });
    }

    /**
     * 更新选题状态
     * @param selectionId 选题ID
     * @param status 新状态
     * @return 影响的行数
     */
    public int updateStatus(Integer selectionId, String status) throws SQLException {
        String sql = "UPDATE selection SET status = ? WHERE selection_id = ?";
        return executeUpdate(sql, new Object[]{status, selectionId});
    }

    /**
     * 删除选题
     * @param selectionId 选题ID
     * @return 影响的行数
     */
    public int delete(Integer selectionId) throws SQLException {
        String sql = "DELETE FROM selection WHERE selection_id = ?";
        return executeUpdate(sql, new Object[]{selectionId});
    }
}
