package com.garena.helpdesk.controller;

import com.garena.helpdesk.dto.UserDTO;
import com.garena.helpdesk.exception.AppException;
import com.garena.helpdesk.exception.UnauthorizedException;
import com.garena.helpdesk.service.BlacklistService;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Map;
import jakarta.ejb.EJB;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** Chi Admin. URL: /api/blacklist/* GET | POST | DELETE /{id} */
@WebServlet(urlPatterns = {"/api/blacklist/*"})
public class BlacklistServlet extends BaseServlet {

    @EJB private BlacklistService blacklistService;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        UserDTO user = requireAdmin(req, resp);
        if (user == null) return;
        try { writeOk(resp, blacklistService.listAll()); }
        catch (Exception e) { writeUnexpectedError(resp, e); }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        UserDTO user = requireAdmin(req, resp);
        if (user == null) return;
        try {
            Map<String, String> body = readJsonBody(req, Map.class);
            LocalDateTime expiresAt = body.get("expiresAt") != null ? LocalDateTime.parse(body.get("expiresAt")) : null;
            writeOk(resp, blacklistService.add(body.get("identifier"), body.get("type"), body.get("reason"), expiresAt, user.getId()));
        } catch (AppException e) {
            writeError(resp, e);
        } catch (Exception e) {
            writeUnexpectedError(resp, e);
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        UserDTO user = requireAdmin(req, resp);
        if (user == null) return;
        try {
            Long id = Long.parseLong(req.getPathInfo().substring(1));
            blacklistService.remove(id);
            writeOk(resp, "Da xoa", null);
        } catch (Exception e) { writeUnexpectedError(resp, e); }
    }

    private UserDTO requireAdmin(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        UserDTO user = currentUser(req);
        if (user == null || !"ADMIN".equals(user.getRole())) {
            writeError(resp, new UnauthorizedException("Chi Admin moi co quyen"));
            return null;
        }
        return user;
    }
}
