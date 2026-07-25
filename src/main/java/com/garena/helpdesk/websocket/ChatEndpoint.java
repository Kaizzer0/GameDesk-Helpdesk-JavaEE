package com.garena.helpdesk.websocket;

import com.garena.helpdesk.controller.BaseServlet;
import com.garena.helpdesk.dao.TicketDao;
import com.garena.helpdesk.dto.UserDTO;
import com.garena.helpdesk.entity.Ticket;
import jakarta.ejb.EJB;
import jakarta.inject.Inject;
import jakarta.servlet.http.HttpSession;
import jakarta.websocket.CloseReason;
import jakarta.websocket.EndpointConfig;
import jakarta.websocket.OnClose;
import jakarta.websocket.OnError;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;

/**
 * Kenh WebSocket realtime cho khung "Trao doi" tren 1 ticket (BF9/BF10, UC10/UC11).
 *
 * QUAN TRONG: Luong nghiep vu THAT SU (validate, luu DB, kiem tra khoa 15 phut, ghi audit,
 * tao Notification) VAN di qua POST /api/tickets/{id}/messages nhu cu (TicketServlet ->
 * TicketServiceImpl.sendMessage) de tai su dung toan bo rule da co san va khong pha vo unit test/
 * kien truc MVC hien tai. Endpoint nay CHI dung de PUSH tin nhan da luu thanh cong ra moi client
 * dang mo cung ticket, thay the cho viec Client A phai F5 moi thay tin cua Client B.
 *
 * URL: ws(s)://host/<context>/ws/chat/{ticketId}
 * Client chi duoc ket noi neu: (1) da dang nhap (co HttpSession), (2) la ADMIN, HOAC la chu
 * ticket, HOAC la Staff da nhan ticket, HOAC la STAFF noi chung (de xem truoc khi bam "Nhan").
 */
@ServerEndpoint(value = "/ws/chat/{ticketId}", configurator = HttpSessionConfigurator.class)
public class ChatEndpoint {

    @Inject
    private ChatSocketRegistry registry;

    @EJB
    private TicketDao ticketDao;

    @OnOpen
    public void onOpen(Session session, EndpointConfig config, @PathParam("ticketId") Long ticketId) {
        Object raw = config.getUserProperties().get(HttpSessionConfigurator.HTTP_SESSION_PROP);
        HttpSession httpSession = (raw instanceof HttpSession) ? (HttpSession) raw : null;
        UserDTO user = httpSession == null ? null
                : (UserDTO) httpSession.getAttribute(BaseServlet.SESSION_USER_KEY);

        if (user == null) {
            closeQuietly(session, CloseReason.CloseCodes.VIOLATED_POLICY, "Vui long dang nhap");
            return;
        }

        Ticket ticket = ticketDao.findById(ticketId).orElse(null);
        if (ticket == null) {
            closeQuietly(session, CloseReason.CloseCodes.CANNOT_ACCEPT, "Khong tim thay ticket");
            return;
        }

        boolean isOwner = ticket.getUser() != null && ticket.getUser().getId().equals(user.getId());
        boolean isAssignedStaff = ticket.getStaff() != null && ticket.getStaff().getId().equals(user.getId());
        boolean isAdmin = "ADMIN".equals(user.getRole());
        boolean isAnyStaff = "STAFF".equals(user.getRole());

        if (!(isOwner || isAssignedStaff || isAdmin || isAnyStaff)) {
            closeQuietly(session, CloseReason.CloseCodes.VIOLATED_POLICY, "Ban khong co quyen xem ticket nay");
            return;
        }

        session.getUserProperties().put("ticketId", ticketId);
        registry.register(ticketId, session);
    }

    @OnClose
    public void onClose(Session session, @PathParam("ticketId") Long ticketId) {
        registry.unregister(ticketId, session);
    }

    @OnError
    public void onError(Session session, @PathParam("ticketId") Long ticketId, Throwable error) {
        registry.unregister(ticketId, session);
    }

    private void closeQuietly(Session session, CloseReason.CloseCodes code, String reason) {
        try {
            session.close(new CloseReason(code, reason));
        } catch (Exception ignored) {
            // Session co the da dong o phia client, khong can xu ly them.
        }
    }
}
