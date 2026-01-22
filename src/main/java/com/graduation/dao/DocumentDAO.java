package com.graduation.dao;

import com.graduation.model.Document;

import java.sql.SQLException;
import java.util.List;

/**
 * 文档数据访问对象
 */
public class DocumentDAO extends BaseDAO {

    /**
     * 根据ID查询文档
     * @param documentId 文档ID
     * @return 文档对象
     */
    public Document findById(Integer documentId) throws SQLException {
        String sql = "SELECT d.*, p.title AS project_name, u.real_name AS student_name " +
                     "FROM document d " +
                     "LEFT JOIN selection s ON d.selection_id = s.selection_id " +
                     "LEFT JOIN project p ON s.project_id = p.project_id " +
                     "LEFT JOIN user u ON s.student_id = u.user_id " +
                     "WHERE d.document_id = ?";
        return executeQueryOne(sql, new Object[]{documentId}, Document.class);
    }

    /**
     * 根据选题ID查询文档列表
     * @param selectionId 选题ID
     * @return 文档列表
     */
    public List<Document> findBySelectionId(Integer selectionId) throws SQLException {
        String sql = "SELECT d.*, p.title AS project_name, u.real_name AS student_name " +
                     "FROM document d " +
                     "LEFT JOIN selection s ON d.selection_id = s.selection_id " +
                     "LEFT JOIN project p ON s.project_id = p.project_id " +
                     "LEFT JOIN user u ON s.student_id = u.user_id " +
                     "WHERE d.selection_id = ? ORDER BY d.doc_type, d.upload_time DESC";
        return executeQuery(sql, new Object[]{selectionId}, Document.class);
    }

    /**
     * 根据选题ID和文档类型查询文档
     * @param selectionId 选题ID
     * @param docType 文档类型
     * @return 文档对象
     */
    public Document findBySelectionIdAndType(Integer selectionId, String docType) throws SQLException {
        String sql = "SELECT d.*, p.title AS project_name, u.real_name AS student_name " +
                     "FROM document d " +
                     "LEFT JOIN selection s ON d.selection_id = s.selection_id " +
                     "LEFT JOIN project p ON s.project_id = p.project_id " +
                     "LEFT JOIN user u ON s.student_id = u.user_id " +
                     "WHERE d.selection_id = ? AND d.doc_type = ? ORDER BY d.upload_time DESC LIMIT 1";
        return executeQueryOne(sql, new Object[]{selectionId, docType}, Document.class);
    }

    /**
     * 根据学生ID查询文档列表
     * @param studentId 学生ID
     * @return 文档列表
     */
    public List<Document> findByStudentId(Integer studentId) throws SQLException {
        String sql = "SELECT d.*, p.title AS project_name, u.real_name AS student_name " +
                     "FROM document d " +
                     "LEFT JOIN selection s ON d.selection_id = s.selection_id " +
                     "LEFT JOIN project p ON s.project_id = p.project_id " +
                     "LEFT JOIN user u ON s.student_id = u.user_id " +
                     "WHERE s.student_id = ? ORDER BY d.upload_time DESC";
        return executeQuery(sql, new Object[]{studentId}, Document.class);
    }

    /**
     * 根据教师ID查询文档列表（通过课题）
     * @param teacherId 教师ID
     * @return 文档列表
     */
    public List<Document> findByTeacherId(Integer teacherId) throws SQLException {
        String sql = "SELECT d.*, p.title AS project_name, u.real_name AS student_name " +
                     "FROM document d " +
                     "LEFT JOIN selection s ON d.selection_id = s.selection_id " +
                     "LEFT JOIN project p ON s.project_id = p.project_id " +
                     "LEFT JOIN user u ON s.student_id = u.user_id " +
                     "WHERE p.teacher_id = ? ORDER BY d.upload_time DESC";
        return executeQuery(sql, new Object[]{teacherId}, Document.class);
    }

    /**
     * 查询所有文档
     * @return 文档列表
     */
    public List<Document> findAll() throws SQLException {
        String sql = "SELECT d.*, p.title AS project_name, u.real_name AS student_name " +
                     "FROM document d " +
                     "LEFT JOIN selection s ON d.selection_id = s.selection_id " +
                     "LEFT JOIN project p ON s.project_id = p.project_id " +
                     "LEFT JOIN user u ON s.student_id = u.user_id " +
                     "ORDER BY d.upload_time DESC";
        return executeQuery(sql, null, Document.class);
    }

    /**
     * 根据状态查询文档列表
     * @param status 状态
     * @return 文档列表
     */
    public List<Document> findByStatus(String status) throws SQLException {
        String sql = "SELECT d.*, p.title AS project_name, u.real_name AS student_name " +
                     "FROM document d " +
                     "LEFT JOIN selection s ON d.selection_id = s.selection_id " +
                     "LEFT JOIN project p ON s.project_id = p.project_id " +
                     "LEFT JOIN user u ON s.student_id = u.user_id " +
                     "WHERE d.status = ? ORDER BY d.upload_time DESC";
        return executeQuery(sql, new Object[]{status}, Document.class);
    }

    /**
     * 统计文档总数
     * @return 文档总数
     */
    public int count() throws SQLException {
        String sql = "SELECT COUNT(*) FROM document";
        Object result = executeScalar(sql, null);
        return result != null ? ((Number) result).intValue() : 0;
    }

    /**
     * 统计某选题的文档数
     * @param selectionId 选题ID
     * @return 文档数
     */
    public int countBySelectionId(Integer selectionId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM document WHERE selection_id = ?";
        Object result = executeScalar(sql, new Object[]{selectionId});
        return result != null ? ((Number) result).intValue() : 0;
    }

    /**
     * 插入文档记录
     * @param document 文档对象
     * @return 自增ID
     */
    public int insert(Document document) throws SQLException {
        String sql = "INSERT INTO document (selection_id, doc_type, file_name, file_path, status) VALUES (?, ?, ?, ?, ?)";
        return executeInsert(sql, new Object[]{
            document.getSelectionId(),
            document.getDocType(),
            document.getFileName(),
            document.getFilePath(),
            document.getStatus()
        });
    }

    /**
     * 更新文档状态
     * @param documentId 文档ID
     * @param status 新状态
     * @return 影响的行数
     */
    public int updateStatus(Integer documentId, String status) throws SQLException {
        String sql = "UPDATE document SET status = ? WHERE document_id = ?";
        return executeUpdate(sql, new Object[]{status, documentId});
    }

    /**
     * 更新文档信息（允许重新上传）
     * @param document 文档对象
     * @return 影响的行数
     */
    public int update(Document document) throws SQLException {
        String sql = "UPDATE document SET file_name = ?, file_path = ?, status = ? WHERE document_id = ?";
        return executeUpdate(sql, new Object[]{
            document.getFileName(),
            document.getFilePath(),
            document.getStatus(),
            document.getDocumentId()
        });
    }

    /**
     * 删除文档记录
     * @param documentId 文档ID
     * @return 影响的行数
     */
    public int delete(Integer documentId) throws SQLException {
        String sql = "DELETE FROM document WHERE document_id = ?";
        return executeUpdate(sql, new Object[]{documentId});
    }
}
