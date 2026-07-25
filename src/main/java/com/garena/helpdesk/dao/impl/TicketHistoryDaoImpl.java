package com.garena.helpdesk.dao.impl;

import com.garena.helpdesk.dao.TicketHistoryDao;
import com.garena.helpdesk.entity.TicketHistory;
import java.util.List;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;

@Stateless
public class TicketHistoryDaoImpl extends AbstractJpaDao<TicketHistory, Long> implements TicketHistoryDao {
    @PersistenceContext(unitName = "helpdeskPU") private EntityManager em;
    @Override protected EntityManager em() { return em; }
    @Override protected Class<TicketHistory> getEntityClass() { return TicketHistory.class; }

    @Override
    public List<TicketHistory> findByTicket(Long ticketId) {
        return em.createQuery("SELECT h FROM TicketHistory h WHERE h.ticket.id = :tid ORDER BY h.createdAt ASC", TicketHistory.class)
                .setParameter("tid", ticketId).getResultList();
    }

    @Override
    public List<TicketHistory> search(String keyword, int page, int pageSize) {
        StringBuilder jpql = new StringBuilder("SELECT h FROM TicketHistory h WHERE 1=1");
        if (keyword != null && !keyword.isBlank()) {
            jpql.append(" AND (LOWER(h.actorNameSnapshot) LIKE :kw OR LOWER(h.action) LIKE :kw)");
        }
        jpql.append(" ORDER BY h.createdAt DESC");
        TypedQuery<TicketHistory> q = em.createQuery(jpql.toString(), TicketHistory.class);
        if (keyword != null && !keyword.isBlank()) q.setParameter("kw", "%" + keyword.toLowerCase() + "%");
        q.setFirstResult(Math.max(0, page - 1) * pageSize);
        q.setMaxResults(pageSize);
        return q.getResultList();
    }
}
