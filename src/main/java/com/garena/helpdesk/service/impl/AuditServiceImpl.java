package com.garena.helpdesk.service.impl;

import com.garena.helpdesk.dao.TicketHistoryDao;
import com.garena.helpdesk.entity.Ticket;
import com.garena.helpdesk.entity.TicketHistory;
import com.garena.helpdesk.entity.User;
import com.garena.helpdesk.service.AuditService;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;

@Stateless
public class AuditServiceImpl implements AuditService {

    @EJB
    private TicketHistoryDao ticketHistoryDao;

    @Override
    public void log(Ticket ticket, User actor, String action, String oldValue, String newValue, String reason) {
        ticketHistoryDao.save(TicketHistory.builder()
                .ticket(ticket)
                .actor(actor)
                .actorNameSnapshot(actor != null ? actor.getFullName() : "System")
                .action(action)
                .oldValue(oldValue)
                .newValue(newValue)
                .reason(reason)
                .build());
    }

    @Override
    public void logSystem(Ticket ticket, String actorName, String action, String oldValue, String newValue, String reason) {
        ticketHistoryDao.save(TicketHistory.builder()
                .ticket(ticket)
                .actor(null)
                .actorNameSnapshot(actorName)
                .action(action)
                .oldValue(oldValue)
                .newValue(newValue)
                .reason(reason)
                .build());
    }
}
