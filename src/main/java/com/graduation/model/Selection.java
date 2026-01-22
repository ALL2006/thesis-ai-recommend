package com.graduation.model;

import java.sql.Timestamp;

/**
 * 选题实体类
 */
public class Selection {
    private Integer selectionId;
    private Integer projectId;
    private Integer studentId;
    private String projectName; // 关联查询的课题名称
    private String studentName; // 关联查询的学生姓名
    private String teacherName; // 关联查询的教师姓名
    private String status; // pending, approved, rejected, cancelled
    private Timestamp selectTime;

    public Selection() {
    }

    public Selection(Integer projectId, Integer studentId) {
        this.projectId = projectId;
        this.studentId = studentId;
        this.status = "pending";
    }

    // Getters and Setters
    public Integer getSelectionId() {
        return selectionId;
    }

    public void setSelectionId(Integer selectionId) {
        this.selectionId = selectionId;
    }

    public Integer getProjectId() {
        return projectId;
    }

    public void setProjectId(Integer projectId) {
        this.projectId = projectId;
    }

    public Integer getStudentId() {
        return studentId;
    }

    public void setStudentId(Integer studentId) {
        this.studentId = studentId;
    }

    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getTeacherName() {
        return teacherName;
    }

    public void setTeacherName(String teacherName) {
        this.teacherName = teacherName;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Timestamp getSelectTime() {
        return selectTime;
    }

    public void setSelectTime(Timestamp selectTime) {
        this.selectTime = selectTime;
    }

    /**
     * 检查是否已批准
     */
    public boolean isApproved() {
        return "approved".equals(status);
    }

    /**
     * 检查是否待审核
     */
    public boolean isPending() {
        return "pending".equals(status);
    }

    @Override
    public String toString() {
        return "Selection{" +
                "selectionId=" + selectionId +
                ", projectId=" + projectId +
                ", studentId=" + studentId +
                ", status='" + status + '\'' +
                ", selectTime=" + selectTime +
                '}';
    }
}
