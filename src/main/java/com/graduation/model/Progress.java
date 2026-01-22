package com.graduation.model;

import java.sql.Timestamp;

/**
 * 进度实体类
 */
public class Progress {
    private Integer progressId;
    private Integer selectionId;
    private Integer weekNumber;
    private String content;
    private String teacherComment;
    private Timestamp submitTime;
    private Timestamp reviewTime;
    private String projectName; // 关联查询
    private String studentName; // 关联查询

    public Progress() {
    }

    public Progress(Integer selectionId, Integer weekNumber, String content) {
        this.selectionId = selectionId;
        this.weekNumber = weekNumber;
        this.content = content;
    }

    // Getters and Setters
    public Integer getProgressId() {
        return progressId;
    }

    public void setProgressId(Integer progressId) {
        this.progressId = progressId;
    }

    public Integer getSelectionId() {
        return selectionId;
    }

    public void setSelectionId(Integer selectionId) {
        this.selectionId = selectionId;
    }

    public Integer getWeekNumber() {
        return weekNumber;
    }

    public void setWeekNumber(Integer weekNumber) {
        this.weekNumber = weekNumber;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getTeacherComment() {
        return teacherComment;
    }

    public void setTeacherComment(String teacherComment) {
        this.teacherComment = teacherComment;
    }

    public Timestamp getSubmitTime() {
        return submitTime;
    }

    public void setSubmitTime(Timestamp submitTime) {
        this.submitTime = submitTime;
    }

    public Timestamp getReviewTime() {
        return reviewTime;
    }

    public void setReviewTime(Timestamp reviewTime) {
        this.reviewTime = reviewTime;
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

    /**
     * 检查是否已批阅
     */
    public boolean isReviewed() {
        return reviewTime != null;
    }

    @Override
    public String toString() {
        return "Progress{" +
                "progressId=" + progressId +
                ", selectionId=" + selectionId +
                ", weekNumber=" + weekNumber +
                ", content='" + content + '\'' +
                ", submitTime=" + submitTime +
                '}';
    }
}
