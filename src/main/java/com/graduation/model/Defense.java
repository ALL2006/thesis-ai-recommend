package com.graduation.model;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Time;

/**
 * 答辩实体类
 */
public class Defense {
    private Integer defenseId;
    private Integer projectId;
    private Integer studentId;
    private String projectName; // 关联查询
    private String studentName; // 关联查询
    private Date defenseDate;
    private Time defenseTime;
    private String defenseRoom;
    private BigDecimal score;
    private String comment;
    private String status; // scheduled, completed, absent

    public Defense() {
    }

    public Defense(Integer projectId, Integer studentId) {
        this.projectId = projectId;
        this.studentId = studentId;
        this.status = "scheduled";
    }

    // Getters and Setters
    public Integer getDefenseId() {
        return defenseId;
    }

    public void setDefenseId(Integer defenseId) {
        this.defenseId = defenseId;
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

    public Date getDefenseDate() {
        return defenseDate;
    }

    public void setDefenseDate(Date defenseDate) {
        this.defenseDate = defenseDate;
    }

    public Time getDefenseTime() {
        return defenseTime;
    }

    public void setDefenseTime(Time defenseTime) {
        this.defenseTime = defenseTime;
    }

    public String getDefenseRoom() {
        return defenseRoom;
    }

    public void setDefenseRoom(String defenseRoom) {
        this.defenseRoom = defenseRoom;
    }

    public BigDecimal getScore() {
        return score;
    }

    public void setScore(BigDecimal score) {
        this.score = score;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    /**
     * 检查是否已完成答辩
     */
    public boolean isCompleted() {
        return "completed".equals(status);
    }

    /**
     * 检查是否已安排
     */
    public boolean isScheduled() {
        return "scheduled".equals(status);
    }

    @Override
    public String toString() {
        return "Defense{" +
                "defenseId=" + defenseId +
                ", projectId=" + projectId +
                ", studentId=" + studentId +
                ", defenseDate=" + defenseDate +
                ", defenseTime=" + defenseTime +
                ", defenseRoom='" + defenseRoom + '\'' +
                ", score=" + score +
                ", status='" + status + '\'' +
                '}';
    }
}
