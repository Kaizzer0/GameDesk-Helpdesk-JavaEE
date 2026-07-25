package com.garena.helpdesk.controller;

import com.garena.helpdesk.dto.UserDTO;
import com.garena.helpdesk.exception.UnauthorizedException;
import com.garena.helpdesk.service.ExportService;
import java.io.IOException;
import java.time.LocalDate;
import jakarta.ejb.EJB;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** UC-20 - Chi Admin. URL: GET /api/export/tickets?from=YYYY-MM-DD&to=YYYY-MM-DD */
@WebServlet(urlPatterns = {"/api/export/*"})
public class ExportServlet extends BaseServlet {

    @EJB private ExportService exportService;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        UserDTO user = currentUser(req);
        if (user == null || !"ADMIN".equals(user.getRole())) {
            writeError(resp, new UnauthorizedException("Chi Admin moi duoc xuat bao cao"));
            return;
        }
        try {
            LocalDate from = LocalDate.parse(req.getParameter("from"));
            LocalDate to = LocalDate.parse(req.getParameter("to"));
            String csv = exportService.exportTicketsCsv(from, to);

            resp.setContentType("text/csv;charset=UTF-8");
            resp.setHeader("Content-Disposition", "attachment; filename=\"tickets_" + from + "_" + to + ".csv\"");
            resp.getWriter().write('\uFEFF' + csv); // BOM de Excel doc dung UTF-8 tieng Viet
        } catch (Exception e) {
            writeUnexpectedError(resp, e);
        }
    }
}
