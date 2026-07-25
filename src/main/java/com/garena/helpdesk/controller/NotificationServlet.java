package com.garena.helpdesk.controller;

import com.garena.helpdesk.dto.UserDTO;
import com.garena.helpdesk.exception.AppException;
import com.garena.helpdesk.exception.UnauthorizedException;
import com.garena.helpdesk.service.NotificationService;
import java.io.IOException;
import java.util.Map;
import jakarta.ejb.EJB;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** URL: /api/notifications/* GET (?page=) | POST /{id}/read | POST /read-all */
@WebServlet(urlPatterns = {"/api/notifications/*"})
public class NotificationServlet extends BaseServlet {

    @EJB private NotificationService notificationService;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        UserDTO user = currentUser(req);
        if (user == null) { writeError(resp, new UnauthorizedException("Vui long dang nhap")); return; }
        try {
            int page = req.getParameter("page") != null ? Integer.parseInt(req.getParameter("page")) : 1;
            writeOk(resp, Map.of(
                    "items", notificationService.list(user.getId(), page, 20),
                    "unreadCount", notificationService.countUnread(user.getId())));
        } catch (Exception e) { writeUnexpectedError(resp, e); }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        UserDTO user = currentUser(req);
        if (user == null) { writeError(resp, new UnauthorizedException("Vui long dang nhap")); return; }
        try {
            String pathInfo = req.getPathInfo();
            if ("/read-all".equals(pathInfo)) {
                notificationService.markAllRead(user.getId());
            } else if (pathInfo != null) {
                String[] parts = pathInfo.substring(1).split("/");
                notificationService.markRead(Long.parseLong(parts[0]), user.getId());
            }
            writeOk(resp, "OK", null);
        } catch (AppException e) {
            writeError(resp, e);
        } catch (Exception e) {
            writeUnexpectedError(resp, e);
        }
    }
}
