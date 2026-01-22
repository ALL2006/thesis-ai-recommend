<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>消息中心 - 毕业设计课题管理系统</title>
    <style>
        * {
            margin: 0;
            padding: 0;
            box-sizing: border-box;
        }

        body {
            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
            background: #f5f5f5;
        }

        .header {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: white;
            padding: 20px 30px;
            display: flex;
            justify-content: space-between;
            align-items: center;
            box-shadow: 0 2px 10px rgba(0,0,0,0.1);
        }

        .header h1 {
            font-size: 24px;
        }

        .user-info {
            display: flex;
            align-items: center;
            gap: 20px;
        }

        .user-info a {
            color: white;
            text-decoration: none;
            padding: 8px 20px;
            background: rgba(255,255,255,0.2);
            border-radius: 5px;
        }

        .container {
            max-width: 1200px;
            margin: 30px auto;
            padding: 0 20px;
        }

        .action-bar {
            background: white;
            padding: 20px;
            border-radius: 10px;
            box-shadow: 0 2px 10px rgba(0,0,0,0.05);
            margin-bottom: 20px;
            display: flex;
            justify-content: space-between;
            align-items: center;
        }

        .stats {
            display: flex;
            gap: 30px;
        }

        .stat-item {
            display: flex;
            align-items: center;
            gap: 10px;
        }

        .stat-label {
            color: #666;
            font-size: 14px;
        }

        .stat-value {
            font-size: 20px;
            font-weight: 600;
            color: #667eea;
        }

        .badge {
            display: inline-block;
            padding: 4px 12px;
            border-radius: 20px;
            font-size: 12px;
            background: #dc3545;
            color: white;
        }

        .btn {
            display: inline-block;
            padding: 10px 20px;
            background: #667eea;
            color: white;
            text-decoration: none;
            border-radius: 5px;
            border: none;
            cursor: pointer;
        }

        .btn:hover {
            background: #5568d3;
        }

        .btn-secondary {
            background: #6c757d;
        }

        .btn-secondary:hover {
            background: #5a6268;
        }

        .btn-sm {
            padding: 5px 10px;
            font-size: 14px;
        }

        .message-list {
            background: white;
            border-radius: 10px;
            box-shadow: 0 2px 10px rgba(0,0,0,0.05);
            overflow: hidden;
        }

        .message-item {
            padding: 20px;
            border-bottom: 1px solid #eee;
            display: flex;
            align-items: center;
            gap: 20px;
            cursor: pointer;
            transition: background 0.2s;
        }

        .message-item:hover {
            background: #f8f9fa;
        }

        .message-item.unread {
            background: #f8f9fa;
            border-left: 4px solid #667eea;
        }

        .message-item:last-child {
            border-bottom: none;
        }

        .message-icon {
            width: 50px;
            height: 50px;
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            border-radius: 50%;
            display: flex;
            align-items: center;
            justify-content: center;
            color: white;
            font-size: 20px;
            flex-shrink: 0;
        }

        .message-item.unread .message-icon {
            background: linear-gradient(135deg, #28a745 0%, #20c997 100%);
        }

        .message-content {
            flex: 1;
        }

        .message-title {
            font-weight: 600;
            color: #333;
            margin-bottom: 5px;
            display: flex;
            align-items: center;
            gap: 10px;
        }

        .message-title a {
            color: #333;
            text-decoration: none;
        }

        .message-title a:hover {
            color: #667eea;
        }

        .message-preview {
            color: #666;
            font-size: 14px;
        }

        .message-meta {
            text-align: right;
            flex-shrink: 0;
        }

        .message-time {
            color: #999;
            font-size: 14px;
        }

        .message-status {
            margin-top: 5px;
        }

        .empty-state {
            text-align: center;
            padding: 60px 20px;
            color: #999;
        }

        .empty-state-icon {
            font-size: 48px;
            margin-bottom: 20px;
        }
    </style>
</head>
<body>
    <div class="header">
        <h1>毕业设计课题管理系统</h1>
        <div class="user-info">
            <span>欢迎，${realName}</span>
            <a href="${pageContext.request.contextPath}/auth/logout">退出</a>
        </div>
    </div>

    <div class="container">
        <div class="action-bar">
            <div class="stats">
                <div class="stat-item">
                    <span class="stat-label">未读消息：</span>
                    <span class="stat-value">${unreadCount}</span>
                    <c:if test="${unreadCount > 0}">
                        <span class="badge">新</span>
                    </c:if>
                </div>
                <div class="stat-item">
                    <span class="stat-label">总消息：</span>
                    <span class="stat-value">${totalCount}</span>
                </div>
            </div>
            <div>
                <a href="${pageContext.request.contextPath}/message/list" class="btn btn-secondary btn-sm">全部</a>
                <a href="${pageContext.request.contextPath}/message/list?unread=true" class="btn btn-secondary btn-sm">未读</a>
                <c:if test="${unreadCount > 0}">
                    <form action="${pageContext.request.contextPath}/message/readAll" method="post" style="display: inline;">
                        <button type="submit" class="btn btn-sm">全部已读</button>
                    </form>
                </c:if>
            </div>
        </div>

        <c:if test="${empty messages}">
            <div class="message-list">
                <div class="empty-state">
                    <div class="empty-state-icon">📬</div>
                    <h3>暂无消息</h3>
                    <p>当有新消息时，会在这里显示</p>
                </div>
            </div>
        </c:if>

        <c:if test="${not empty messages}">
            <div class="message-list">
                <c:forEach var="msg" items="${messages}">
                    <div class="message-item ${not msg.isRead ? 'unread' : ''}" onclick="location.href='${pageContext.request.contextPath}/message/detail?id=${msg.messageId}'">
                        <div class="message-icon">
                            ${not msg.isRead ? '🔔' : '📩'}
                        </div>
                        <div class="message-content">
                            <div class="message-title">
                                <a href="${pageContext.request.contextPath}/message/detail?id=${msg.messageId}">${msg.title}</a>
                                <c:if test="${not msg.isRead}">
                                    <span class="badge">未读</span>
                                </c:if>
                            </div>
                            <div class="message-preview">${msg.content}</div>
                        </div>
                        <div class="message-meta">
                            <div class="message-time">
                                <fmt:formatDate value="${msg.createTime}" pattern="yyyy-MM-dd HH:mm"/>
                            </div>
                        </div>
                    </div>
                </c:forEach>
            </div>
        </c:if>
    </div>
</body>
</html>
