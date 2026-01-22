package com.graduation.model;

import java.sql.Timestamp;

/**
 * 消息实体类
 */
public class Message {
    private Integer messageId;
    private Integer receiverId;
    private String title;
    private String content;
    private Boolean isRead;
    private Timestamp createTime;
    // 关联查询字段
    private String receiverName;

    public Message() {
    }

    public Message(Integer receiverId, String title, String content) {
        this.receiverId = receiverId;
        this.title = title;
        this.content = content;
        this.isRead = false;
    }

    // Getters and Setters
    public Integer getMessageId() {
        return messageId;
    }

    public void setMessageId(Integer messageId) {
        this.messageId = messageId;
    }

    public Integer getReceiverId() {
        return receiverId;
    }

    public void setReceiverId(Integer receiverId) {
        this.receiverId = receiverId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Boolean getIsRead() {
        return isRead;
    }

    public void setIsRead(Boolean isRead) {
        this.isRead = isRead;
    }

    public Timestamp getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Timestamp createTime) {
        this.createTime = createTime;
    }

    public String getReceiverName() {
        return receiverName;
    }

    public void setReceiverName(String receiverName) {
        this.receiverName = receiverName;
    }

    @Override
    public String toString() {
        return "Message{" +
                "messageId=" + messageId +
                ", receiverId=" + receiverId +
                ", title='" + title + '\'' +
                ", isRead=" + isRead +
                ", createTime=" + createTime +
                '}';
    }
}
