package com.graduation.model;

import java.sql.Timestamp;

/**
 * 学生画像实体类
 */
public class StudentProfile {
    private Integer profileId;
    private Integer studentId;
    private Double gpa;
    private String interests;
    private String skills;
    private Timestamp updateTime;

    public StudentProfile() {
    }

    public StudentProfile(Integer studentId) {
        this.studentId = studentId;
    }

    // Getters and Setters
    public Integer getProfileId() {
        return profileId;
    }

    public void setProfileId(Integer profileId) {
        this.profileId = profileId;
    }

    public Integer getStudentId() {
        return studentId;
    }

    public void setStudentId(Integer studentId) {
        this.studentId = studentId;
    }

    public Double getGpa() {
        return gpa;
    }

    public void setGpa(Double gpa) {
        this.gpa = gpa;
    }

    public String getInterests() {
        return interests;
    }

    public void setInterests(String interests) {
        this.interests = interests;
    }

    public String getSkills() {
        return skills;
    }

    public void setSkills(String skills) {
        this.skills = skills;
    }

    public Timestamp getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Timestamp updateTime) {
        this.updateTime = updateTime;
    }

    @Override
    public String toString() {
        return "StudentProfile{" +
                "profileId=" + profileId +
                ", studentId=" + studentId +
                ", gpa=" + gpa +
                ", interests='" + interests + '\'' +
                ", skills='" + skills + '\'' +
                '}';
    }
}
