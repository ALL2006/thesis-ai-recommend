<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>智能推荐 - 毕业设计课题管理系统</title>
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
            display: flex;
            min-height: calc(100vh - 80px);
        }

        .sidebar {
            width: 250px;
            background: white;
            padding: 20px 0;
        }

        .sidebar a {
            display: block;
            padding: 15px 30px;
            color: #333;
            text-decoration: none;
        }

        .sidebar a:hover,
        .sidebar a.active {
            background: #f0f0f0;
            border-left: 4px solid #667eea;
        }

        .main-content {
            flex: 1;
            padding: 30px;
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

        .btn-success {
            background: #28a745;
        }

        .btn-success:hover {
            background: #218838;
        }

        .recommendation-list {
            display: grid;
            gap: 20px;
        }

        .recommendation-card {
            background: white;
            padding: 25px;
            border-radius: 10px;
            box-shadow: 0 2px 10px rgba(0,0,0,0.05);
            border-left: 4px solid #667eea;
        }

        .recommendation-card.high-score {
            border-left-color: #28a745;
        }

        .recommendation-card.medium-score {
            border-left-color: #ffc107;
        }

        .card-header {
            display: flex;
            justify-content: space-between;
            align-items: center;
            margin-bottom: 15px;
        }

        .card-title {
            font-size: 18px;
            font-weight: 600;
            color: #333;
        }

        .score-badge {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: white;
            padding: 5px 15px;
            border-radius: 20px;
            font-weight: 600;
        }

        .card-body {
            color: #666;
            line-height: 1.8;
        }

        .card-body p {
            margin-bottom: 10px;
        }

        .meta-info {
            display: flex;
            gap: 20px;
            margin-top: 15px;
            padding-top: 15px;
            border-top: 1px solid #eee;
            font-size: 14px;
            color: #999;
        }

        .reason-box {
            background: #f8f9fa;
            padding: 15px;
            border-radius: 5px;
            margin-top: 15px;
        }

        .reason-box h4 {
            color: #333;
            margin-bottom: 10px;
            font-size: 14px;
        }

        .reason-box p {
            color: #666;
            font-size: 14px;
        }

        .alert {
            padding: 15px 20px;
            border-radius: 5px;
            margin-bottom: 20px;
        }

        .alert-info {
            background: #d1ecf1;
            color: #0c5460;
            border: 1px solid #bee5eb;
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
        <h1>毕业设计课题管理系统 - 学生</h1>
        <div class="user-info">
            <span>欢迎，${realName}</span>
            <a href="${pageContext.request.contextPath}/auth/logout">退出</a>
        </div>
    </div>

    <div class="container">
        <div class="sidebar">
            <a href="${pageContext.request.contextPath}/pages/student/index.jsp">首页</a>
            <a href="${pageContext.request.contextPath}/project/list?status=published">浏览课题</a>
            <a href="${pageContext.request.contextPath}/selection/my">我的课题</a>
            <a href="${pageContext.request.contextPath}/recommend/list" class="active">智能推荐</a>
            <a href="${pageContext.request.contextPath}/message/list">消息中心</a>
        </div>

        <div class="main-content">
            <div class="action-bar">
                <div>
                    <h2>智能推荐</h2>
                    <p style="color: #666; margin-top: 5px;">
                        <c:if test="${hasProfile}">
                            基于您的画像信息为您推荐最匹配的课题
                        </c:if>
                        <c:if test="${not hasProfile}">
                            请先完善您的画像信息以获得推荐
                        </c:if>
                    </p>
                </div>
                <c:if test="${hasProfile}">
                    <form action="${pageContext.request.contextPath}/recommend/generate" method="post" style="display: inline;">
                        <button type="submit" class="btn btn-success">重新生成推荐</button>
                    </form>
                </c:if>
            </div>

            <c:if test="${not hasProfile}">
                <div class="alert alert-info">
                    <strong>提示：</strong>请先完善您的学生画像信息（包括GPA、兴趣、技能等），系统将为您生成个性化推荐。
                    <a href="${pageContext.request.contextPath}/user/profile" style="color: #0c5460; text-decoration: underline;">前往完善</a>
                </div>
            </c:if>

            <c:if test="${hasProfile and empty recommendations}">
                <div class="empty-state">
                    <div class="empty-state-icon">🎯</div>
                    <h3>暂无推荐</h3>
                    <p>点击"重新生成推荐"按钮，系统将为您智能匹配课题</p>
                </div>
            </c:if>

            <c:if test="${not empty recommendations}">
                <div class="recommendation-list">
                    <c:forEach var="rec" items="${recommendations}">
                        <div class="recommendation-card ${rec.score >= 80 ? 'high-score' : rec.score >= 60 ? 'medium-score' : ''}">
                            <div class="card-header">
                                <div class="card-title">${rec.projectName}</div>
                                <div class="score-badge">${rec.score}分</div>
                            </div>
                            <div class="card-body">
                                <div class="meta-info">
                                    <span>👤 指导教师：${rec.teacherName}</span>
                                </div>
                                <div class="reason-box">
                                    <h4>💡 推荐理由</h4>
                                    <p>${rec.reason}</p>
                                </div>
                                <div style="margin-top: 15px;">
                                    <a href="${pageContext.request.contextPath}/project/list?status=published" class="btn">查看详情</a>
                                </div>
                            </div>
                        </div>
                    </c:forEach>
                </div>
            </c:if>
        </div>
    </div>
</body>
</html>
