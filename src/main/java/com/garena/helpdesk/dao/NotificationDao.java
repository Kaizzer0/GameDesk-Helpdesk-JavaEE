package com.garena.helpdesk.dao;

import com.garena.helpdesk.entity.Notification;
import java.util.List;

public interface NotificationDao extends BaseDao<Notification, Long> {
    List<Notification> findByUser(Long userId, int page, int pageSize);
    long countUnread(Long userId);
    void markAllRead(Long userId);
}
