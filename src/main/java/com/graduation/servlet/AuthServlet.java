package com.graduation.servlet;

import com.graduation.dao.UserDAO;
import com.graduation.model.User;
import com.graduation.util.MD5Util;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * 认证Servlet
 * 处理登录、登出、注册
 */
public class AuthServlet extends HttpServlet {

    private UserDAO userDAO = new UserDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String pathInfo = request.getPathInfo();
        if (pathInfo == null) {
            pathInfo = "";
        }

        switch (pathInfo) {
            case "/login":
                handleLogin(request, response);
                break;
            case "/register":
                handleRegister(request, response);
                break;
            default:
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String pathInfo = request.getPathInfo();
        if (pathInfo == null) {
            pathInfo = "";
        }

        switch (pathInfo) {
            case "/logout":
                handleLogout(request, response);
                break;
            default:
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    /**
     * 处理登录请求
     */
    private void handleLogin(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        String captcha = request.getParameter("captcha");

        // 验证码验证（简化版，实际应从session获取）
        HttpSession session = request.getSession();

        // 参数验证
        if (username == null || username.trim().isEmpty() ||
            password == null || password.trim().isEmpty()) {
            request.setAttribute("error", "用户名和密码不能为空");
            request.getRequestDispatcher("/pages/login.jsp").forward(request, response);
            return;
        }

        try {
            // 查询用户
            String encryptedPassword = MD5Util.encrypt(password);
            User user = userDAO.findByUsernameAndPassword(username, encryptedPassword);

            if (user != null) {
                // 登录成功，保存用户信息到session
                session.setAttribute("user", user);
                session.setAttribute("userId", user.getUserId());
                session.setAttribute("username", user.getUsername());
                session.setAttribute("realName", user.getRealName());
                session.setAttribute("role", user.getRole());

                // 根据角色跳转到不同页面
                switch (user.getRole()) {
                    case "admin":
                        response.sendRedirect(request.getContextPath() + "/pages/admin/index.jsp");
                        break;
                    case "teacher":
                        response.sendRedirect(request.getContextPath() + "/pages/teacher/index.jsp");
                        break;
                    case "student":
                        response.sendRedirect(request.getContextPath() + "/pages/student/index.jsp");
                        break;
                    default:
                        response.sendRedirect(request.getContextPath() + "/pages/index.jsp");
                }
            } else {
                // 登录失败
                request.setAttribute("error", "用户名或密码错误");
                request.getRequestDispatcher("/pages/login.jsp").forward(request, response);
            }
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "登录失败：" + e.getMessage());
            request.getRequestDispatcher("/pages/login.jsp").forward(request, response);
        }
    }

    /**
     * 处理登出请求
     */
    private void handleLogout(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        session.invalidate();
        response.sendRedirect(request.getContextPath() + "/pages/login.jsp");
    }

    /**
     * 处理注册请求
     */
    private void handleRegister(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        String realName = request.getParameter("realName");
        String role = request.getParameter("role");
        String major = request.getParameter("major");
        String className = request.getParameter("className");
        String phone = request.getParameter("phone");
        String email = request.getParameter("email");

        // 参数验证
        if (username == null || username.trim().isEmpty() ||
            password == null || password.trim().isEmpty() ||
            realName == null || realName.trim().isEmpty() ||
            role == null || role.trim().isEmpty()) {
            request.setAttribute("error", "必填项不能为空");
            request.getRequestDispatcher("/pages/register.jsp").forward(request, response);
            return;
        }

        try {
            // 检查用户名是否已存在
            if (userDAO.existsByUsername(username)) {
                request.setAttribute("error", "用户名已存在");
                request.getRequestDispatcher("/pages/register.jsp").forward(request, response);
                return;
            }

            // 创建用户
            User user = new User();
            user.setUsername(username);
            user.setPassword(MD5Util.encrypt(password));
            user.setRealName(realName);
            user.setRole(role);
            user.setMajor(major);
            user.setClassName(className);
            user.setPhone(phone);
            user.setEmail(email);

            userDAO.insert(user);

            // 注册成功，跳转到登录页
            request.setAttribute("success", "注册成功，请登录");
            response.sendRedirect(request.getContextPath() + "/pages/login.jsp");
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "注册失败：" + e.getMessage());
            request.getRequestDispatcher("/pages/register.jsp").forward(request, response);
        }
    }
}
