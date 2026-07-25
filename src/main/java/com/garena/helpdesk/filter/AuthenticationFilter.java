package com.garena.helpdesk.filter;

import com.garena.helpdesk.controller.BaseServlet;
import java.io.IOException;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * Chan cac API can dang nhap. Danh sach PUBLIC_PATHS la ngoai le KHONG can dang nhap
 * (dang ky, dang nhap, xac minh email, quen mat khau, xem FAQ/canned response cong khai).
 * Dat urlPatterns rong roi tu loc trong code de de doc/de doi so voi khai bao rai rac trong web.xml.
 */
@WebFilter(urlPatterns = {"/api/*"})
public class AuthenticationFilter implements Filter {

    private static final String[] PUBLIC_PATHS = {
            "/api/auth/register", "/api/auth/login", "/api/auth/verify-email",
            "/api/auth/forgot-password", "/api/auth/verify-otp", "/api/auth/reset-password",
            "/api/faq", "/api/canned-responses"
    };

    @Override
    public void init(FilterConfig filterConfig) {}

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        String path = req.getRequestURI().substring(req.getContextPath().length());

        for (String publicPath : PUBLIC_PATHS) {
            if (path.startsWith(publicPath)) {
                chain.doFilter(request, response);
                return;
            }
        }

        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute(BaseServlet.SESSION_USER_KEY) == null) {
            resp.setStatus(401);
            resp.setContentType("application/json;charset=UTF-8");
            resp.getWriter().write("{\"success\":false,\"message\":\"Vui long dang nhap\"}");
            return;
        }
        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {}
}
