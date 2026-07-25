package com.garena.helpdesk.dao.impl;

import com.garena.helpdesk.dao.TicketMessageDao;
import com.garena.helpdesk.entity.TicketMessage;
import java.util.List;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@Stateless
public class TicketMessageDaoImpl extends AbstractJpaDao<TicketMessage, Long> implements TicketMessageDao {
    @PersistenceContext(unitName = "helpdeskPU") private EntityManager em;
    @Override protected EntityManager em() { return em; }
    @Override protected Class<TicketMessage> getEntityClass() { return TicketMessage.class; }

    @Override
    public List<TicketMessage> findByTicket(Long ticketId) {
        return em.createQuery("SELECT m FROM TicketMessage m WHERE m.ticket.id = :tid ORDER BY m.createdAt ASC", TicketMessage.class)
                .setParameter("tid", ticketId).getResultList();
    }
}
