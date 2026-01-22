package com.graduation.dao;

import com.graduation.model.Project;

import java.sql.SQLException;
import java.util.List;

/**
 * 课题数据访问对象
 */
public class ProjectDAO extends BaseDAO {

    /**
     * 根据ID查询课题（关联教师姓名）
     * @param projectId 课题ID
     * @return 课题对象
     */
    public Project findById(Integer projectId) throws SQLException {
        String sql = "SELECT p.*, u.real_name AS teacher_name FROM project p " +
                     "LEFT JOIN user u ON p.teacher_id = u.user_id WHERE p.project_id = ?";
        return executeQueryOne(sql, new Object[]{projectId}, Project.class);
    }

    /**
     * 查询所有课题（关联教师姓名）
     * @return 课题列表
     */
    public List<Project> findAll() throws SQLException {
        String sql = "SELECT p.*, u.real_name AS teacher_name FROM project p " +
                     "LEFT JOIN user u ON p.teacher_id = u.user_id ORDER BY p.create_time DESC";
        return executeQuery(sql, null, Project.class);
    }

    /**
     * 根据教师ID查询课题
     * @param teacherId 教师ID
     * @return 课题列表
     */
    public List<Project> findByTeacherId(Integer teacherId) throws SQLException {
        String sql = "SELECT p.*, u.real_name AS teacher_name FROM project p " +
                     "LEFT JOIN user u ON p.teacher_id = u.user_id WHERE p.teacher_id = ? ORDER BY p.create_time DESC";
        return executeQuery(sql, new Object[]{teacherId}, Project.class);
    }

    /**
     * 根据状态查询课题
     * @param status 状态
     * @return 课题列表
     */
    public List<Project> findByStatus(String status) throws SQLException {
        String sql = "SELECT p.*, u.real_name AS teacher_name FROM project p " +
                     "LEFT JOIN user u ON p.teacher_id = u.user_id WHERE p.status = ? ORDER BY p.create_time DESC";
        return executeQuery(sql, new Object[]{status}, Project.class);
    }

    /**
     * 查询已发布的可选题课题
     * @return 课题列表
     */
    public List<Project> findAvailable() throws SQLException {
        String sql = "SELECT p.*, u.real_name AS teacher_name FROM project p " +
                     "LEFT JOIN user u ON p.teacher_id = u.user_id " +
                     "WHERE p.status = 'published' AND p.current_students < p.max_students ORDER BY p.create_time DESC";
        return executeQuery(sql, null, Project.class);
    }

    /**
     * 根据分类查询课题
     * @param category 分类
     * @return 课题列表
     */
    public List<Project> findByCategory(String category) throws SQLException {
        String sql = "SELECT p.*, u.real_name AS teacher_name FROM project p " +
                     "LEFT JOIN user u ON p.teacher_id = u.user_id WHERE p.category = ? ORDER BY p.create_time DESC";
        return executeQuery(sql, new Object[]{category}, Project.class);
    }

    /**
     * 根据难度查询课题
     * @param difficulty 难度
     * @return 课题列表
     */
    public List<Project> findByDifficulty(String difficulty) throws SQLException {
        String sql = "SELECT p.*, u.real_name AS teacher_name FROM project p " +
                     "LEFT JOIN user u ON p.teacher_id = u.user_id WHERE p.difficulty = ? ORDER BY p.create_time DESC";
        return executeQuery(sql, new Object[]{difficulty}, Project.class);
    }

    /**
     * 分页查询课题
     * @param page 页码
     * @param pageSize 每页大小
     * @return 课题列表
     */
    public List<Project> findByPage(int page, int pageSize) throws SQLException {
        String sql = "SELECT p.*, u.real_name AS teacher_name FROM project p " +
                     "LEFT JOIN user u ON p.teacher_id = u.user_id ORDER BY p.create_time DESC";
        return executeQueryPage(sql, null, Project.class, page, pageSize);
    }

    /**
     * 统计课题总数
     * @return 课题总数
     */
    public int count() throws SQLException {
        String sql = "SELECT COUNT(*) FROM project";
        Object result = executeScalar(sql, null);
        return result != null ? ((Number) result).intValue() : 0;
    }

    /**
     * 根据教师ID统计课题数量
     * @param teacherId 教师ID
     * @return 课题数量
     */
    public int countByTeacherId(Integer teacherId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM project WHERE teacher_id = ?";
        Object result = executeScalar(sql, new Object[]{teacherId});
        return result != null ? ((Number) result).intValue() : 0;
    }

    /**
     * 插入课题
     * @param project 课题对象
     * @return 自增ID
     */
    public int insert(Project project) throws SQLException {
        String sql = "INSERT INTO project (title, description, teacher_id, category, difficulty, max_students, current_students, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        return executeInsert(sql, new Object[]{
            project.getTitle(),
            project.getDescription(),
            project.getTeacherId(),
            project.getCategory(),
            project.getDifficulty(),
            project.getMaxStudents(),
            project.getCurrentStudents(),
            project.getStatus()
        });
    }

    /**
     * 更新课题
     * @param project 课题对象
     * @return 影响的行数
     */
    public int update(Project project) throws SQLException {
        String sql = "UPDATE project SET title = ?, description = ?, category = ?, difficulty = ?, max_students = ?, status = ? WHERE project_id = ?";
        return executeUpdate(sql, new Object[]{
            project.getTitle(),
            project.getDescription(),
            project.getCategory(),
            project.getDifficulty(),
            project.getMaxStudents(),
            project.getStatus(),
            project.getProjectId()
        });
    }

    /**
     * 更新课题当前学生数
     * @param projectId 课题ID
     * @param delta 增量（+1或-1）
     * @return 影响的行数
     */
    public int updateCurrentStudents(Integer projectId, int delta) throws SQLException {
        String sql = "UPDATE project SET current_students = current_students + ? WHERE project_id = ?";
        return executeUpdate(sql, new Object[]{delta, projectId});
    }

    /**
     * 更新课题状态
     * @param projectId 课题ID
     * @param status 新状态
     * @return 影响的行数
     */
    public int updateStatus(Integer projectId, String status) throws SQLException {
        String sql = "UPDATE project SET status = ? WHERE project_id = ?";
        return executeUpdate(sql, new Object[]{status, projectId});
    }

    /**
     * 删除课题
     * @param projectId 课题ID
     * @return 影响的行数
     */
    public int delete(Integer projectId) throws SQLException {
        String sql = "DELETE FROM project WHERE project_id = ?";
        return executeUpdate(sql, new Object[]{projectId});
    }
}
