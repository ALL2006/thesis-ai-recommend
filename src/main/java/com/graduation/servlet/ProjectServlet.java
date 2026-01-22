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
 * 课题管理Servlet
 */
public class ProjectServlet extends HttpServlet {

    private ProjectDAO projectDAO = new ProjectDAO();
    private SelectionDAO selectionDAO = new SelectionDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String pathInfo = request.getPathInfo();
        if (pathInfo == null) pathInfo = "";

        switch (pathInfo) {
            case "/list":
                handleList(request, response);
                break;
            case "/detail":
                handleDetail(request, response);
                break;
            case "/add":
                request.getRequestDispatcher("/pages/teacher/project-add.jsp").forward(request, response);
                break;
            case "/edit":
                showEditForm(request, response);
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
            case "/add":
                handleAdd(request, response);
                break;
            case "/edit":
                handleEdit(request, response);
                break;
            case "/delete":
                handleDelete(request, response);
                break;
            case "/publish":
                handlePublish(request, response);
                break;
            case "/close":
                handleClose(request, response);
                break;
            default:
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void handleList(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String teacherIdStr = request.getParameter("teacherId");
        String status = request.getParameter("status");
        String category = request.getParameter("category");
        String pageStr = request.getParameter("page");
        String pageSizeStr = request.getParameter("pageSize");

        int page = pageStr != null ? Integer.parseInt(pageStr) : 1;
        int pageSize = pageSizeStr != null ? Integer.parseInt(pageSizeStr) : 10;

        try {
            List<Project> projects;

            if (teacherIdStr != null && !teacherIdStr.isEmpty()) {
                // 教师查看自己的课题
                projects = projectDAO.findByTeacherId(Integer.parseInt(teacherIdStr));
            } else if ("published".equals(status)) {
                // 学生查看已发布的可选题
                projects = projectDAO.findAvailable();
            } else {
                // 管理员查看所有课题
                projects = projectDAO.findByPage(page, pageSize);
            }

            request.setAttribute("projects", projects);
            request.setAttribute("page", page);
            request.setAttribute("pageSize", pageSize);

            // 根据角色跳转到不同页面
            String userRole = (String) request.getSession().getAttribute("role");
            if ("admin".equals(userRole)) {
                request.getRequestDispatcher("/pages/admin/project-list.jsp").forward(request, response);
            } else if ("teacher".equals(userRole)) {
                request.getRequestDispatcher("/pages/teacher/project-list.jsp").forward(request, response);
            } else {
                request.getRequestDispatcher("/pages/student/project-list.jsp").forward(request, response);
            }
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "查询失败：" + e.getMessage());
            request.getRequestDispatcher("/pages/error/500.jsp").forward(request, response);
        }
    }

    private void handleDetail(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String projectIdStr = request.getParameter("id");
        if (projectIdStr == null || projectIdStr.isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        try {
            Project project = projectDAO.findById(Integer.parseInt(projectIdStr));
            if (project == null) {
                request.setAttribute("error", "课题不存在");
                request.getRequestDispatcher("/pages/error/404.jsp").forward(request, response);
                return;
            }

            request.setAttribute("project", project);
            request.getRequestDispatcher("/pages/common/project-detail.jsp").forward(request, response);
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "查询失败：" + e.getMessage());
            request.getRequestDispatcher("/pages/error/500.jsp").forward(request, response);
        }
    }

    private void showEditForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String projectIdStr = request.getParameter("id");
        if (projectIdStr == null || projectIdStr.isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        try {
            Project project = projectDAO.findById(Integer.parseInt(projectIdStr));
            if (project == null) {
                request.setAttribute("error", "课题不存在");
                request.getRequestDispatcher("/pages/error/404.jsp").forward(request, response);
                return;
            }

            request.setAttribute("project", project);
            request.getRequestDispatcher("/pages/teacher/project-edit.jsp").forward(request, response);
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "查询失败：" + e.getMessage());
            request.getRequestDispatcher("/pages/error/500.jsp").forward(request, response);
        }
    }

    private void handleAdd(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Integer teacherId = (Integer) request.getSession().getAttribute("userId");
        if (teacherId == null) {
            response.sendRedirect(request.getContextPath() + "/pages/login.jsp");
            return;
        }

        Project project = new Project();
        project.setTitle(request.getParameter("title"));
        project.setDescription(request.getParameter("description"));
        project.setTeacherId(teacherId);
        project.setCategory(request.getParameter("category"));
        project.setDifficulty(request.getParameter("difficulty"));
        project.setMaxStudents(Integer.parseInt(request.getParameter("maxStudents")));
        project.setStatus("draft");

        try {
            projectDAO.insert(project);
            response.sendRedirect(request.getContextPath() + "/project/list?teacherId=" + teacherId + "&success=发布成功");
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "发布失败：" + e.getMessage());
            request.getRequestDispatcher("/pages/teacher/project-add.jsp").forward(request, response);
        }
    }

    private void handleEdit(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String projectIdStr = request.getParameter("projectId");
        if (projectIdStr == null || projectIdStr.isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        try {
            Project project = projectDAO.findById(Integer.parseInt(projectIdStr));
            if (project == null) {
                request.setAttribute("error", "课题不存在");
                request.getRequestDispatcher("/pages/error/404.jsp").forward(request, response);
                return;
            }

            project.setTitle(request.getParameter("title"));
            project.setDescription(request.getParameter("description"));
            project.setCategory(request.getParameter("category"));
            project.setDifficulty(request.getParameter("difficulty"));
            project.setMaxStudents(Integer.parseInt(request.getParameter("maxStudents")));

            projectDAO.update(project);
            response.sendRedirect(request.getContextPath() + "/project/list?teacherId=" + project.getTeacherId() + "&success=更新成功");
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "更新失败：" + e.getMessage());
            request.getRequestDispatcher("/pages/teacher/project-edit.jsp").forward(request, response);
        }
    }

    private void handleDelete(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String projectIdStr = request.getParameter("id");
        if (projectIdStr == null || projectIdStr.isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        try {
            projectDAO.delete(Integer.parseInt(projectIdStr));
            response.sendRedirect(request.getContextPath() + "/project/list?success=删除成功");
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() + "/project/list?error=" + e.getMessage());
        }
    }

    private void handlePublish(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String projectIdStr = request.getParameter("id");
        if (projectIdStr == null || projectIdStr.isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        try {
            projectDAO.updateStatus(Integer.parseInt(projectIdStr), "published");
            response.sendRedirect(request.getContextPath() + "/project/list?success=发布成功");
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() + "/project/list?error=" + e.getMessage());
        }
    }

    private void handleClose(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String projectIdStr = request.getParameter("id");
        if (projectIdStr == null || projectIdStr.isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        try {
            projectDAO.updateStatus(Integer.parseInt(projectIdStr), "closed");
            response.sendRedirect(request.getContextPath() + "/project/list?success=关闭成功");
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() + "/project/list?error=" + e.getMessage());
        }
    }
}
