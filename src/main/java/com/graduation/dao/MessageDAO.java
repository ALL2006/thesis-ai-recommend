package com.graduation.dao;

import com.graduation.model.Message;

import java.sql.SQLException;
import java.util.List;

/**
 * 消息数据访问对象
 */
public class MessageDAO extends BaseDAO {

    /**
     * 根据接收人ID查询消息列表（关联接收人姓名）
     * @param receiverId 接收人ID
     * @return 消息列表
     */
    public List<Message> findByReceiverId(Integer receiverId) throws SQLException {
        String sql = "SELECT m.*, u.real_name AS receiver_name " +
                     "FROM message m " +
                     "LEFT JOIN user u ON m.receiver_id = u.user_id " +
                     "WHERE m.receiver_id = ? ORDER BY m.create_time DESC";
        return executeQuery(sql, new Object[]{receiverId}, Message.class);
    }

    /**
     * 查询未读消息列表
     * @param receiverId 接收人ID
     * @return 未读消息列表
     */
    public List<Message> findUnreadByReceiverId(Integer receiverId) throws SQLException {
        String sql = "SELECT m.*, u.real_name AS receiver_name " +
                     "FROM message m " +
                     "LEFT JOIN user u ON m.receiver_id = u.user_id " +
                     "WHERE m.receiver_id = ? AND m.is_read = 0 ORDER BY m.create_time DESC";
        return executeQuery(sql, new Object[]{receiverId}, Message.class);
    }

    /**
     * 根据ID查询消息
     * @param messageId 消息ID
     * @return 消息对象
     */
    public Message findById(Integer messageId) throws SQLException {
        String sql = "SELECT m.*, u.real_name AS receiver_name " +
                     "FROM message m " +
                     "LEFT JOIN user u ON m.receiver_id = u.user_id " +
                     "WHERE m.message_id = ?";
        return executeQueryOne(sql, new Object[]{messageId}, Message.class);
    }

    /**
     * 查询所有消息
     * @return 消息列表
     */
    public List<Message> findAll() throws SQLException {
        String sql = "SELECT m.*, u.real_name AS receiver_name " +
                     "FROM message m " +
                     "LEFT JOIN user u ON m.receiver_id = u.user_id " +
                     "ORDER BY m.create_time DESC";
        return executeQuery(sql, null, Message.class);
    }

    /**
     * 插入消息
     * @param message 消息对象
     * @return 自增ID
     */
    public int insert(Message message) throws SQLException {
        String sql = "INSERT INTO message (receiver_id, title, content, is_read) VALUES (?, ?, ?, 0)";
        return executeInsert(sql, new Object[]{
            message.getReceiverId(),
            message.getTitle(),
            message.getContent()
        });
    }

    /**
     * 标记消息为已读
     * @param messageId 消息ID
     * @return 影响的行数
     */
    public int markAsRead(Integer messageId) throws SQLException {
        String sql = "UPDATE message SET is_read = 1 WHERE message_id = ?";
        return executeUpdate(sql, new Object[]{messageId});
    }

    /**
     * 批量标记消息为已读
     * @param receiverId 接收人ID
     * @return 影响的行数
     */
    public int markAllAsRead(Integer receiverId) throws SQLException {
        String sql = "UPDATE message SET is_read = 1 WHERE receiver_id = ? AND is_read = 0";
        return executeUpdate(sql, new Object[]{receiverId});
    }

    /**
     * 统计未读消息数量
     * @param receiverId 接收人ID
     * @return 未读数量
     */
    public int countUnread(Integer receiverId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM message WHERE receiver_id = ? AND is_read = 0";
        Object result = executeScalar(sql, new Object[]{receiverId});
        return result != null ? ((Number) result).intValue() : 0;
    }

    /**
     * 统计总消息数量
     * @return 总数量
     */
    public int count() throws SQLException {
        String sql = "SELECT COUNT(*) FROM message";
        Object result = executeScalar(sql, null);
        return result != null ? ((Number) result).intValue() : 0;
    }

    /**
     * 删除消息
     * @param messageId 消息ID
     * @return 影响的行数
     */
    public int delete(Integer messageId) throws SQLException {
        String sql = "DELETE FROM message WHERE message_id = ?";
        return executeUpdate(sql, new Object[]{messageId});
    }

    /**
     * 清空某用户的所有消息
     * @param receiverId 接收人ID
     * @return 影响的行数
     */
    public int deleteByReceiverId(Integer receiverId) throws SQLException {
        String sql = "DELETE FROM message WHERE receiver_id = ?";
        return executeUpdate(sql, new Object[]{receiverId});
    }
}
