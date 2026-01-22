<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>数据仪表板 - 毕业设计课题管理系统</title>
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
            max-width: 1400px;
            margin: 30px auto;
            padding: 0 20px;
        }

        .dashboard-grid {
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
            text-align: center;
        }

        .stat-icon {
            font-size: 40px;
            margin-bottom: 15px;
        }

        .stat-value {
            font-size: 36px;
            font-weight: 700;
            color: #667eea;
            margin-bottom: 5px;
        }

        .stat-label {
            color: #666;
            font-size: 14px;
        }

        .stat-card.blue .stat-value {
            color: #667eea;
        }

        .stat-card.green .stat-value {
            color: #28a745;
        }

        .stat-card.orange .stat-value {
            color: #ffc107;
        }

        .stat-card.red .stat-value {
            color: #dc3545;
        }

        .chart-section {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(400px, 1fr));
            gap: 20px;
        }

        .chart-card {
            background: white;
            padding: 25px;
            border-radius: 10px;
            box-shadow: 0 2px 10px rgba(0,0,0,0.05);
        }

        .chart-title {
            font-size: 18px;
            font-weight: 600;
            color: #333;
            margin-bottom: 20px;
            padding-bottom: 15px;
            border-bottom: 1px solid #eee;
        }

        .bar-chart {
            display: flex;
            flex-direction: column;
            gap: 15px;
        }

        .bar-item {
            display: flex;
            align-items: center;
            gap: 15px;
        }

        .bar-label {
            width: 120px;
            font-size: 14px;
            color: #666;
        }

        .bar-wrapper {
            flex: 1;
            height: 30px;
            background: #f0f0f0;
            border-radius: 5px;
            overflow: hidden;
        }

        .bar-fill {
            height: 100%;
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            display: flex;
            align-items: center;
            justify-content: flex-end;
            padding-right: 10px;
            color: white;
            font-size: 12px;
            font-weight: 600;
            transition: width 0.3s;
        }

        .bar-fill.green {
            background: linear-gradient(135deg, #28a745 0%, #20c997 100%);
        }

        .bar-fill.orange {
            background: linear-gradient(135deg, #ffc107 0%, #fd7e14 100%);
        }

        .bar-fill.red {
            background: linear-gradient(135deg, #dc3545 0%, #e74c3c 100%);
        }

        .grade-grid {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
            gap: 15px;
        }

        .grade-item {
            background: #f8f9fa;
            padding: 15px;
            border-radius: 5px;
            text-align: center;
        }

        .grade-label {
            font-size: 14px;
            color: #666;
            margin-bottom: 5px;
        }

        .grade-count {
            font-size: 24px;
            font-weight: 600;
            color: #333;
        }
    </style>
</head>
<body>
    <div class="header">
        <h1>毕业设计课题管理系统 - 数据仪表板</h1>
        <div class="user-info">
            <span>欢迎，${realName}</span>
            <a href="${pageContext.request.contextPath}/auth/logout">退出</a>
        </div>
    </div>

    <div class="container">
        <div class="dashboard-grid">
            <div class="stat-card blue">
                <div class="stat-icon">👨‍🎓</div>
                <div class="stat-value">${overviewStats.totalStudents}</div>
                <div class="stat-label">总学生数</div>
            </div>
            <div class="stat-card green">
                <div class="stat-icon">📚</div>
                <div class="stat-value">${overviewStats.totalProjects}</div>
                <div class="stat-label">总课题数</div>
            </div>
            <div class="stat-card orange">
                <div class="stat-icon">✅</div>
                <div class="stat-value">${overviewStats.totalSelections}</div>
                <div class="stat-label">已选题数</div>
            </div>
            <div class="stat-card red">
                <div class="stat-icon">📊</div>
                <div class="stat-value">${overviewStats.selectionRate}%</div>
                <div class="stat-label">选题率</div>
            </div>
        </div>

        <div class="chart-section">
            <div class="chart-card">
                <div class="chart-title">课题类别分布</div>
                <div class="bar-chart">
                    <c:forEach var="entry" items="${selectionStats.categoryDistribution}">
                        <div class="bar-item">
                            <div class="bar-label">${entry.key}</div>
                            <div class="bar-wrapper">
                                <div class="bar-fill" style="width: ${entry.value * 100 / overviewStats.totalProjects}%">${entry.value}</div>
                            </div>
                        </div>
                    </c:forEach>
                </div>
            </div>

            <div class="chart-card">
                <div class="chart-title">课题难度分布</div>
                <div class="bar-chart">
                    <c:forEach var="entry" items="${selectionStats.difficultyDistribution}">
                        <c:set var="difficultyColor" value=""/>
                        <c:if test="${entry.key == 'easy'}"><c:set var="difficultyColor" value="green"/></c:if>
                        <c:if test="${entry.key == 'medium'}"><c:set var="difficultyColor" value="orange"/></c:if>
                        <c:if test="${entry.key == 'hard'}"><c:set var="difficultyColor" value="red"/></c:if>
                        <div class="bar-item">
                            <div class="bar-label">
                                <c:if test="${entry.key == 'easy'}">简单</c:if>
                                <c:if test="${entry.key == 'medium'}">中等</c:if>
                                <c:if test="${entry.key == 'hard'}">困难</c:if>
                            </div>
                            <div class="bar-wrapper">
                                <div class="bar-fill ${difficultyColor}" style="width: ${not empty overviewStats.totalProjects && overviewStats.totalProjects > 0 ? entry.value * 100 / overviewStats.totalProjects : 0}%">${entry.value}</div>
                            </div>
                        </div>
                    </c:forEach>
                </div>
            </div>

            <div class="chart-card">
                <div class="chart-title">成绩分布</div>
                <div class="grade-grid">
                    <c:forEach var="entry" items="${completionStats.gradeDistribution}">
                        <div class="grade-item">
                            <div class="grade-label">${entry.key}</div>
                            <div class="grade-count">${entry.value}</div>
                        </div>
                    </c:forEach>
                </div>
            </div>

            <div class="chart-card">
                <div class="chart-title">完成情况</div>
                <div class="bar-chart">
                    <div class="bar-item">
                        <div class="bar-label">完成率</div>
                        <div class="bar-wrapper">
                            <div class="bar-fill green" style="width: ${completionStats.completionRate}%">${completionStats.completionRate}%</div>
                        </div>
                    </div>
                    <div class="bar-item">
                        <div class="bar-label">已答辩</div>
                        <div class="bar-wrapper">
                            <div class="bar-fill" style="width: ${not empty overviewStats.totalSelections && overviewStats.totalSelections > 0 ? completionStats.defendedCount * 100 / overviewStats.totalSelections : 0}%">${completionStats.defendedCount}</div>
                        </div>
                    </div>
                    <div class="bar-item">
                        <div class="bar-label">平均分</div>
                        <div class="bar-wrapper">
                            <div class="bar-fill orange" style="width: ${not empty completionStats.avgScore ? completionStats.avgScore : 0}%">${completionStats.avgScore}</div>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>
</body>
</html>
