package com.garena.helpdesk.dao.impl;

import com.garena.helpdesk.dao.RefundRequestDao;
import com.garena.helpdesk.entity.RefundRequest;
import java.util.Optional;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;

@Stateless
public class RefundRequestDaoImpl extends AbstractJpaDao<RefundRequest, Long> implements RefundRequestDao {
    @PersistenceContext(unitName = "helpdeskPU") private EntityManager em;
    @Override protected EntityManager em() { return em; }
    @Override protected Class<RefundRequest> getEntityClass() { return RefundRequest.class; }

    @Override
    public Optional<RefundRequest> findByTicket(Long ticketId) {
        try {
            return Optional.of(em.createQuery("SELECT r FROM RefundRequest r WHERE r.ticket.id = :tid", RefundRequest.class)
                    .setParameter("tid", ticketId).getSingleResult());
        } catch (NoResultException e) {
            return Optional.empty();
        }
    }
}
