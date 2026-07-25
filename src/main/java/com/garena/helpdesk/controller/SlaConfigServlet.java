package com.garena.helpdesk.controller;

import com.garena.helpdesk.dto.UserDTO;
import com.garena.helpdesk.exception.AppException;
import com.garena.helpdesk.exception.UnauthorizedException;
import com.garena.helpdesk.service.SlaConfigService;
import java.io.IOException;
import java.util.Map;
import jakarta.ejb.EJB;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** UC-17 - Chi Admin. URL: /api/sla-config/*  GET | POST {priority, responseHours} */
@WebServlet(urlPatterns = {"/api/sla-config/*"})
public class SlaConfigServlet extends BaseServlet {

    @EJB private SlaConfigService slaConfigService;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try { writeOk(resp, slaConfigService.listAll()); }
        catch (Exception e) { writeUnexpectedError(resp, e); }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        UserDTO admin = currentUser(req);
        if (admin == null || !"ADMIN".equals(admin.getRole())) {
            writeError(resp, new UnauthorizedException("Chi Admin moi co quyen cau hinh SLA"));
            return;
        }
        try {
            Map<String, Object> body = readJsonBody(req, Map.class);
            slaConfigService.update((String) body.get("priority"), ((Number) body.get("responseHours")).intValue(), admin.getId());
            writeOk(resp, "Da cap nhat SLA", null);
        } catch (AppException e) {
            writeError(resp, e);
        } catch (Exception e) {
            writeUnexpectedError(resp, e);
        }
    }
}
