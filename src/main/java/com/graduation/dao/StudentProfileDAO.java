package com.graduation.dao;

import com.graduation.model.StudentProfile;

import java.sql.SQLException;

/**
 * 学生画像数据访问对象
 */
public class StudentProfileDAO extends BaseDAO {

    /**
     * 根据学生ID查询画像
     */
    public StudentProfile findByStudentId(Integer studentId) throws SQLException {
        String sql = "SELECT * FROM student_profile WHERE student_id = ?";
        return executeQueryOne(sql, new Object[]{studentId}, StudentProfile.class);
    }

    /**
     * 插入学生画像
     */
    public int insert(StudentProfile profile) throws SQLException {
        String sql = "INSERT INTO student_profile (student_id, gpa, interests, skills) VALUES (?, ?, ?, ?)";
        return executeInsert(sql, new Object[]{
            profile.getStudentId(),
            profile.getGpa(),
            profile.getInterests(),
            profile.getSkills()
        });
    }

    /**
     * 更新学生画像
     */
    public int update(StudentProfile profile) throws SQLException {
        String sql = "UPDATE student_profile SET gpa = ?, interests = ?, skills = ? WHERE student_id = ?";
        return executeUpdate(sql, new Object[]{
            profile.getGpa(),
            profile.getInterests(),
            profile.getSkills(),
            profile.getStudentId()
        });
    }

    /**
     * 删除学生画像
     */
    public int delete(Integer studentId) throws SQLException {
        String sql = "DELETE FROM student_profile WHERE student_id = ?";
        return executeUpdate(sql, new Object[]{studentId});
    }
}
