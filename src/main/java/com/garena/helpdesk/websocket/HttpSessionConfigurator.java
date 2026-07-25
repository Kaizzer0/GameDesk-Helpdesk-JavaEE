package com.garena.helpdesk.websocket;

import jakarta.servlet.http.HttpSession;
import jakarta.websocket.HandshakeResponse;
import jakarta.websocket.server.HandshakeRequest;
import jakarta.websocket.server.ServerEndpointConfig;

/**
 * Cau noi giua HttpSession (BaseServlet xac thuc dua tren Session, khong dung JWT - xem
 * BaseServlet.SESSION_USER_KEY) va WebSocket handshake. Ket noi WebSocket KHONG tu dong mang
 * theo HttpSession nhu 1 request HTTP thuong, nen phai lay thu cong tai buoc bat tay (handshake)
 * va nhet vao userProperties de @OnOpen cua tung @ServerEndpoint doc lai duoc.
 *
 * Dieu kien: trinh duyet phai da dang nhap (co session cookie JSESSIONID) TRUOC khi mo ket noi
 * WebSocket - dung nhu luong thuc te: user vao trang (JSP) sau khi login roi JS moi new
 * WebSocket(...). Neu chua dang nhap, request.getHttpSession() se null/session moi rong ->
 * @OnOpen cua endpoint se tu dong tu choi (xem ChatEndpoint / NotificationEndpoint).
 */
public class HttpSessionConfigurator extends ServerEndpointConfig.Configurator {

    public static final String HTTP_SESSION_PROP = "httpSession";

    @Override
    public void modifyHandshake(ServerEndpointConfig sec, HandshakeRequest request, HandshakeResponse response) {
        Object httpSession = request.getHttpSession();
        if (httpSession instanceof HttpSession) {
            sec.getUserProperties().put(HTTP_SESSION_PROP, httpSession);
        }
    }
}
