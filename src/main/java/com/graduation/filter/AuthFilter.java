package com.graduation.filter;

import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * 认证过滤器
 * 检查用户是否已登录
 */
public class AuthFilter implements Filter {

    // 不需要登录的路径
    private static final String[] EXCLUDE_PATHS = {
        "/pages/login.jsp",
        "/pages/register.jsp",
        "/pages/error/"
    };

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // 初始化
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;
        HttpSession session = req.getSession();

        String requestURI = req.getRequestURI();
        String contextPath = req.getContextPath();
        String path = requestURI.substring(contextPath.length());

        // 检查是否是排除路径
        boolean isExcluded = false;
        for (String excludePath : EXCLUDE_PATHS) {
            if (path.startsWith(excludePath)) {
                isExcluded = true;
                break;
            }
        }

        // 检查用户是否已登录
        Object user = session.getAttribute("user");

        if (isExcluded || user != null) {
            // 已登录或排除路径，继续执行
            chain.doFilter(request, response);
        } else {
            // 未登录，重定向到登录页
            res.sendRedirect(contextPath + "/pages/login.jsp");
        }
    }

    @Override
    public void destroy() {
        // 清理资源
    }
}
