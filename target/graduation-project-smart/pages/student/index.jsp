<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>学生首页 - 毕业设计课题管理系统</title>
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

        .section {
            background: white;
            padding: 25px;
            border-radius: 10px;
            box-shadow: 0 2px 10px rgba(0,0,0,0.05);
            margin-bottom: 20px;
        }

        .section h2 {
            color: #333;
            margin-bottom: 15px;
            padding-bottom: 10px;
            border-bottom: 1px solid #eee;
        }

        .btn {
            display: inline-block;
            padding: 10px 20px;
            background: #667eea;
            color: white;
            text-decoration: none;
            border-radius: 5px;
            margin-right: 10px;
        }

        .btn:hover {
            background: #5568d3;
        }

        .info-list {
            list-style: none;
            padding: 0;
        }

        .info-list li {
            padding: 10px 0;
            border-bottom: 1px solid #eee;
        }

        .info-list li:last-child {
            border-bottom: none;
        }

        .info-list label {
            display: inline-block;
            width: 100px;
            color: #666;
        }

        .badge {
            display: inline-block;
            padding: 4px 12px;
            border-radius: 20px;
            font-size: 12px;
        }

        .badge-success {
            background: #d4edda;
            color: #155724;
        }

        .badge-warning {
            background: #fff3cd;
            color: #856404;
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
            <a href="${pageContext.request.contextPath}/pages/student/index.jsp" class="active">首页</a>
            <a href="${pageContext.request.contextPath}/project/list?status=published">浏览课题</a>
            <a href="${pageContext.request.contextPath}/selection/my">我的课题</a>
            <a href="${pageContext.request.contextPath}/recommend/list">智能推荐</a>
            <a href="${pageContext.request.contextPath}/message/list">消息中心</a>
            <a href="${pageContext.request.contextPath}/document/list?selectionId=1">文档管理</a>
        </div>

        <div class="main-content">
            <div class="section">
                <h2>个人信息</h2>
                <ul class="info-list">
                    <li><label>姓名：</label>${realName}</li>
                    <li><label>用户名：</label>${username}</li>
                    <li><label>角色：</label>学生</li>
                    <li><label>专业：</label>${not empty user.major ? user.major : '未设置'}</li>
                    <li><label>班级：</label>${not empty user.className ? user.className : '未设置'}</li>
                </ul>
            </div>

            <div class="section">
                <h2>快速操作</h2>
                <a href="${pageContext.request.contextPath}/project/list?status=published" class="btn">浏览课题</a>
                <a href="${pageContext.request.contextPath}/selection/my" class="btn">我的课题</a>
            </div>

            <div class="section">
                <h2>系统说明</h2>
                <p style="color: #666; line-height: 1.8;">
                    欢迎使用毕业设计课题管理系统。作为学生，您可以：
                </p>
                <ul style="margin-top: 10px; padding-left: 20px; color: #666; line-height: 1.8;">
                    <li>浏览已发布的课题</li>
                    <li>申请感兴趣的课题</li>
                    <li>提交周报进度</li>
                    <li>上传各类文档</li>
                    <li>查看答辩安排和成绩</li>
                </ul>
            </div>
        </div>
    </div>
</body>
</html>
