package com.garena.helpdesk.websocket;

import com.garena.helpdesk.controller.BaseServlet;
import com.garena.helpdesk.dto.UserDTO;
import jakarta.inject.Inject;
import jakarta.servlet.http.HttpSession;
import jakarta.websocket.CloseReason;
import jakarta.websocket.EndpointConfig;
import jakarta.websocket.OnClose;
import jakarta.websocket.OnError;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.ServerEndpoint;

/**
 * Kenh WebSocket realtime dung chung cho THONG BAO (BF5) cua 1 nguoi dung dang dang nhap - ap
 * dung cho ca User, Staff, Admin. Duoc push tu NotificationServiceImpl.notifyUser() moi khi:
 *  - Ticket duoc dieu phoi cho Staff (BF7 - TicketRoutingServiceImpl)
 *  - Ticket doi trang thai / co tin nhan moi (BF9/BF10 - TicketServiceImpl)
 *  - Ticket bi escalate do vi pham SLA, bao toi Admin (BF8 - SlaEscalationServiceImpl)
 *  - Ticket duoc gop (SF11/BF12 - MergeServiceImpl), hoan tien tu dong (BF3 - RefundEngineServiceImpl)...
 * Noi khac trong code KHONG can sua gi them: moi cho da goi notificationService.notifyUser(...)
 * tu truoc se TU DONG co realtime vi logic push nam trong chinh NotificationServiceImpl.
 *
 * URL: ws(s)://host/<context>/ws/notify
 * sidebar.js van giu setInterval 30s nhu mot lop du phong (fallback) neu WebSocket bi rot ket noi
 * (mat mang tam thoi, GlassFish restart...), khong thay the hoan toan viec polling cu, chi giam
 * do tre tu "toi 30 giay" xuong "gan nhu tuc thi".
 */
@ServerEndpoint(value = "/ws/notify", configurator = HttpSessionConfigurator.class)
public class NotificationEndpoint {

    @Inject
    private NotificationSocketRegistry registry;

    @OnOpen
    public void onOpen(Session session, EndpointConfig config) {
        Object raw = config.getUserProperties().get(HttpSessionConfigurator.HTTP_SESSION_PROP);
        HttpSession httpSession = (raw instanceof HttpSession) ? (HttpSession) raw : null;
        UserDTO user = httpSession == null ? null
                : (UserDTO) httpSession.getAttribute(BaseServlet.SESSION_USER_KEY);

        if (user == null) {
            closeQuietly(session, "Vui long dang nhap");
            return;
        }

        session.getUserProperties().put("userId", user.getId());
        registry.register(user.getId(), session);
    }

    @OnClose
    public void onClose(Session session) {
        Long userId = (Long) session.getUserProperties().get("userId");
        if (userId != null) registry.unregister(userId, session);
    }

    @OnError
    public void onError(Session session, Throwable error) {
        onClose(session);
    }

    private void closeQuietly(Session session, String reason) {
        try {
            session.close(new CloseReason(CloseReason.CloseCodes.VIOLATED_POLICY, reason));
        } catch (Exception ignored) {
        }
    }
}
