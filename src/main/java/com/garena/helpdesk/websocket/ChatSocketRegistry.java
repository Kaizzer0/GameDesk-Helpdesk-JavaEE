package com.garena.helpdesk.websocket;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.websocket.Session;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Giu danh sach cac ket noi WebSocket dang mo, gom nhom theo ticketId - dung de BROADCAST tin
 * nhan moi (BF9/BF10, UC10/UC11) toi TAT CA client (ca User lan Staff) dang mo cung 1 ticket,
 * ngay lap tuc khi co nguoi gui, khong can F5 hay cho polling.
 *
 * @ApplicationScoped (CDI): CAN DUY NHAT 1 instance dung chung toan bo ung dung, tinh than giong
 * @Singleton o tang EJB (vi du TicketLockServiceImpl), nhung @ServerEndpoint la lop do container
 * WebSocket (Tyrus) quan ly vong doi, khong the ke thua truc tiep tu 1 EJB Singleton - nen dung
 * CDI @ApplicationScoped, la co che chuan cua Jakarta EE cho tinh huong nay, roi @Inject vao
 * ChatEndpoint va vao TicketServiceImpl (EJB van @Inject duoc CDI bean binh thuong).
 *
 * ConcurrentHashMap + CopyOnWriteArraySet: nhieu Staff/User co the connect/disconnect dong thoi
 * tu nhieu may khac nhau (yeu cau "hoat dong giua nhieu may") ma khong can dong bo thu cong.
 */
@ApplicationScoped
public class ChatSocketRegistry {

    private static final Logger LOGGER = Logger.getLogger(ChatSocketRegistry.class.getName());

    private final ConcurrentHashMap<Long, Set<Session>> sessionsByTicket = new ConcurrentHashMap<>();

    public void register(Long ticketId, Session session) {
        sessionsByTicket.computeIfAbsent(ticketId, k -> new CopyOnWriteArraySet<>()).add(session);
    }

    public void unregister(Long ticketId, Session session) {
        Set<Session> set = sessionsByTicket.get(ticketId);
        if (set == null) return;
        set.remove(session);
        if (set.isEmpty()) sessionsByTicket.remove(ticketId);
    }

    /** Goi tu TicketServiceImpl.sendMessage() SAU KHI da luu tin nhan vao DB thanh cong. */
    public void broadcast(Long ticketId, String jsonPayload) {
        Set<Session> set = sessionsByTicket.get(ticketId);
        if (set == null || set.isEmpty()) return;
        for (Session s : set) {
            if (!s.isOpen()) continue;
            try {
                s.getAsyncRemote().sendText(jsonPayload);
            } catch (Exception e) {
                LOGGER.log(Level.WARNING, "Khong gui duoc WebSocket chat toi session " + s.getId(), e);
            }
        }
    }
}
