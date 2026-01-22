package com.graduation.servlet;

import com.graduation.dao.UserDAO;
import com.graduation.model.User;
import com.graduation.util.MD5Util;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * 用户管理Servlet
 */
public class UserServlet extends HttpServlet {

    private UserDAO userDAO = new UserDAO();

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
            case "/password":
                handlePassword(request, response);
                break;
            default:
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void handleList(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String role = request.getParameter("role");
        String pageStr = request.getParameter("page");
        String pageSizeStr = request.getParameter("pageSize");

        int page = pageStr != null ? Integer.parseInt(pageStr) : 1;
        int pageSize = pageSizeStr != null ? Integer.parseInt(pageSizeStr) : 10;

        try {
            List<User> users;
            int total;

            if (role != null && !role.isEmpty()) {
                users = userDAO.findByRoleAndPage(role, page, pageSize);
                total = userDAO.countByRole(role);
            } else {
                users = userDAO.findByPage(page, pageSize);
                total = userDAO.count();
            }

            request.setAttribute("users", users);
            request.setAttribute("total", total);
            request.setAttribute("page", page);
            request.setAttribute("pageSize", pageSize);
            request.setAttribute("totalPages", (int) Math.ceil((double) total / pageSize));

            request.getRequestDispatcher("/pages/admin/user-list.jsp").forward(request, response);
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "查询失败：" + e.getMessage());
            request.getRequestDispatcher("/pages/error/500.jsp").forward(request, response);
        }
    }

    private void handleDetail(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String userIdStr = request.getParameter("id");
        if (userIdStr == null || userIdStr.isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        try {
            User user = userDAO.findById(Integer.parseInt(userIdStr));
            if (user == null) {
                request.setAttribute("error", "用户不存在");
                request.getRequestDispatcher("/pages/error/404.jsp").forward(request, response);
                return;
            }

            request.setAttribute("user", user);
            request.getRequestDispatcher("/pages/admin/user-detail.jsp").forward(request, response);
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "查询失败：" + e.getMessage());
            request.getRequestDispatcher("/pages/error/500.jsp").forward(request, response);
        }
    }

    private void handleAdd(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = new User();
        user.setUsername(request.getParameter("username"));
        user.setPassword(MD5Util.encrypt(request.getParameter("password")));
        user.setRealName(request.getParameter("realName"));
        user.setRole(request.getParameter("role"));
        user.setMajor(request.getParameter("major"));
        user.setClassName(request.getParameter("className"));
        user.setPhone(request.getParameter("phone"));
        user.setEmail(request.getParameter("email"));

        try {
            userDAO.insert(user);
            response.sendRedirect(request.getContextPath() + "/user/list?success=添加成功");
        } catch (Exception e) {
            request.setAttribute("error", "添加失败：" + e.getMessage());
            request.getRequestDispatcher("/pages/admin/user-add.jsp").forward(request, response);
        }
    }

    private void handleEdit(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String userIdStr = request.getParameter("userId");
        if (userIdStr == null || userIdStr.isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        try {
            User user = userDAO.findById(Integer.parseInt(userIdStr));
            if (user == null) {
                request.setAttribute("error", "用户不存在");
                request.getRequestDispatcher("/pages/error/404.jsp").forward(request, response);
                return;
            }

            user.setRealName(request.getParameter("realName"));
            user.setMajor(request.getParameter("major"));
            user.setClassName(request.getParameter("className"));
            user.setPhone(request.getParameter("phone"));
            user.setEmail(request.getParameter("email"));

            userDAO.update(user);
            response.sendRedirect(request.getContextPath() + "/user/list?success=更新成功");
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "更新失败：" + e.getMessage());
            request.getRequestDispatcher("/pages/admin/user-edit.jsp").forward(request, response);
        }
    }

    private void handleDelete(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String userIdStr = request.getParameter("id");
        if (userIdStr == null || userIdStr.isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        try {
            userDAO.delete(Integer.parseInt(userIdStr));
            response.sendRedirect(request.getContextPath() + "/user/list?success=删除成功");
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() + "/user/list?error=" + e.getMessage());
        }
    }

    private void handlePassword(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String userIdStr = request.getParameter("userId");
        String oldPassword = request.getParameter("oldPassword");
        String newPassword = request.getParameter("newPassword");

        if (userIdStr == null || oldPassword == null || newPassword == null) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        try {
            User user = userDAO.findById(Integer.parseInt(userIdStr));
            if (user == null) {
                request.setAttribute("error", "用户不存在");
                request.getRequestDispatcher("/pages/error/404.jsp").forward(request, response);
                return;
            }

            // 验证旧密码
            if (!MD5Util.verify(oldPassword, user.getPassword())) {
                request.setAttribute("error", "原密码错误");
                request.getRequestDispatcher("/pages/common/password.jsp").forward(request, response);
                return;
            }

            // 更新密码
            userDAO.updatePassword(user.getUserId(), MD5Util.encrypt(newPassword));
            response.sendRedirect(request.getContextPath() + "/pages/common/password.jsp?success=密码修改成功");
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "修改失败：" + e.getMessage());
            request.getRequestDispatcher("/pages/common/password.jsp").forward(request, response);
        }
    }
}
