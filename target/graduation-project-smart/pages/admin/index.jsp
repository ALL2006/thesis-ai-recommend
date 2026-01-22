<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>管理员首页 - 毕业设计课题管理系统</title>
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

        .user-info span {
            font-size: 14px;
        }

        .user-info a {
            color: white;
            text-decoration: none;
            padding: 8px 20px;
            background: rgba(255,255,255,0.2);
            border-radius: 5px;
            transition: background 0.3s;
        }

        .user-info a:hover {
            background: rgba(255,255,255,0.3);
        }

        .container {
            display: flex;
            min-height: calc(100vh - 80px);
        }

        .sidebar {
            width: 250px;
            background: white;
            padding: 20px 0;
            box-shadow: 2px 0 10px rgba(0,0,0,0.05);
        }

        .sidebar a {
            display: block;
            padding: 15px 30px;
            color: #333;
            text-decoration: none;
            transition: background 0.3s;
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
            grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
            gap: 20px;
            margin-bottom: 30px;
        }

        .stat-card {
            background: white;
            padding: 25px;
            border-radius: 10px;
            box-shadow: 0 2px 10px rgba(0,0,0,0.05);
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
            font-size: 18px;
            margin-bottom: 20px;
            padding-bottom: 15px;
            border-bottom: 1px solid #eee;
        }

        .table {
            width: 100%;
            border-collapse: collapse;
        }

        .table th,
        .table td {
            padding: 12px;
            text-align: left;
            border-bottom: 1px solid #eee;
        }

        .table th {
            background: #f9f9f9;
            color: #666;
            font-weight: 500;
        }

        .table tr:hover {
            background: #f9f9f9;
        }

        .badge {
            display: inline-block;
            padding: 4px 12px;
            border-radius: 20px;
            font-size: 12px;
            font-weight: 500;
        }

        .badge-success {
            background: #d4edda;
            color: #155724;
        }

        .badge-warning {
            background: #fff3cd;
            color: #856404;
        }

        .badge-info {
            background: #d1ecf1;
            color: #0c5460;
        }

        .badge-danger {
            background: #f8d7da;
            color: #721c24;
        }
    </style>
</head>
<body>
    <div class="header">
        <h1>毕业设计课题管理系统 - 管理员</h1>
        <div class="user-info">
            <span>欢迎，${realName}</span>
            <a href="${pageContext.request.contextPath}/auth/logout">退出</a>
        </div>
    </div>

    <div class="container">
        <div class="sidebar">
            <a href="${pageContext.request.contextPath}/pages/admin/index.jsp" class="active">系统首页</a>
            <a href="${pageContext.request.contextPath}/user/list">用户管理</a>
            <a href="${pageContext.request.contextPath}/project/list">课题管理</a>
            <a href="${pageContext.request.contextPath}/selection/list">选题管理</a>
            <a href="${pageContext.request.contextPath}/defense/list">答辩管理</a>
        </div>

        <div class="main-content">
            <div class="stats">
                <div class="stat-card">
                    <h3>总用户数</h3>
                    <div class="number">9</div>
                </div>
                <div class="stat-card">
                    <h3>课题总数</h3>
                    <div class="number">8</div>
                </div>
                <div class="stat-card">
                    <h3>待审核选题</h3>
                    <div class="number">2</div>
                </div>
                <div class="stat-card">
                    <h3>已安排答辩</h3>
                    <div class="number">2</div>
                </div>
            </div>

            <div class="section">
                <h2>快速操作</h2>
                <div style="display: flex; gap: 15px; flex-wrap: wrap;">
                    <a href="${pageContext.request.contextPath}/user/list" style="padding: 10px 20px; background: #667eea; color: white; text-decoration: none; border-radius: 5px;">管理用户</a>
                    <a href="${pageContext.request.contextPath}/project/list" style="padding: 10px 20px; background: #28a745; color: white; text-decoration: none; border-radius: 5px;">管理课题</a>
                    <a href="${pageContext.request.contextPath}/selection/list" style="padding: 10px 20px; background: #17a2b8; color: white; text-decoration: none; border-radius: 5px;">管理选题</a>
                </div>
            </div>

            <div class="section">
                <h2>系统说明</h2>
                <p style="color: #666; line-height: 1.8;">
                    欢迎使用毕业设计课题管理系统。本系统用于管理毕业设计课题发布、学生选题、进度跟踪、答辩安排等全流程。
                </p>
                <ul style="margin-top: 15px; padding-left: 20px; color: #666; line-height: 1.8;">
                    <li>管理员可以管理所有用户和课题</li>
                    <li>教师可以发布课题并审核学生选题</li>
                    <li>学生可以浏览课题并申请选题</li>
                </ul>
            </div>
        </div>
    </div>
</body>
</html>
