package com.graduation.model;

import java.sql.Timestamp;

/**
 * 文档实体类
 */
public class Document {
    private Integer documentId;
    private Integer selectionId;
    private String docType; // proposal, midterm, thesis, other
    private String fileName;
    private String filePath;
    private Timestamp uploadTime;
    private String status; // draft, submitted, reviewed
    private String projectName; // 关联查询
    private String studentName; // 关联查询

    public Document() {
    }

    public Document(Integer selectionId, String docType, String fileName, String filePath) {
        this.selectionId = selectionId;
        this.docType = docType;
        this.fileName = fileName;
        this.filePath = filePath;
        this.status = "submitted";
    }

    // Getters and Setters
    public Integer getDocumentId() {
        return documentId;
    }

    public void setDocumentId(Integer documentId) {
        this.documentId = documentId;
    }

    public Integer getSelectionId() {
        return selectionId;
    }

    public void setSelectionId(Integer selectionId) {
        this.selectionId = selectionId;
    }

    public String getDocType() {
        return docType;
    }

    public void setDocType(String docType) {
        this.docType = docType;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public Timestamp getUploadTime() {
        return uploadTime;
    }

    public void setUploadTime(Timestamp uploadTime) {
        this.uploadTime = uploadTime;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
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
     * 获取文档类型的中文名称
     */
    public String getDocTypeName() {
        switch (docType) {
            case "proposal":
                return "开题报告";
            case "midterm":
                return "中期检查";
            case "thesis":
                return "论文";
            case "other":
                return "其他";
            default:
                return docType;
        }
    }

    /**
     * 检查是否已批阅
     */
    public boolean isReviewed() {
        return "reviewed".equals(status);
    }

    @Override
    public String toString() {
        return "Document{" +
                "documentId=" + documentId +
                ", selectionId=" + selectionId +
                ", docType='" + docType + '\'' +
                ", fileName='" + fileName + '\'' +
                ", status='" + status + '\'' +
                ", uploadTime=" + uploadTime +
                '}';
    }
}
