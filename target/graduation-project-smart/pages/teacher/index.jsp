<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>教师首页 - 毕业设计课题管理系统</title>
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

        .stats {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
            gap: 20px;
            margin-bottom: 30px;
        }

        .stat-card {
            background: white;
            padding: 20px;
            border-radius: 10px;
            box-shadow: 0 2px 10px rgba(0,0,0,0.05);
            text-align: center;
        }

        .stat-card h3 {
            color: #666;
            font-size: 14px;
            margin-bottom: 10px;
        }

        .stat-card .number {
            font-size: 32px;
            font-weight: bold;
            color: #667eea;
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
    </style>
</head>
<body>
    <div class="header">
        <h1>毕业设计课题管理系统 - 教师</h1>
        <div class="user-info">
            <span>欢迎，${realName}</span>
            <a href="${pageContext.request.contextPath}/auth/logout">退出</a>
        </div>
    </div>

    <div class="container">
        <div class="sidebar">
            <a href="${pageContext.request.contextPath}/pages/teacher/index.jsp" class="active">首页</a>
            <a href="${pageContext.request.contextPath}/project/list?teacherId=${userId}">我的课题</a>
            <a href="${pageContext.request.contextPath}/project/add">发布课题</a>
            <a href="${pageContext.request.contextPath}/selection/pending">待审核选题</a>
        </div>

        <div class="main-content">
            <div class="stats">
                <div class="stat-card">
                    <h3>我的课题</h3>
                    <div class="number">8</div>
                </div>
                <div class="stat-card">
                    <h3>待审核</h3>
                    <div class="number">2</div>
                </div>
                <div class="stat-card">
                    <h3>已选学生</h3>
                    <div class="number">2</div>
                </div>
            </div>

            <div class="section">
                <h2>快速操作</h2>
                <a href="${pageContext.request.contextPath}/project/add" class="btn">发布新课题</a>
                <a href="${pageContext.request.contextPath}/selection/pending" class="btn">审核选题</a>
            </div>

            <div class="section">
                <h2>系统说明</h2>
                <p style="color: #666; line-height: 1.8;">
                    欢迎使用毕业设计课题管理系统。作为教师，您可以：
                </p>
                <ul style="margin-top: 10px; padding-left: 20px; color: #666; line-height: 1.8;">
                    <li>发布和管理毕业设计课题</li>
                    <li>审核学生的选题申请</li>
                    <li>批阅学生的周报进度</li>
                    <li>管理学生提交的文档</li>
                    <li>参与答辩评分</li>
                </ul>
            </div>
        </div>
    </div>
</body>
</html>
