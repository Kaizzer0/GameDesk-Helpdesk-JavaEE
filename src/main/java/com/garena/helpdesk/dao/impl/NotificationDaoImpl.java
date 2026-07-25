package com.garena.helpdesk.dao.impl;

import com.garena.helpdesk.dao.NotificationDao;
import com.garena.helpdesk.entity.Notification;
import java.util.List;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@Stateless
public class NotificationDaoImpl extends AbstractJpaDao<Notification, Long> implements NotificationDao {
    @PersistenceContext(unitName = "helpdeskPU") private EntityManager em;
    @Override protected EntityManager em() { return em; }
    @Override protected Class<Notification> getEntityClass() { return Notification.class; }

    @Override
    public List<Notification> findByUser(Long userId, int page, int pageSize) {
        return em.createQuery("SELECT n FROM Notification n WHERE n.user.id = :uid ORDER BY n.createdAt DESC", Notification.class)
                .setParameter("uid", userId)
                .setFirstResult(Math.max(0, page - 1) * pageSize)
                .setMaxResults(pageSize)
                .getResultList();
    }

    @Override
    public long countUnread(Long userId) {
        return em.createQuery("SELECT COUNT(n) FROM Notification n WHERE n.user.id = :uid AND n.isRead = false", Long.class)
                .setParameter("uid", userId).getSingleResult();
    }

    @Override
    public void markAllRead(Long userId) {
        em.createQuery("UPDATE Notification n SET n.isRead = true WHERE n.user.id = :uid AND n.isRead = false")
                .setParameter("uid", userId).executeUpdate();
    }
}
