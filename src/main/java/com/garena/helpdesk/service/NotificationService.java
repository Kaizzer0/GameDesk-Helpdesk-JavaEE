package com.garena.helpdesk.service;

import com.garena.helpdesk.dto.NotificationDTO;
import com.garena.helpdesk.entity.NotificationType;
import com.garena.helpdesk.entity.Ticket;
import java.util.List;

public interface NotificationService {
    void notifyUser(Long userId, Ticket ticket, String title, String body, NotificationType type);
    List<NotificationDTO> list(Long userId, int page, int pageSize);
    long countUnread(Long userId);
    void markRead(Long notificationId, Long userId);
    void markAllRead(Long userId);
}
