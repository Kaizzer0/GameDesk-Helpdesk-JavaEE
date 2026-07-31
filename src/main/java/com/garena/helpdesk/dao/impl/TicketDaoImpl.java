package com.garena.helpdesk.dao.impl;

import com.garena.helpdesk.dao.TicketDao;
import com.garena.helpdesk.entity.Priority;
import com.garena.helpdesk.entity.Ticket;
import com.garena.helpdesk.entity.TicketStatus;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;

@Stateless
public class TicketDaoImpl extends AbstractJpaDao<Ticket, Long> implements TicketDao {

    @PersistenceContext(unitName = "helpdeskPU")
    private EntityManager em;

    @Override protected EntityManager em() { return em; }
    @Override protected Class<Ticket> getEntityClass() { return Ticket.class; }

    @Override
    public Optional<Ticket> findByTicketCode(String ticketCode) {
        try {
            return Optional.of(em.createQuery(
                    "SELECT t FROM Ticket t WHERE t.ticketCode = :code", Ticket.class)
                    .setParameter("code", ticketCode).getSingleResult());
        } catch (NoResultException e) {
            return Optional.empty();
        }
    }

    @Override
    public List<Ticket> findByUser(Long userId) {
        return em.createQuery(
                "SELECT t FROM Ticket t WHERE t.user.id = :uid ORDER BY t.createdAt DESC", Ticket.class)
                .setParameter("uid", userId).getResultList();
    }

    @Override
    public List<Ticket> findByStaff(Long staffId) {
        return em.createQuery(
                "SELECT t FROM Ticket t WHERE t.staff.id = :sid ORDER BY t.createdAt DESC", Ticket.class)
                .setParameter("sid", staffId).getResultList();
    }

    @Override
    public List<Ticket> search(TicketStatus status, Priority priority, String keyword, int page, int pageSize) {
        StringBuilder jpql = new StringBuilder("SELECT t FROM Ticket t WHERE 1=1");
        if (status != null) jpql.append(" AND t.status = :status");
        if (priority != null) jpql.append(" AND t.priority = :priority");
        if (keyword != null && !keyword.isBlank()) jpql.append(" AND (LOWER(t.title) LIKE :kw OR LOWER(t.ticketCode) LIKE :kw)");
        jpql.append(" ORDER BY t.createdAt DESC");

        TypedQuery<Ticket> q = em.createQuery(jpql.toString(), Ticket.class);
        if (status != null) q.setParameter("status", status);
        if (priority != null) q.setParameter("priority", priority);
        if (keyword != null && !keyword.isBlank()) q.setParameter("kw", "%" + keyword.toLowerCase() + "%");
        q.setFirstResult(Math.max(0, page - 1) * pageSize);
        q.setMaxResults(pageSize);
        return q.getResultList();
    }

    @Override
    public long countByStaffAndOpenStatuses(Long staffId) {
        return em.createQuery(
                "SELECT COUNT(t) FROM Ticket t WHERE t.staff.id = :sid AND t.status IN :statuses", Long.class)
                .setParameter("sid", staffId)
                .setParameter("statuses", Arrays.asList(TicketStatus.NEW, TicketStatus.OPEN, TicketStatus.PENDING))
                .getSingleResult();
    }

    @Override
    public List<Ticket> findUnassignedBreachingSla(LocalDateTime now) {
        return em.createQuery(
                "SELECT t FROM Ticket t WHERE t.staff IS NULL AND t.status = com.garena.helpdesk.entity.TicketStatus.PENDING_ASSIGNMENT " +
                "AND t.slaDeadline < :now", Ticket.class)
                .setParameter("now", now).getResultList();
    }

    @Override
    public List<Ticket> findAllBreachingSla(LocalDateTime now) {
        return em.createQuery(
                "SELECT t FROM Ticket t WHERE t.status NOT IN :closedStatuses AND t.slaDeadline < :now", Ticket.class)
                .setParameter("closedStatuses", Arrays.asList(TicketStatus.RESOLVED, TicketStatus.CLOSED, TicketStatus.MERGED))
                .setParameter("now", now).getResultList();
    }
}
