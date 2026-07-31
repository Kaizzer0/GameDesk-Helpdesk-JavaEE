package com.garena.helpdesk.controller;

import java.io.IOException;
import java.util.Map;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Cac file .jsp duoc dat trong WEB-INF/jsp/ (KHONG the truy cap truc tiep qua URL - dung theo
 * quy uoc bao mat chuan cua Servlet spec, buoc moi request phai di qua controller truoc khi render).
 * PageServlet dong vai tro "front controller" don gian: nhan URL sach (/login, /user-dashboard...)
 * roi forward() sang JSP tuong ung. Muon them trang moi: them 1 dong vao PAGES + 1 url-pattern.
 */
@WebServlet(urlPatterns = {
        "/login", "/register", "/forgot-password", "/verify-otp", "/reset-password", "/verify-email",
        "/user-dashboard", "/user-create-ticket", "/user-ticket-detail", "/user-knowledge-base", "/user-wallet",
        "/staff-queue", "/staff-workspace", "/staff-merge", "/staff-history",
        "/admin-dashboard", "/admin-settings", "/admin-accounts", "/admin-audit", "/admin-blacklist",
        "/admin-export", "/admin-ticket-assignment", "/notifications"
})
public class PageServlet extends HttpServlet {

    private static final Map<String, String> PAGES = Map.ofEntries(
            Map.entry("/login", "login.jsp"),
            Map.entry("/register", "register.jsp"),
            Map.entry("/forgot-password", "forgot-password.jsp"),
            Map.entry("/verify-otp", "verify-otp.jsp"),
            Map.entry("/reset-password", "reset-password.jsp"),
            Map.entry("/verify-email", "verify-email.jsp"),
            Map.entry("/user-dashboard", "user-dashboard.jsp"),
            Map.entry("/user-create-ticket", "user-create-ticket.jsp"),
            Map.entry("/user-ticket-detail", "user-ticket-detail.jsp"),
            Map.entry("/user-knowledge-base", "user-knowledge-base.jsp"),
            Map.entry("/user-wallet", "user-wallet.jsp"),
            Map.entry("/staff-queue", "staff-queue.jsp"),
            Map.entry("/staff-workspace", "staff-workspace.jsp"),
            Map.entry("/staff-merge", "staff-merge.jsp"),
            Map.entry("/staff-history", "staff-history.jsp"),
            Map.entry("/admin-dashboard", "admin-dashboard.jsp"),
            Map.entry("/admin-settings", "admin-settings.jsp"),
            Map.entry("/admin-accounts", "admin-accounts.jsp"),
            Map.entry("/admin-audit", "admin-audit.jsp"),
            Map.entry("/admin-blacklist", "admin-blacklist.jsp"),
            Map.entry("/admin-export", "admin-export.jsp"),
            Map.entry("/admin-ticket-assignment", "admin-ticket-assignment.jsp"),
            Map.entry("/notifications", "notifications.jsp")
    );

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getServletPath();
        String jsp = PAGES.get(path);
        if (jsp == null) {
            resp.sendError(404);
            return;
        }
        req.getRequestDispatcher("/WEB-INF/jsp/" + jsp).forward(req, resp);
    }
}
