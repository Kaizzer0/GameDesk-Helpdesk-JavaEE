package com.garena.helpdesk.filter;

import com.garena.helpdesk.service.BlacklistService;
import java.io.IOException;
import jakarta.ejb.EJB;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Loc ticket dau vao, TACH BIET voi (quan ly danh sach Blacklist) de dam bao
 * Single Responsibility dung nhu tai lieu goc yeu cau. Chi ap dung cho endpoint tao ticket.
 * Doi chieu theo IP cua request; co the mo rong doi chieu them email trong TicketService neu can.
 */
@WebFilter(urlPatterns = {"/api/tickets"})
public class TicketBlacklistFilter implements Filter {

    @EJB
    private BlacklistService blacklistService;

    @Override
    public void init(FilterConfig filterConfig) {}

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        if ("POST".equalsIgnoreCase(req.getMethod())) {
            String ip = extractClientIp(req);
            if (blacklistService.isBlacklisted(ip)) {
                resp.setStatus(403);
                resp.setContentType("application/json;charset=UTF-8");
                resp.getWriter().write("{\"success\":false,\"message\":\"Yeu cau bi tu choi (dia chi nay nam trong danh sach chan)\"}");
                return;
            }
        }
        chain.doFilter(request, response);
    }

    private String extractClientIp(HttpServletRequest req) {
        String forwarded = req.getHeader("X-Forwarded-For");
        return (forwarded != null && !forwarded.isBlank()) ? forwarded.split(",")[0].trim() : req.getRemoteAddr();
    }

    @Override
    public void destroy() {}
}
