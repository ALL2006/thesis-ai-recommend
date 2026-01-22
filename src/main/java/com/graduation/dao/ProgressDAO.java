package com.graduation.dao;

import com.graduation.model.Progress;

import java.sql.SQLException;
import java.util.List;

/**
 * 进度数据访问对象
 */
public class ProgressDAO extends BaseDAO {

    /**
     * 根据ID查询进度
     * @param progressId 进度ID
     * @return 进度对象
     */
    public Progress findById(Integer progressId) throws SQLException {
        String sql = "SELECT p.*, pr.title AS project_name, u.real_name AS student_name " +
                     "FROM progress p " +
                     "LEFT JOIN selection s ON p.selection_id = s.selection_id " +
                     "LEFT JOIN project pr ON s.project_id = pr.project_id " +
                     "LEFT JOIN user u ON s.student_id = u.user_id " +
                     "WHERE p.progress_id = ?";
        return executeQueryOne(sql, new Object[]{progressId}, Progress.class);
    }

    /**
     * 根据选题ID查询进度列表
     * @param selectionId 选题ID
     * @return 进度列表
     */
    public List<Progress> findBySelectionId(Integer selectionId) throws SQLException {
        String sql = "SELECT p.*, pr.title AS project_name, u.real_name AS student_name " +
                     "FROM progress p " +
                     "LEFT JOIN selection s ON p.selection_id = s.selection_id " +
                     "LEFT JOIN project pr ON s.project_id = pr.project_id " +
                     "LEFT JOIN user u ON s.student_id = u.user_id " +
                     "WHERE p.selection_id = ? ORDER BY p.week_number";
        return executeQuery(sql, new Object[]{selectionId}, Progress.class);
    }

    /**
     * 根据选题ID和周数查询进度
     * @param selectionId 选题ID
     * @param weekNumber 周数
     * @return 进度对象
     */
    public Progress findBySelectionIdAndWeek(Integer selectionId, Integer weekNumber) throws SQLException {
        String sql = "SELECT p.*, pr.title AS project_name, u.real_name AS student_name " +
                     "FROM progress p " +
                     "LEFT JOIN selection s ON p.selection_id = s.selection_id " +
                     "LEFT JOIN project pr ON s.project_id = pr.project_id " +
                     "LEFT JOIN user u ON s.student_id = u.user_id " +
                     "WHERE p.selection_id = ? AND p.week_number = ?";
        return executeQueryOne(sql, new Object[]{selectionId, weekNumber}, Progress.class);
    }

    /**
     * 根据学生ID查询进度列表（通过选题）
     * @param studentId 学生ID
     * @return 进度列表
     */
    public List<Progress> findByStudentId(Integer studentId) throws SQLException {
        String sql = "SELECT p.*, pr.title AS project_name, u.real_name AS student_name " +
                     "FROM progress p " +
                     "LEFT JOIN selection s ON p.selection_id = s.selection_id " +
                     "LEFT JOIN project pr ON s.project_id = pr.project_id " +
                     "LEFT JOIN user u ON s.student_id = u.user_id " +
                     "WHERE s.student_id = ? ORDER BY p.selection_id, p.week_number";
        return executeQuery(sql, new Object[]{studentId}, Progress.class);
    }

    /**
     * 根据教师ID查询进度列表（通过课题）
     * @param teacherId 教师ID
     * @return 进度列表
     */
    public List<Progress> findByTeacherId(Integer teacherId) throws SQLException {
        String sql = "SELECT p.*, pr.title AS project_name, u.real_name AS student_name " +
                     "FROM progress p " +
                     "LEFT JOIN selection s ON p.selection_id = s.selection_id " +
                     "LEFT JOIN project pr ON s.project_id = pr.project_id " +
                     "LEFT JOIN user u ON s.student_id = u.user_id " +
                     "WHERE pr.teacher_id = ? ORDER BY p.selection_id, p.week_number";
        return executeQuery(sql, new Object[]{teacherId}, Progress.class);
    }

    /**
     * 查询所有进度
     * @return 进度列表
     */
    public List<Progress> findAll() throws SQLException {
        String sql = "SELECT p.*, pr.title AS project_name, u.real_name AS student_name " +
                     "FROM progress p " +
                     "LEFT JOIN selection s ON p.selection_id = s.selection_id " +
                     "LEFT JOIN project pr ON s.project_id = pr.project_id " +
                     "LEFT JOIN user u ON s.student_id = u.user_id " +
                     "ORDER BY p.selection_id, p.week_number";
        return executeQuery(sql, null, Progress.class);
    }

    /**
     * 统计进度总数
     * @return 进度总数
     */
    public int count() throws SQLException {
        String sql = "SELECT COUNT(*) FROM progress";
        Object result = executeScalar(sql, null);
        return result != null ? ((Number) result).intValue() : 0;
    }

    /**
     * 统计某选题的进度周数
     * @param selectionId 选题ID
     * @return 进度周数
     */
    public int countBySelectionId(Integer selectionId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM progress WHERE selection_id = ?";
        Object result = executeScalar(sql, new Object[]{selectionId});
        return result != null ? ((Number) result).intValue() : 0;
    }

    /**
     * 插入进度
     * @param progress 进度对象
     * @return 自增ID
     */
    public int insert(Progress progress) throws SQLException {
        String sql = "INSERT INTO progress (selection_id, week_number, content, submit_time) VALUES (?, ?, ?, ?)";
        return executeInsert(sql, new Object[]{
            progress.getSelectionId(),
            progress.getWeekNumber(),
            progress.getContent(),
            progress.getSubmitTime()
        });
    }

    /**
     * 更新进度内容
     * @param progress 进度对象
     * @return 影响的行数
     */
    public int update(Progress progress) throws SQLException {
        String sql = "UPDATE progress SET content = ?, submit_time = ? WHERE progress_id = ?";
        return executeUpdate(sql, new Object[]{
            progress.getContent(),
            progress.getSubmitTime(),
            progress.getProgressId()
        });
    }

    /**
     * 批阅进度
     * @param progressId 进度ID
     * @param comment 教师评语
     * @return 影响的行数
     */
    public int review(Integer progressId, String comment) throws SQLException {
        String sql = "UPDATE progress SET teacher_comment = ?, review_time = NOW() WHERE progress_id = ?";
        return executeUpdate(sql, new Object[]{comment, progressId});
    }

    /**
     * 删除进度
     * @param progressId 进度ID
     * @return 影响的行数
     */
    public int delete(Integer progressId) throws SQLException {
        String sql = "DELETE FROM progress WHERE progress_id = ?";
        return executeUpdate(sql, new Object[]{progressId});
    }
}
