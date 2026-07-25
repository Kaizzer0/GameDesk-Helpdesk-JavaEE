package com.garena.helpdesk.controller;

import com.garena.helpdesk.dto.UserDTO;
import com.garena.helpdesk.exception.AppException;
import com.garena.helpdesk.exception.UnauthorizedException;
import com.garena.helpdesk.service.CannedResponseService;
import java.io.IOException;
import java.util.Map;
import jakarta.ejb.EJB;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** URL: /api/canned-responses/* GET(?keyword=) | POST (tao moi mau, chi Staff/Admin) */
@WebServlet(urlPatterns = {"/api/canned-responses/*"})
public class CannedResponseServlet extends BaseServlet {

    @EJB private CannedResponseService cannedResponseService;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            writeOk(resp, cannedResponseService.search(req.getParameter("keyword")));
        } catch (Exception e) { writeUnexpectedError(resp, e); }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        UserDTO user = currentUser(req);
        if (user == null) { writeError(resp, new UnauthorizedException("Vui long dang nhap")); return; }
        try {
            Map<String, String> body = readJsonBody(req, Map.class);
            writeOk(resp, cannedResponseService.create(body.get("shortcut"), body.get("title"), body.get("bodyTemplate"), user.getId()));
        } catch (AppException e) {
            writeError(resp, e);
        } catch (Exception e) {
            writeUnexpectedError(resp, e);
        }
    }
}
