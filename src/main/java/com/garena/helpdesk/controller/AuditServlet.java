package com.garena.helpdesk.controller;

import com.garena.helpdesk.dto.HistoryDTO;
import com.garena.helpdesk.dto.UserDTO;
import com.garena.helpdesk.exception.UnauthorizedException;
import com.garena.helpdesk.mapper.TicketMapper;
import java.io.IOException;
import jakarta.ejb.EJB;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * UC-19 (o pham vi toan he thong, khac voi lich su tung ticket da co san trong TicketDetailDTO).
 * Chi Admin. URL: GET /api/audit?keyword=&page=
 */
@WebServlet(urlPatterns = {"/api/audit"})
public class AuditServlet extends BaseServlet {

    @EJB
    private com.garena.helpdesk.dao.TicketHistoryDao ticketHistoryDao;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        UserDTO user = currentUser(req);
        if (user == null || !"ADMIN".equals(user.getRole())) {
            writeError(resp, new UnauthorizedException("Chi Admin moi xem duoc nhat ky he thong"));
            return;
        }
        try {
            String keyword = req.getParameter("keyword");
            int page = req.getParameter("page") != null ? Integer.parseInt(req.getParameter("page")) : 1;
            var entries = ticketHistoryDao.search(keyword, page, 30);
            var dtos = entries.stream().map(TicketMapper::toHistoryDto).collect(java.util.stream.Collectors.toList());
            writeOk(resp, dtos);
        } catch (Exception e) {
            writeUnexpectedError(resp, e);
        }
    }
}
