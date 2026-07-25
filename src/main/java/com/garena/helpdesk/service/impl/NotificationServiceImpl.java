package com.garena.helpdesk.service.impl;

import com.garena.helpdesk.dao.NotificationDao;
import com.garena.helpdesk.dto.NotificationDTO;
import com.garena.helpdesk.entity.Notification;
import com.garena.helpdesk.entity.NotificationType;
import com.garena.helpdesk.entity.Ticket;
import com.garena.helpdesk.entity.User;
import com.garena.helpdesk.exception.ForbiddenException;
import com.garena.helpdesk.exception.NotFoundException;
import com.garena.helpdesk.mapper.NotificationMapper;
import com.garena.helpdesk.service.NotificationService;
import com.garena.helpdesk.util.JsonUtil;
import com.garena.helpdesk.websocket.NotificationSocketRegistry;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

/** Xem thong bao. Kich hoat moi khi ticket doi trang thai , duoc goi tu cac service khac. */
@Stateless
public class NotificationServiceImpl implements NotificationService {

    @EJB private NotificationDao notificationDao;

    @PersistenceContext(unitName = "helpdeskPU")
    private EntityManager em;

    /** CDI bean dung chung toan app - xem com.garena.helpdesk.websocket.NotificationSocketRegistry.
     *  Dung de push thong bao (BF5) toi dung nguoi dung ngay lap tuc (realtime), khong can F5. */
    @Inject
    private NotificationSocketRegistry notificationSocketRegistry;

    @Override
    public void notifyUser(Long userId, Ticket ticket, String title, String body, NotificationType type) {
        User user = em.getReference(User.class, userId);
        Notification saved = notificationDao.save(Notification.builder()
                .user(user).ticket(ticket).title(title).body(body).type(type).isRead(false).build());

        // Realtime: neu user dang mo trang (co ket noi WebSocket /ws/notify), day ngay thong bao
        // vua tao kem so luong chua doc moi nhat. Neu khong co ket noi mo, pushToUser() khong lam
        // gi ca - thong bao van nam trong DB va se hien ra khi user mo trang /notifications binh
        // thuong (khong mat du lieu, chi mat "tuc thoi" cho lan xem tiep theo).
        long unread = notificationDao.countUnread(userId);
        notificationSocketRegistry.pushToUser(userId, JsonUtil.toJson(
                Map.of("type", "notification", "data", NotificationMapper.toDto(saved), "unreadCount", unread)));
    }

    @Override
    public List<NotificationDTO> list(Long userId, int page, int pageSize) {
        return notificationDao.findByUser(userId, page, pageSize).stream()
                .map(NotificationMapper::toDto).collect(Collectors.toList());
    }

    @Override
    public long countUnread(Long userId) {
        return notificationDao.countUnread(userId);
    }

    @Override
    public void markRead(Long notificationId, Long userId) {
        Notification n = notificationDao.findById(notificationId).orElseThrow(() -> new NotFoundException("Khong tim thay thong bao"));
        if (!n.getUser().getId().equals(userId)) throw new ForbiddenException("Khong co quyen truy cap thong bao nay");
        n.setIsRead(true);
        notificationDao.update(n);
    }

    @Override
    public void markAllRead(Long userId) {
        notificationDao.markAllRead(userId);
    }
}
