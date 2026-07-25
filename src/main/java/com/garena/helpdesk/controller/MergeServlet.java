package com.garena.helpdesk.controller;

import com.garena.helpdesk.dto.UserDTO;
import com.garena.helpdesk.exception.AppException;
import com.garena.helpdesk.exception.UnauthorizedException;
import com.garena.helpdesk.service.MergeService;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import jakarta.ejb.EJB;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** UC-14 - Chi Staff/Admin. URL: POST /api/merge {masterTicketId, childTicketIds[], resolution} */
@WebServlet(urlPatterns = {"/api/merge"})
public class MergeServlet extends BaseServlet {

    @EJB private MergeService mergeService;

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        UserDTO user = currentUser(req);
        if (user == null || "USER".equals(user.getRole())) {
            writeError(resp, new UnauthorizedException("Chi Staff/Admin moi duoc gop ticket"));
            return;
        }
        try {
            Map<String, Object> body = readJsonBody(req, Map.class);
            Long masterId = ((Number) body.get("masterTicketId")).longValue();
            @SuppressWarnings("unchecked")
            List<Double> rawIds = (List<Double>) body.get("childTicketIds");
            List<Long> childIds = rawIds.stream().map(Double::longValue).collect(java.util.stream.Collectors.toList());
            mergeService.mergeTickets(masterId, childIds, (String) body.get("resolution"), user.getId());
            writeOk(resp, "Da gop ticket thanh cong", null);
        } catch (AppException e) {
            writeError(resp, e);
        } catch (Exception e) {
            writeUnexpectedError(resp, e);
        }
    }
}
