package com.graduation.servlet;

import com.graduation.service.StatsService;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;

/**
 * 统计数据Servlet
 */
public class StatsServlet extends HttpServlet {

    private StatsService statsService;

    @Override
    public void init() throws ServletException {
        statsService = new StatsService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String pathInfo = request.getPathInfo();
        if (pathInfo == null) pathInfo = "";

        switch (pathInfo) {
            case "/overview":
                handleOverview(request, response);
                break;
            case "/selection":
                handleSelection(request, response);
                break;
            case "/completion":
                handleCompletion(request, response);
                break;
            case "/teacher":
                handleTeacher(request, response);
                break;
            case "/dashboard":
                handleDashboard(request, response);
                break;
            default:
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    /**
     * 总览统计
     */
    private void handleOverview(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String userRole = (String) request.getSession().getAttribute("role");
        if (userRole == null || !"admin".equals(userRole)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        try {
            Map<String, Object> stats = statsService.getOverviewStats();
            request.setAttribute("overviewStats", stats);
            request.getRequestDispatcher("/pages/admin/stats-overview.jsp").forward(request, response);
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "查询失败：" + e.getMessage());
            request.getRequestDispatcher("/pages/error/500.jsp").forward(request, response);
        }
    }

    /**
     * 选题统计
     */
    private void handleSelection(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String userRole = (String) request.getSession().getAttribute("role");
        if (userRole == null || !"admin".equals(userRole)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        try {
            Map<String, Object> stats = statsService.getSelectionStats();
            request.setAttribute("selectionStats", stats);
            request.getRequestDispatcher("/pages/admin/stats-selection.jsp").forward(request, response);
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "查询失败：" + e.getMessage());
            request.getRequestDispatcher("/pages/error/500.jsp").forward(request, response);
        }
    }

    /**
     * 完成率统计
     */
    private void handleCompletion(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String userRole = (String) request.getSession().getAttribute("role");
        if (userRole == null || !"admin".equals(userRole)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        try {
            Map<String, Object> stats = statsService.getCompletionStats();
            request.setAttribute("completionStats", stats);
            request.getRequestDispatcher("/pages/admin/stats-completion.jsp").forward(request, response);
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "查询失败：" + e.getMessage());
            request.getRequestDispatcher("/pages/error/500.jsp").forward(request, response);
        }
    }

    /**
     * 教师统计
     */
    private void handleTeacher(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String userRole = (String) request.getSession().getAttribute("role");
        Integer userId = (Integer) request.getSession().getAttribute("userId");

        if (userRole == null) {
            response.sendRedirect(request.getContextPath() + "/pages/login.jsp");
            return;
        }

        Integer teacherId = userId;
        String teacherIdStr = request.getParameter("teacherId");
        if (teacherIdStr != null && !teacherIdStr.isEmpty()) {
            try {
                teacherId = Integer.parseInt(teacherIdStr);
            } catch (NumberFormatException e) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }
        }

        // 权限检查
        if (!"admin".equals(userRole) && !userId.equals(teacherId)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        try {
            Map<String, Object> stats = statsService.getTeacherStats(teacherId);
            request.setAttribute("teacherStats", stats);
            request.setAttribute("teacherId", teacherId);

            if ("admin".equals(userRole)) {
                request.getRequestDispatcher("/pages/admin/stats-teacher.jsp").forward(request, response);
            } else {
                request.getRequestDispatcher("/pages/teacher/stats.jsp").forward(request, response);
            }
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "查询失败：" + e.getMessage());
            request.getRequestDispatcher("/pages/error/500.jsp").forward(request, response);
        }
    }

    /**
     * 数据仪表板
     */
    private void handleDashboard(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String userRole = (String) request.getSession().getAttribute("role");
        if (userRole == null || !"admin".equals(userRole)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        try {
            Map<String, Object> overviewStats = statsService.getOverviewStats();
            Map<String, Object> selectionStats = statsService.getSelectionStats();
            Map<String, Object> completionStats = statsService.getCompletionStats();

            request.setAttribute("overviewStats", overviewStats);
            request.setAttribute("selectionStats", selectionStats);
            request.setAttribute("completionStats", completionStats);

            request.getRequestDispatcher("/pages/common/dashboard.jsp").forward(request, response);
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "查询失败：" + e.getMessage());
            request.getRequestDispatcher("/pages/error/500.jsp").forward(request, response);
        }
    }
}
