package com.graduation.servlet;

import com.graduation.dao.RecommendationDAO;
import com.graduation.dao.StudentProfileDAO;
import com.graduation.model.Recommendation;
import com.graduation.model.StudentProfile;
import com.graduation.service.RecommendationService;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * 智能推荐Servlet
 */
public class RecommendServlet extends HttpServlet {

    private RecommendationDAO recommendationDAO;
    private RecommendationService recommendationService;
    private StudentProfileDAO studentProfileDAO;

    @Override
    public void init() throws ServletException {
        recommendationDAO = new RecommendationDAO();
        recommendationService = new RecommendationService();
        studentProfileDAO = new StudentProfileDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String pathInfo = request.getPathInfo();
        if (pathInfo == null) pathInfo = "";

        switch (pathInfo) {
            case "/list":
                handleList(request, response);
                break;
            default:
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String pathInfo = request.getPathInfo();
        if (pathInfo == null) pathInfo = "";

        switch (pathInfo) {
            case "/generate":
                handleGenerate(request, response);
                break;
            default:
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    /**
     * 查看推荐列表
     */
    private void handleList(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String studentIdStr = request.getParameter("studentId");
        Integer userId = (Integer) request.getSession().getAttribute("userId");
        String userRole = (String) request.getSession().getAttribute("role");

        if (studentIdStr == null || studentIdStr.isEmpty()) {
            studentIdStr = String.valueOf(userId);
        }

        Integer studentId;
        try {
            studentId = Integer.parseInt(studentIdStr);
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        // 权限检查
        if (!"admin".equals(userRole) && !userId.equals(studentId)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        try {
            // 检查学生画像是否存在
            StudentProfile profile = studentProfileDAO.findByStudentId(studentId);
            request.setAttribute("hasProfile", profile != null);

            // 获取推荐列表
            List<Recommendation> recommendations = recommendationDAO.findByStudentId(studentId);
            request.setAttribute("recommendations", recommendations);
            request.setAttribute("studentId", studentId);
            request.setAttribute("recommendCount", recommendations.size());

            request.getRequestDispatcher("/pages/student/recommend.jsp").forward(request, response);
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "查询失败：" + e.getMessage());
            request.getRequestDispatcher("/pages/error/500.jsp").forward(request, response);
        }
    }

    /**
     * 生成新推荐
     */
    private void handleGenerate(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Integer studentId = (Integer) request.getSession().getAttribute("userId");
        String userRole = (String) request.getSession().getAttribute("role");

        if (studentId == null || !"student".equals(userRole)) {
            response.sendRedirect(request.getContextPath() + "/pages/login.jsp");
            return;
        }

        try {
            // 检查学生画像是否存在
            StudentProfile profile = studentProfileDAO.findByStudentId(studentId);
            if (profile == null) {
                request.getSession().setAttribute("error", "请先完善您的学生画像信息");
                response.sendRedirect(request.getContextPath() + "/recommend/list?studentId=" + studentId);
                return;
            }

            // 生成推荐
            List<Recommendation> recommendations = recommendationService.generateRecommendations(studentId);

            if (recommendations.isEmpty()) {
                request.getSession().setAttribute("error", "暂无可推荐的课题，请稍后再试");
            } else {
                request.getSession().setAttribute("success", "成功生成" + recommendations.size() + "条推荐");
            }

            response.sendRedirect(request.getContextPath() + "/recommend/list?studentId=" + studentId);
        } catch (Exception e) {
            e.printStackTrace();
            request.getSession().setAttribute("error", "生成推荐失败：" + e.getMessage());
            response.sendRedirect(request.getContextPath() + "/recommend/list?studentId=" + studentId);
        }
    }
}
