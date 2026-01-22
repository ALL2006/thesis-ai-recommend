<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>用户管理 - 毕业设计课题管理系统</title>
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body { font-family: 'Segoe UI', sans-serif; background: #f5f5f5; }
        .header { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white; padding: 20px 30px; display: flex; justify-content: space-between; align-items: center; }
        .user-info { display: flex; align-items: center; gap: 20px; }
        .user-info a { color: white; text-decoration: none; padding: 8px 20px; background: rgba(255,255,255,0.2); border-radius: 5px; }
        .container { display: flex; min-height: calc(100vh - 80px); }
        .sidebar { width: 250px; background: white; padding: 20px 0; box-shadow: 2px 0 10px rgba(0,0,0,0.05); }
        .sidebar a { display: block; padding: 15px 30px; color: #333; text-decoration: none; }
        .sidebar a:hover, .sidebar a.active { background: #f0f0f0; border-left: 4px solid #667eea; }
        .main-content { flex: 1; padding: 30px; }
        .section { background: white; padding: 25px; border-radius: 10px; box-shadow: 0 2px 10px rgba(0,0,0,0.05); }
        .section h2 { color: #333; margin-bottom: 20px; }
        .toolbar { display: flex; gap: 10px; margin-bottom: 20px; }
        .btn { padding: 10px 20px; border: none; border-radius: 5px; cursor: pointer; text-decoration: none; }
        .btn-primary { background: #667eea; color: white; }
        .table { width: 100%; border-collapse: collapse; }
        .table th, .table td { padding: 12px; text-align: left; border-bottom: 1px solid #eee; }
        .table th { background: #f9f9f9; color: #666; }
        .badge { padding: 4px 12px; border-radius: 20px; font-size: 12px; }
        .badge-admin { background: #d1ecf1; color: #0c5460; }
        .badge-teacher { background: #d4edda; color: #155724; }
        .badge-student { background: #fff3cd; color: #856404; }
        .pagination { display: flex; justify-content: center; gap: 10px; margin-top: 20px; }
        .pagination a { padding: 8px 16px; border: 1px solid #ddd; border-radius: 5px; text-decoration: none; color: #333; }
        .pagination a.active { background: #667eea; color: white; border-color: #667eea; }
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
            <a href="${pageContext.request.contextPath}/pages/admin/index.jsp">系统首页</a>
            <a href="${pageContext.request.contextPath}/user/list" class="active">用户管理</a>
            <a href="${pageContext.request.contextPath}/project/list">课题管理</a>
            <a href="${pageContext.request.contextPath}/selection/list">选题管理</a>
            <a href="${pageContext.request.contextPath}/defense/list">答辩管理</a>
        </div>

        <div class="main-content">
            <div class="section">
                <h2>用户管理</h2>
                <div class="toolbar">
                    <form method="get" style="display: flex; gap: 10px;">
                        <select name="role" style="padding: 10px; border: 1px solid #ddd; border-radius: 5px;">
                            <option value="">全部角色</option>
                            <option value="admin" ${param.role == 'admin' ? 'selected' : ''}>管理员</option>
                            <option value="teacher" ${param.role == 'teacher' ? 'selected' : ''}>教师</option>
                            <option value="student" ${param.role == 'student' ? 'selected' : ''}>学生</option>
                        </select>
                        <button type="submit" class="btn btn-primary">筛选</button>
                    </form>
                </div>

                <table class="table">
                    <thead>
                        <tr>
                            <th>ID</th>
                            <th>用户名</th>
                            <th>姓名</th>
                            <th>角色</th>
                            <th>专业</th>
                            <th>班级</th>
                            <th>电话</th>
                            <th>邮箱</th>
                            <th>注册时间</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach items="${users}" var="user">
                            <tr>
                                <td>${user.userId}</td>
                                <td>${user.username}</td>
                                <td>${user.realName}</td>
                                <td><span class="badge badge-${user.role}">${user.role}</span></td>
                                <td>${user.major}</td>
                                <td>${user.className}</td>
                                <td>${user.phone}</td>
                                <td>${user.email}</td>
                                <td>${user.createTime}</td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>

                <div class="pagination">
                    <c:if test="${page > 1}">
                        <a href="?page=${page - 1}&pageSize=${pageSize}&role=${param.role}">上一页</a>
                    </c:if>
                    <c:forEach begin="1" end="${totalPages}" var="i">
                        <a href="?page=${i}&pageSize=${pageSize}&role=${param.role}" class="${i == page ? 'active' : ''}">${i}</a>
                    </c:forEach>
                    <c:if test="${page < totalPages}">
                        <a href="?page=${page + 1}&pageSize=${pageSize}&role=${param.role}">下一页</a>
                    </c:if>
                </div>

                <p style="margin-top: 20px; color: #666;">共 ${total} 条记录，第 ${page}/${totalPages} 页</p>
            </div>
        </div>
    </div>
</body>
</html>
