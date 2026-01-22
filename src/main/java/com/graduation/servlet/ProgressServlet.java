package com.graduation.servlet;

import com.graduation.dao.ProgressDAO;
import com.graduation.dao.SelectionDAO;
import com.graduation.model.Progress;
import com.graduation.model.Selection;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Timestamp;
import java.util.List;

/**
 * 进度管理Servlet
 */
public class ProgressServlet extends HttpServlet {

    private ProgressDAO progressDAO = new ProgressDAO();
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
            case "/submit":
                handleSubmit(request, response);
                break;
            case "/review":
                handleReview(request, response);
                break;
            case "/delete":
                handleDelete(request, response);
                break;
            default:
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void handleList(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String selectionIdStr = request.getParameter("selectionId");
        if (selectionIdStr == null || selectionIdStr.isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        try {
            List<Progress> progressList = progressDAO.findBySelectionId(Integer.parseInt(selectionIdStr));
            request.setAttribute("progressList", progressList);
            request.setAttribute("selectionId", selectionIdStr);

            Selection selection = selectionDAO.findById(Integer.parseInt(selectionIdStr));
            request.setAttribute("selection", selection);

            request.getRequestDispatcher("/pages/common/progress-list.jsp").forward(request, response);
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "查询失败：" + e.getMessage());
            request.getRequestDispatcher("/pages/error/500.jsp").forward(request, response);
        }
    }

    private void handleDetail(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String progressIdStr = request.getParameter("id");
        if (progressIdStr == null || progressIdStr.isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        try {
            Progress progress = progressDAO.findById(Integer.parseInt(progressIdStr));
            if (progress == null) {
                request.setAttribute("error", "进度记录不存在");
                request.getRequestDispatcher("/pages/error/404.jsp").forward(request, response);
                return;
            }

            request.setAttribute("progress", progress);
            request.getRequestDispatcher("/pages/common/progress-detail.jsp").forward(request, response);
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "查询失败：" + e.getMessage());
            request.getRequestDispatcher("/pages/error/500.jsp").forward(request, response);
        }
    }

    private void handleSubmit(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String selectionIdStr = request.getParameter("selectionId");
        String weekNumberStr = request.getParameter("weekNumber");
        String content = request.getParameter("content");

        if (selectionIdStr == null || weekNumberStr == null || content == null) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        try {
            int selectionId = Integer.parseInt(selectionIdStr);
            int weekNumber = Integer.parseInt(weekNumberStr);

            // 检查是否已存在该周的进度
            Progress existingProgress = progressDAO.findBySelectionIdAndWeek(selectionId, weekNumber);

            if (existingProgress != null) {
                // 更新已有进度
                existingProgress.setContent(content);
                existingProgress.setSubmitTime(new Timestamp(System.currentTimeMillis()));
                progressDAO.update(existingProgress);
            } else {
                // 插入新进度
                Progress progress = new Progress();
                progress.setSelectionId(selectionId);
                progress.setWeekNumber(weekNumber);
                progress.setContent(content);
                progress.setSubmitTime(new Timestamp(System.currentTimeMillis()));
                progressDAO.insert(progress);
            }

            response.sendRedirect(request.getContextPath() + "/progress/list?selectionId=" + selectionId + "&success=提交成功");
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "提交失败：" + e.getMessage());
            request.getRequestDispatcher("/pages/student/progress-submit.jsp").forward(request, response);
        }
    }

    private void handleReview(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String progressIdStr = request.getParameter("progressId");
        String comment = request.getParameter("comment");

        if (progressIdStr == null || comment == null) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        try {
            progressDAO.review(Integer.parseInt(progressIdStr), comment);

            // 获取进度信息以返回
            Progress progress = progressDAO.findById(Integer.parseInt(progressIdStr));
            if (progress != null) {
                response.sendRedirect(request.getContextPath() + "/progress/list?selectionId=" + progress.getSelectionId() + "&success=批阅成功");
            } else {
                response.sendRedirect(request.getContextPath() + "/selection/pending?success=批阅成功");
            }
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() + "/selection/pending?error=" + e.getMessage());
        }
    }

    private void handleDelete(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String progressIdStr = request.getParameter("id");
        if (progressIdStr == null || progressIdStr.isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        try {
            progressDAO.delete(Integer.parseInt(progressIdStr));
            response.sendRedirect(request.getContextPath() + "/progress/list?success=删除成功");
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() + "/progress/list?error=" + e.getMessage());
        }
    }
}
