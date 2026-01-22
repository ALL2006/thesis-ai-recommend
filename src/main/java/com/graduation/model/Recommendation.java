package com.graduation.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

/**
 * 推荐记录实体类
 */
public class Recommendation {
    private Integer recId;
    private Integer studentId;
    private Integer projectId;
    private BigDecimal score;
    private String reason;
    private Timestamp createTime;
    // 关联查询字段
    private String projectName;
    private String teacherName;

    public Recommendation() {
    }

    // Getters and Setters
    public Integer getRecId() {
        return recId;
    }

    public void setRecId(Integer recId) {
        this.recId = recId;
    }

    public Integer getStudentId() {
        return studentId;
    }

    public void setStudentId(Integer studentId) {
        this.studentId = studentId;
    }

    public Integer getProjectId() {
        return projectId;
    }

    public void setProjectId(Integer projectId) {
        this.projectId = projectId;
    }

    public BigDecimal getScore() {
        return score;
    }

    public void setScore(BigDecimal score) {
        this.score = score;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public Timestamp getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Timestamp createTime) {
        this.createTime = createTime;
    }

    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    public String getTeacherName() {
        return teacherName;
    }

    public void setTeacherName(String teacherName) {
        this.teacherName = teacherName;
    }

    @Override
    public String toString() {
        return "Recommendation{" +
                "recId=" + recId +
                ", studentId=" + studentId +
                ", projectId=" + projectId +
                ", score=" + score +
                ", reason='" + reason + '\'' +
                '}';
    }
}
