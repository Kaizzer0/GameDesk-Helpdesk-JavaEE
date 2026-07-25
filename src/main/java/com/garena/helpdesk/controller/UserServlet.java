package com.garena.helpdesk.controller;

import com.garena.helpdesk.dto.UserDTO;
import com.garena.helpdesk.exception.AppException;
import com.garena.helpdesk.exception.UnauthorizedException;
import com.garena.helpdesk.service.UserService;
import java.io.IOException;
import java.util.Map;
import jakarta.ejb.EJB;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * UC-15 + Admin Accounts. URL: /api/users/*
 *   GET  /api/users?role=STAFF                 -> danh sach tai khoan theo vai tro
 *   GET  /api/users/history?email=              -> UC-15 tra cuu lich su ticket cua 1 nguoi dung
 *   POST /api/users/{id}/status  {status}        -> Admin khoa/mo tai khoan
 *   POST /api/users/{id}/role    {role}          -> Admin phan quyen
 */
@WebServlet(urlPatterns = {"/api/users/*"})
public class UserServlet extends BaseServlet {

    @EJB private UserService userService;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            String pathInfo = req.getPathInfo();
            if ("/history".equals(pathInfo)) {
                writeOk(resp, userService.lookupHistoryByEmail(req.getParameter("email")));
            } else {
                writeOk(resp, userService.listByRole(req.getParameter("role")));
            }
        } catch (Exception e) { writeUnexpectedError(resp, e); }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        UserDTO admin = currentUser(req);
        if (admin == null || !"ADMIN".equals(admin.getRole())) {
            writeError(resp, new UnauthorizedException("Chi Admin moi co quyen quan ly tai khoan"));
            return;
        }
        try {
            String[] parts = req.getPathInfo().substring(1).split("/");
            Long userId = Long.parseLong(parts[0]);
            String action = parts[1];
            Map<String, String> body = readJsonBody(req, Map.class);

            if ("status".equals(action)) {
                userService.setStatus(userId, body.get("status"), admin.getId());
            } else if ("role".equals(action)) {
                userService.changeRole(userId, body.get("role"), admin.getId());
            } else {
                resp.sendError(404);
                return;
            }
            writeOk(resp, "Cap nhat thanh cong", null);
        } catch (AppException e) {
            writeError(resp, e);
        } catch (Exception e) {
            writeUnexpectedError(resp, e);
        }
    }
}
