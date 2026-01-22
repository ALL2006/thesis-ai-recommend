package com.graduation.model;

import java.sql.Timestamp;

/**
 * 课题实体类
 */
public class Project {
    private Integer projectId;
    private String title;
    private String description;
    private Integer teacherId;
    private String teacherName; // 关联查询的教师姓名
    private String category;
    private String difficulty; // easy, medium, hard
    private Integer maxStudents;
    private Integer currentStudents;
    private String status; // draft, published, closed, completed
    private Timestamp createTime;

    public Project() {
    }

    public Project(String title, String description, Integer teacherId, String category, String difficulty, Integer maxStudents) {
        this.title = title;
        this.description = description;
        this.teacherId = teacherId;
        this.category = category;
        this.difficulty = difficulty;
        this.maxStudents = maxStudents;
        this.status = "draft";
        this.currentStudents = 0;
    }

    // Getters and Setters
    public Integer getProjectId() {
        return projectId;
    }

    public void setProjectId(Integer projectId) {
        this.projectId = projectId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getTeacherId() {
        return teacherId;
    }

    public void setTeacherId(Integer teacherId) {
        this.teacherId = teacherId;
    }

    public String getTeacherName() {
        return teacherName;
    }

    public void setTeacherName(String teacherName) {
        this.teacherName = teacherName;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }

    public Integer getMaxStudents() {
        return maxStudents;
    }

    public void setMaxStudents(Integer maxStudents) {
        this.maxStudents = maxStudents;
    }

    public Integer getCurrentStudents() {
        return currentStudents;
    }

    public void setCurrentStudents(Integer currentStudents) {
        this.currentStudents = currentStudents;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Timestamp getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Timestamp createTime) {
        this.createTime = createTime;
    }

    /**
     * 检查是否可以选题
     */
    public boolean isAvailable() {
        return "published".equals(status) && currentStudents < maxStudents;
    }

    @Override
    public String toString() {
        return "Project{" +
                "projectId=" + projectId +
                ", title='" + title + '\'' +
                ", teacherId=" + teacherId +
                ", category='" + category + '\'' +
                ", difficulty='" + difficulty + '\'' +
                ", status='" + status + '\'' +
                ", currentStudents=" + currentStudents +
                '/' + maxStudents +
                '}';
    }
}
