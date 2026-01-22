package com.graduation.servlet;

import com.graduation.dao.MessageDAO;
import com.graduation.dao.UserDAO;
import com.graduation.model.Message;
import com.graduation.model.User;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * 消息管理Servlet
 */
public class MessageServlet extends HttpServlet {

    private MessageDAO messageDAO;
    private UserDAO userDAO;

    @Override
    public void init() throws ServletException {
        messageDAO = new MessageDAO();
        userDAO = new UserDAO();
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
            case "/count":
                handleCount(request, response);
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
            case "/send":
                handleSend(request, response);
                break;
            case "/read":
                handleRead(request, response);
                break;
            case "/readAll":
                handleReadAll(request, response);
                break;
            case "/delete":
                handleDelete(request, response);
                break;
            default:
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    /**
     * 消息列表
     */
    private void handleList(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Integer userId = (Integer) request.getSession().getAttribute("userId");
        if (userId == null) {
            response.sendRedirect(request.getContextPath() + "/pages/login.jsp");
            return;
        }

        String showUnreadOnly = request.getParameter("unread");

        try {
            List<Message> messages;
            if ("true".equals(showUnreadOnly)) {
                messages = messageDAO.findUnreadByReceiverId(userId);
            } else {
                messages = messageDAO.findByReceiverId(userId);
            }

            int unreadCount = messageDAO.countUnread(userId);

            request.setAttribute("messages", messages);
            request.setAttribute("unreadCount", unreadCount);
            request.setAttribute("totalCount", messages.size());

            request.getRequestDispatcher("/pages/common/message.jsp").forward(request, response);
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "查询失败：" + e.getMessage());
            request.getRequestDispatcher("/pages/error/500.jsp").forward(request, response);
        }
    }

    /**
     * 未读消息数量（AJAX调用）
     */
    private void handleCount(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Integer userId = (Integer) request.getSession().getAttribute("userId");
        if (userId == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        try {
            int count = messageDAO.countUnread(userId);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"count\": " + count + "}");
        } catch (Exception e) {
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * 消息详情
     */
    private void handleDetail(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String messageIdStr = request.getParameter("id");
        if (messageIdStr == null || messageIdStr.isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        Integer userId = (Integer) request.getSession().getAttribute("userId");
        if (userId == null) {
            response.sendRedirect(request.getContextPath() + "/pages/login.jsp");
            return;
        }

        try {
            Integer messageId = Integer.parseInt(messageIdStr);
            Message message = messageDAO.findById(messageId);

            if (message == null) {
                request.setAttribute("error", "消息不存在");
                request.getRequestDispatcher("/pages/error/404.jsp").forward(request, response);
                return;
            }

            // 权限检查
            if (!message.getReceiverId().equals(userId)) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN);
                return;
            }

            // 自动标记为已读
            if (!message.getIsRead()) {
                messageDAO.markAsRead(messageId);
                message.setIsRead(true);
            }

            request.setAttribute("message", message);
            request.getRequestDispatcher("/pages/common/message-detail.jsp").forward(request, response);
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "查询失败：" + e.getMessage());
            request.getRequestDispatcher("/pages/error/500.jsp").forward(request, response);
        }
    }

    /**
     * 发送消息
     */
    private void handleSend(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Integer senderId = (Integer) request.getSession().getAttribute("userId");
        String senderRole = (String) request.getSession().getAttribute("role");

        if (senderId == null || senderRole == null) {
            response.sendRedirect(request.getContextPath() + "/pages/login.jsp");
            return;
        }

        // 只有管理员和教师可以发送消息
        if (!"admin".equals(senderRole) && !"teacher".equals(senderRole)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        String receiverIdStr = request.getParameter("receiverId");
        String title = request.getParameter("title");
        String content = request.getParameter("content");

        if (receiverIdStr == null || title == null || title.trim().isEmpty() ||
            content == null || content.trim().isEmpty()) {
            request.getSession().setAttribute("error", "请填写完整信息");
            response.sendRedirect(request.getContextPath() + "/message/list");
            return;
        }

        try {
            Integer receiverId = Integer.parseInt(receiverIdStr);

            // 验证接收者存在
            User receiver = userDAO.findById(receiverId);
            if (receiver == null) {
                request.getSession().setAttribute("error", "接收者不存在");
                response.sendRedirect(request.getContextPath() + "/message/list");
                return;
            }

            Message message = new Message();
            message.setReceiverId(receiverId);
            message.setTitle(title.trim());
            message.setContent(content.trim());

            messageDAO.insert(message);

            request.getSession().setAttribute("success", "消息发送成功");
            response.sendRedirect(request.getContextPath() + "/message/list");
        } catch (Exception e) {
            e.printStackTrace();
            request.getSession().setAttribute("error", "发送失败：" + e.getMessage());
            response.sendRedirect(request.getContextPath() + "/message/list");
        }
    }

    /**
     * 标记消息为已读
     */
    private void handleRead(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Integer userId = (Integer) request.getSession().getAttribute("userId");
        if (userId == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        String messageIdStr = request.getParameter("id");
        if (messageIdStr == null || messageIdStr.isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        try {
            Integer messageId = Integer.parseInt(messageIdStr);
            messageDAO.markAsRead(messageId);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"success\": true}");
        } catch (Exception e) {
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * 标记所有消息为已读
     */
    private void handleReadAll(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Integer userId = (Integer) request.getSession().getAttribute("userId");
        if (userId == null) {
            response.sendRedirect(request.getContextPath() + "/pages/login.jsp");
            return;
        }

        try {
            messageDAO.markAllAsRead(userId);
            request.getSession().setAttribute("success", "已标记所有消息为已读");
            response.sendRedirect(request.getContextPath() + "/message/list");
        } catch (Exception e) {
            e.printStackTrace();
            request.getSession().setAttribute("error", "操作失败：" + e.getMessage());
            response.sendRedirect(request.getContextPath() + "/message/list");
        }
    }

    /**
     * 删除消息
     */
    private void handleDelete(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Integer userId = (Integer) request.getSession().getAttribute("userId");
        if (userId == null) {
            response.sendRedirect(request.getContextPath() + "/pages/login.jsp");
            return;
        }

        String messageIdStr = request.getParameter("id");
        if (messageIdStr == null || messageIdStr.isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        try {
            Integer messageId = Integer.parseInt(messageIdStr);
            Message message = messageDAO.findById(messageId);

            if (message == null) {
                request.getSession().setAttribute("error", "消息不存在");
                response.sendRedirect(request.getContextPath() + "/message/list");
                return;
            }

            // 权限检查
            if (!message.getReceiverId().equals(userId)) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN);
                return;
            }

            messageDAO.delete(messageId);
            request.getSession().setAttribute("success", "删除成功");
            response.sendRedirect(request.getContextPath() + "/message/list");
        } catch (Exception e) {
            e.printStackTrace();
            request.getSession().setAttribute("error", "删除失败：" + e.getMessage());
            response.sendRedirect(request.getContextPath() + "/message/list");
        }
    }
}
