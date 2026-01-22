package com.graduation.servlet;

import com.graduation.dao.ProjectDAO;
import com.graduation.dao.SelectionDAO;
import com.graduation.model.Project;
import com.graduation.model.Selection;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * 选题管理Servlet
 */
public class SelectionServlet extends HttpServlet {

    private SelectionDAO selectionDAO = new SelectionDAO();
    private ProjectDAO projectDAO = new ProjectDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String pathInfo = request.getPathInfo();
        if (pathInfo == null) pathInfo = "";

        switch (pathInfo) {
            case "/list":
                handleList(request, response);
                break;
            case "/my":
                handleMy(request, response);
                break;
            case "/pending":
                handlePending(request, response);
                break;
            case "/detail":
                handleDetail(request, response);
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
            case "/apply":
                handleApply(request, response);
                break;
            case "/approve":
                handleApprove(request, response);
                break;
            case "/reject":
                handleReject(request, response);
                break;
            case "/cancel":
                handleCancel(request, response);
                break;
            default:
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void handleList(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            List<Selection> selections = selectionDAO.findAll();
            request.setAttribute("selections", selections);

            String userRole = (String) request.getSession().getAttribute("role");
            if ("admin".equals(userRole)) {
                request.getRequestDispatcher("/pages/admin/selection-list.jsp").forward(request, response);
            } else if ("teacher".equals(userRole)) {
                request.getRequestDispatcher("/pages/teacher/selection-list.jsp").forward(request, response);
            } else {
                response.sendRedirect(request.getContextPath() + "/pages/index.jsp");
            }
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "查询失败：" + e.getMessage());
            request.getRequestDispatcher("/pages/error/500.jsp").forward(request, response);
        }
    }

    private void handleMy(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Integer studentId = (Integer) request.getSession().getAttribute("userId");
        if (studentId == null) {
            response.sendRedirect(request.getContextPath() + "/pages/login.jsp");
            return;
        }

        try {
            List<Selection> selections = selectionDAO.findByStudentId(studentId);
            request.setAttribute("selections", selections);
            request.getRequestDispatcher("/pages/student/my-project.jsp").forward(request, response);
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "查询失败：" + e.getMessage());
            request.getRequestDispatcher("/pages/error/500.jsp").forward(request, response);
        }
    }

    private void handlePending(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            List<Selection> selections = selectionDAO.findByStatus("pending");
            request.setAttribute("selections", selections);
            request.getRequestDispatcher("/pages/teacher/selection-pending.jsp").forward(request, response);
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "查询失败：" + e.getMessage());
            request.getRequestDispatcher("/pages/error/500.jsp").forward(request, response);
        }
    }

    private void handleDetail(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String selectionIdStr = request.getParameter("id");
        if (selectionIdStr == null || selectionIdStr.isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        try {
            Selection selection = selectionDAO.findById(Integer.parseInt(selectionIdStr));
            if (selection == null) {
                request.setAttribute("error", "选题不存在");
                request.getRequestDispatcher("/pages/error/404.jsp").forward(request, response);
                return;
            }

            request.setAttribute("selection", selection);
            request.getRequestDispatcher("/pages/common/selection-detail.jsp").forward(request, response);
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "查询失败：" + e.getMessage());
            request.getRequestDispatcher("/pages/error/500.jsp").forward(request, response);
        }
    }

    private void handleApply(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Integer studentId = (Integer) request.getSession().getAttribute("userId");
        if (studentId == null) {
            response.sendRedirect(request.getContextPath() + "/pages/login.jsp");
            return;
        }

        String projectIdStr = request.getParameter("projectId");
        if (projectIdStr == null || projectIdStr.isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        try {
            int projectId = Integer.parseInt(projectIdStr);

            // 检查课题是否存在且可选题
            Project project = projectDAO.findById(projectId);
            if (project == null || !project.isAvailable()) {
                request.setAttribute("error", "课题不存在或不可选");
                request.getRequestDispatcher("/pages/student/project-list.jsp").forward(request, response);
                return;
            }

            // 检查学生是否已有已批准的选题
            int approvedCount = selectionDAO.countApprovedByStudentId(studentId);
            if (approvedCount > 0) {
                request.setAttribute("error", "您已有一个已批准的选题，不能再选其他课题");
                request.getRequestDispatcher("/pages/student/project-list.jsp").forward(request, response);
                return;
            }

            // 检查是否已申请过该课题
            if (selectionDAO.existsSelection(studentId, projectId)) {
                request.setAttribute("error", "您已申请过该课题");
                request.getRequestDispatcher("/pages/student/project-list.jsp").forward(request, response);
                return;
            }

            // 创建选题申请
            Selection selection = new Selection();
            selection.setProjectId(projectId);
            selection.setStudentId(studentId);
            selectionDAO.insert(selection);

            response.sendRedirect(request.getContextPath() + "/selection/my?success=申请成功，等待教师审核");
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "申请失败：" + e.getMessage());
            request.getRequestDispatcher("/pages/student/project-list.jsp").forward(request, response);
        }
    }

    private void handleApprove(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String selectionIdStr = request.getParameter("id");
        if (selectionIdStr == null || selectionIdStr.isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        try {
            Selection selection = selectionDAO.findById(Integer.parseInt(selectionIdStr));
            if (selection == null) {
                request.setAttribute("error", "选题不存在");
                request.getRequestDispatcher("/pages/error/404.jsp").forward(request, response);
                return;
            }

            // 更新选题状态为已批准
            selectionDAO.updateStatus(Integer.parseInt(selectionIdStr), "approved");

            // 更新课题的当前学生数
            projectDAO.updateCurrentStudents(selection.getProjectId(), 1);

            response.sendRedirect(request.getContextPath() + "/selection/pending?success=批准成功");
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() + "/selection/pending?error=" + e.getMessage());
        }
    }

    private void handleReject(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String selectionIdStr = request.getParameter("id");
        if (selectionIdStr == null || selectionIdStr.isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        try {
            selectionDAO.updateStatus(Integer.parseInt(selectionIdStr), "rejected");
            response.sendRedirect(request.getContextPath() + "/selection/pending?success=已拒绝");
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() + "/selection/pending?error=" + e.getMessage());
        }
    }

    private void handleCancel(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Integer studentId = (Integer) request.getSession().getAttribute("userId");
        if (studentId == null) {
            response.sendRedirect(request.getContextPath() + "/pages/login.jsp");
            return;
        }

        String selectionIdStr = request.getParameter("id");
        if (selectionIdStr == null || selectionIdStr.isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        try {
            Selection selection = selectionDAO.findById(Integer.parseInt(selectionIdStr));
            if (selection == null) {
                request.setAttribute("error", "选题不存在");
                request.getRequestDispatcher("/pages/error/404.jsp").forward(request, response);
                return;
            }

            // 只有待审核和已批准的可以取消
            if (!selection.isPending() && !selection.isApproved()) {
                request.setAttribute("error", "该选题状态不允许取消");
                request.getRequestDispatcher("/pages/student/my-project.jsp").forward(request, response);
                return;
            }

            // 如果已批准，需要减少课题的学生数
            if (selection.isApproved()) {
                projectDAO.updateCurrentStudents(selection.getProjectId(), -1);
            }

            // 更新状态为已取消
            selectionDAO.updateStatus(Integer.parseInt(selectionIdStr), "cancelled");

            response.sendRedirect(request.getContextPath() + "/selection/my?success=退选成功");
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() + "/selection/my?error=" + e.getMessage());
        }
    }
}
