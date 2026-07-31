package com.garena.helpdesk.controller;

import com.garena.helpdesk.dto.TicketCreateRequest;
import com.garena.helpdesk.dto.UserDTO;
import com.garena.helpdesk.entity.Priority;
import com.garena.helpdesk.entity.TicketStatus;
import com.garena.helpdesk.exception.AppException;
import com.garena.helpdesk.exception.UnauthorizedException;
import com.garena.helpdesk.service.TicketLockService;
import com.garena.helpdesk.service.TicketService;
import java.io.IOException;
import java.util.Map;
import jakarta.ejb.EJB;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * (one nay khong xu ly - xem RatingServlet), UC-08, UC-13, UC-18.
 * URL pattern: /api/tickets/*
 * GET /api/tickets?mine=1 -> danh sach ticket cua toi
 *   GET  /api/tickets?queue=1&status=&priority=        -> UC-09 hang doi cua Staff dang dang nhap
 *   GET  /api/tickets?status=&priority=&keyword=&page= -> Admin/Staff tim kiem toan bo
 *   GET  /api/tickets/{id}                             -> UC-04 chi tiet ticket
 * POST /api/tickets -> tao ticket
 * POST /api/tickets/{id}/receive -> UC-10 nhan + khoa ticket
 *   POST /api/tickets/{id}/release                     -> nha khoa (khong xu ly tiep hoac chuyen tay)
 *   POST /api/tickets/{id}/status  {status,reason}      -> UC-11 cap nhat trang thai
 *   POST /api/tickets/{id}/reopen  {reason}             -> UC-08 mo lai ticket
 * POST /api/tickets/{id}/messages {message} -> gui phan hoi / tra loi
 *   POST /api/tickets/{id}/escalate {level,reason}      -> UC-13 escalate thu cong
 *   POST /api/tickets/{id}/override {status,reason}     -> UC-18 Admin Override
 */
@WebServlet(urlPatterns = {"/api/tickets/*"})
public class TicketServlet extends BaseServlet {

    @EJB private TicketService ticketService;
    @EJB private TicketLockService ticketLockService;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        UserDTO current = requireLogin(req, resp);
        if (current == null) return;
        try {
            String pathInfo = req.getPathInfo();
            if (pathInfo == null || pathInfo.equals("/")) {
                if ("1".equals(req.getParameter("mine"))) {
                    writeOk(resp, ticketService.myTickets(current.getId()));
                } else if ("1".equals(req.getParameter("queue"))) {
                    TicketStatus status = parseStatus(req.getParameter("status"));
                    Priority priority = parsePriority(req.getParameter("priority"));
                    writeOk(resp, ticketService.queueForStaff(current.getId(), status, priority));
                } else {
                    TicketStatus status = parseStatus(req.getParameter("status"));
                    Priority priority = parsePriority(req.getParameter("priority"));
                    String keyword = req.getParameter("keyword");
                    int page = parseIntOr(req.getParameter("page"), 1);
                    writeOk(resp, ticketService.search(status, priority, keyword, page, 20));
                }
            } else {
                Long ticketId = extractId(pathInfo);
                writeOk(resp, ticketService.getDetail(ticketId));
            }
        } catch (AppException e) {
            writeError(resp, e);
        } catch (Exception e) {
            writeUnexpectedError(resp, e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        UserDTO current = requireLogin(req, resp);
        if (current == null) return;
        try {
            String pathInfo = req.getPathInfo();
            if (pathInfo == null || pathInfo.equals("/")) {
                TicketCreateRequest body = readJsonBody(req, TicketCreateRequest.class);
                writeOk(resp, ticketService.createTicket(current.getId(), body));
                return;
            }

            String[] parts = pathInfo.substring(1).split("/"); // {id}/{action}
            Long ticketId = Long.parseLong(parts[0]);
            String action = parts.length > 1 ? parts[1] : "";

            switch (action) {
                case "receive":
                    ticketLockService.lock(ticketId, current.getId(), current.getFullName());
                    writeOk(resp, "Da nhan ticket", null);
                    break;
                case "release":
                    ticketLockService.unlock(ticketId, current.getId());
                    writeOk(resp, "Da nha ticket", null);
                    break;
                case "status": {
                    Map<String, String> body = readJsonBody(req, Map.class);
                    ticketService.updateStatus(ticketId, current.getId(), TicketStatus.valueOf(body.get("status")), body.get("reason"));
                    writeOk(resp, "Da cap nhat trang thai", null);
                    break;
                }
                case "reopen": {
                    Map<String, String> body = readJsonBody(req, Map.class);
                    ticketService.reopen(ticketId, current.getId(), body.get("reason"));
                    writeOk(resp, "Da mo lai ticket", null);
                    break;
                }
                case "messages": {
                    Map<String, String> body = readJsonBody(req, Map.class);
                    ticketService.sendMessage(ticketId, current.getId(), body.get("message"));
                    writeOk(resp, "Da gui tin nhan", null);
                    break;
                }
                case "escalate": {
                    Map<String, Object> body = readJsonBody(req, Map.class);
                    int level = ((Number) body.get("level")).intValue();
                    ticketService.escalate(ticketId, current.getId(), level, (String) body.get("reason"));
                    writeOk(resp, "Da escalate ticket", null);
                    break;
                }
                case "override": {
                    Map<String, String> body = readJsonBody(req, Map.class);
                    ticketService.overrideStatus(ticketId, current.getId(), TicketStatus.valueOf(body.get("status")), body.get("reason"));
                    writeOk(resp, "Da override trang thai (UC-18)", null);
                    break;
                }
                case "assign": {
                    if (!"ADMIN".equals(current.getRole())) {
                        writeError(resp, new com.garena.helpdesk.exception.ForbiddenException("Chi Admin moi co quyen phan cong ticket cho Staff"));
                        break;
                    }
                    Map<String, Object> body = readJsonBody(req, Map.class);
                    Long staffId = ((Number) body.get("staffId")).longValue();
                    ticketService.assignToStaff(ticketId, current.getId(), staffId);
                    writeOk(resp, "Da phan cong ticket cho Staff", null);
                    break;
                }
                default:
                    resp.sendError(404, "Action khong hop le: " + action);
            }
        } catch (AppException e) {
            writeError(resp, e);
        } catch (Exception e) {
            writeUnexpectedError(resp, e);
        }
    }

    private UserDTO requireLogin(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        UserDTO user = currentUser(req);
        if (user == null) {
            writeError(resp, new UnauthorizedException("Vui long dang nhap"));
            return null;
        }
        return user;
    }

    private Long extractId(String pathInfo) {
        String[] parts = pathInfo.substring(1).split("/");
        return Long.parseLong(parts[0]);
    }

    private TicketStatus parseStatus(String s) {
        return (s == null || s.isBlank()) ? null : TicketStatus.valueOf(s);
    }

    private Priority parsePriority(String s) {
        return (s == null || s.isBlank()) ? null : Priority.valueOf(s);
    }

    private int parseIntOr(String s, int def) {
        try { return s == null ? def : Integer.parseInt(s); } catch (NumberFormatException e) { return def; }
    }
}
