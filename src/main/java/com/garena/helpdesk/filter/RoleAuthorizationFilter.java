package com.garena.helpdesk.filter;

import com.garena.helpdesk.controller.BaseServlet;
import com.garena.helpdesk.dto.UserDTO;
import java.io.IOException;
import java.util.Map;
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
 * RBAC theo tien to URL - chay SAU AuthenticationFilter (dam bao da co session).
 * Chi khai bao cac vung yeu cau vai tro cao hon USER; cac Servlet lien quan van tu kiem tra lai
 * mot lan nua o tang code (defense in depth) - filter nay la lop chan som de tiet kiem tai nguyen.
 */
@WebFilter(urlPatterns = {"/api/admin/*", "/api/dashboard/*", "/api/export/*", "/api/blacklist/*", "/api/audit", "/api/merge"})
public class RoleAuthorizationFilter implements Filter {

    private static final Map<String, String> PREFIX_MIN_ROLE = Map.of(
            "/api/admin", "ADMIN",
            "/api/dashboard", "STAFF",
            "/api/export", "ADMIN",
            "/api/blacklist", "ADMIN",
            "/api/audit", "ADMIN",
            "/api/merge", "STAFF"
    );

    @Override
    public void init(FilterConfig filterConfig) {}

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        String path = req.getRequestURI().substring(req.getContextPath().length());

        HttpSession session = req.getSession(false);
        UserDTO user = session == null ? null : (UserDTO) session.getAttribute(BaseServlet.SESSION_USER_KEY);

        for (Map.Entry<String, String> entry : PREFIX_MIN_ROLE.entrySet()) {
            if (path.startsWith(entry.getKey())) {
                String minRole = entry.getValue();
                if (user == null || !hasAtLeastRole(user.getRole(), minRole)) {
                    resp.setStatus(403);
                    resp.setContentType("application/json;charset=UTF-8");
                    resp.getWriter().write("{\"success\":false,\"message\":\"Ban khong co quyen truy cap chuc nang nay\"}");
                    return;
                }
            }
        }
        chain.doFilter(request, response);
    }

    private boolean hasAtLeastRole(String actual, String required) {
        int rank = java.util.List.of("USER", "STAFF", "ADMIN").indexOf(actual);
        int needed = java.util.List.of("USER", "STAFF", "ADMIN").indexOf(required);
        return rank >= needed;
    }

    @Override
    public void destroy() {}
}
