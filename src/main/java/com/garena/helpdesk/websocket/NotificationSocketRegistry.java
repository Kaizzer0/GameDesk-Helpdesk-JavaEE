package com.garena.helpdesk.websocket;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.websocket.Session;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Giu danh sach ket noi WebSocket dang mo, gom nhom theo userId - dung de PUSH thong bao (BF5)
 * toi dung 1 nguoi dung ngay khi co su kien: duoc giao ticket (BF7), ticket doi trang thai (BF9),
 * bi escalate (BF8/SLA Daemon bao Admin), co tin nhan moi... Moi noi goi NotificationService.
 * notifyUser(...) deu tu dong di qua kenh nay, khong can sua tung noi goi.
 *
 * 1 user co the mo nhieu tab/nhieu may cung luc (vi du Admin dang nhap ca PC van phong lan laptop)
 * nen 1 userId co the co NHIEU Session dong thoi - dung Set thay vi 1-doi-1.
 */
@ApplicationScoped
public class NotificationSocketRegistry {

    private static final Logger LOGGER = Logger.getLogger(NotificationSocketRegistry.class.getName());

    private final ConcurrentHashMap<Long, Set<Session>> sessionsByUser = new ConcurrentHashMap<>();

    public void register(Long userId, Session session) {
        sessionsByUser.computeIfAbsent(userId, k -> new CopyOnWriteArraySet<>()).add(session);
    }

    public void unregister(Long userId, Session session) {
        Set<Session> set = sessionsByUser.get(userId);
        if (set == null) return;
        set.remove(session);
        if (set.isEmpty()) sessionsByUser.remove(userId);
    }

    /** Goi tu NotificationServiceImpl.notifyUser() SAU KHI da luu Notification vao DB thanh cong. */
    public void pushToUser(Long userId, String jsonPayload) {
        Set<Session> set = sessionsByUser.get(userId);
        if (set == null || set.isEmpty()) return;
        for (Session s : set) {
            if (!s.isOpen()) continue;
            try {
                s.getAsyncRemote().sendText(jsonPayload);
            } catch (Exception e) {
                LOGGER.log(Level.WARNING, "Khong gui duoc WebSocket notification toi session " + s.getId(), e);
            }
        }
    }

    public boolean hasOpenSession(Long userId) {
        Set<Session> set = sessionsByUser.get(userId);
        return set != null && !set.isEmpty();
    }
}
