package com.graduation.dao;

import com.graduation.util.DBUtil;

import java.lang.reflect.Field;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO基类
 * 提供通用的数据库操作方法
 */
public class BaseDAO {

    /**
     * 执行查询操作，返回结果集列表
     * @param sql SQL语句
     * @param params 参数
     * @param clazz 结果集映射的类
     * @return 结果列表
     */
    protected <T> List<T> executeQuery(String sql, Object[] params, Class<T> clazz) throws SQLException {
        List<T> list = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);

            // 设置参数
            if (params != null) {
                for (int i = 0; i < params.length; i++) {
                    pstmt.setObject(i + 1, params[i]);
                }
            }

            rs = pstmt.executeQuery();

            // 映射结果集到对象
            ResultSetMetaData metaData = rs.getMetaData();
            int columnCount = metaData.getColumnCount();

            while (rs.next()) {
                T obj = clazz.newInstance();
                for (int i = 1; i <= columnCount; i++) {
                    String columnName = metaData.getColumnName(i);
                    Object value = rs.getObject(i);

                    // 将下划线命名转换为驼峰命名
                    String fieldName = toCamelCase(columnName);

                    try {
                        Field field = getField(clazz, fieldName);
                        if (field != null) {
                            field.setAccessible(true);
                            field.set(obj, value);
                        }
                    } catch (Exception e) {
                        // 忽略字段映射错误
                    }
                }
                list.add(obj);
            }
        } catch (Exception e) {
            throw new SQLException("查询失败: " + e.getMessage(), e);
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }

        return list;
    }

    /**
     * 执行查询操作，返回单个对象
     * @param sql SQL语句
     * @param params 参数
     * @param clazz 结果集映射的类
     * @return 结果对象
     */
    protected <T> T executeQueryOne(String sql, Object[] params, Class<T> clazz) throws SQLException {
        List<T> list = executeQuery(sql, params, clazz);
        return list.isEmpty() ? null : list.get(0);
    }

    /**
     * 执行更新操作（INSERT、UPDATE、DELETE）
     * @param sql SQL语句
     * @param params 参数
     * @return 影响的行数
     */
    protected int executeUpdate(String sql, Object[] params) throws SQLException {
        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);

            // 设置参数
            if (params != null) {
                for (int i = 0; i < params.length; i++) {
                    pstmt.setObject(i + 1, params[i]);
                }
            }

            return pstmt.executeUpdate();
        } finally {
            DBUtil.close(conn, pstmt);
        }
    }

    /**
     * 执行插入操作，返回自增主键
     * @param sql SQL语句
     * @param params 参数
     * @return 自增主键值
     */
    protected int executeInsert(String sql, Object[] params) throws SQLException {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);

            // 设置参数
            if (params != null) {
                for (int i = 0; i < params.length; i++) {
                    pstmt.setObject(i + 1, params[i]);
                }
            }

            pstmt.executeUpdate();

            // 获取自增主键
            rs = pstmt.getGeneratedKeys();
            if (rs.next()) {
                return rs.getInt(1);
            }
            return -1;
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
    }

    /**
     * 执行查询，返回单个值（如COUNT、SUM等）
     * @param sql SQL语句
     * @param params 参数
     * @return 查询结果
     */
    protected Object executeScalar(String sql, Object[] params) throws SQLException {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);

            if (params != null) {
                for (int i = 0; i < params.length; i++) {
                    pstmt.setObject(i + 1, params[i]);
                }
            }

            rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getObject(1);
            }
            return null;
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
    }

    /**
     * 分页查询
     * @param sql SQL语句
     * @param params 参数
     * @param clazz 结果集映射的类
     * @param page 页码（从1开始）
     * @param pageSize 每页大小
     * @return 分页结果
     */
    protected <T> List<T> executeQueryPage(String sql, Object[] params, Class<T> clazz, int page, int pageSize) throws SQLException {
        int offset = (page - 1) * pageSize;
        String pageSql = sql + " LIMIT " + offset + ", " + pageSize;
        return executeQuery(pageSql, params, clazz);
    }

    /**
     * 将下划线命名转换为驼峰命名
     * @param columnName 列名
     * @return 驼峰命名的字段名
     */
    private String toCamelCase(String columnName) {
        if (columnName == null || columnName.isEmpty()) {
            return columnName;
        }

        StringBuilder result = new StringBuilder();
        boolean nextUpper = false;
        boolean isFirst = true;

        for (char c : columnName.toCharArray()) {
            if (c == '_') {
                nextUpper = true;
            } else {
                if (nextUpper) {
                    result.append(Character.toUpperCase(c));
                    nextUpper = false;
                } else if (isFirst) {
                    result.append(Character.toLowerCase(c));
                    isFirst = false;
                } else {
                    result.append(c);
                }
            }
        }

        return result.toString();
    }

    /**
     * 递归获取类及其父类的字段
     * @param clazz 类
     * @param fieldName 字段名
     * @return 字段对象
     */
    private Field getField(Class<?> clazz, String fieldName) {
        while (clazz != null && clazz != Object.class) {
            try {
                return clazz.getDeclaredField(fieldName);
            } catch (NoSuchFieldException e) {
                clazz = clazz.getSuperclass();
            }
        }
        return null;
    }
}
