package com.garena.helpdesk.service.impl;

import com.garena.helpdesk.dao.TicketDao;
import com.garena.helpdesk.entity.IncidentTicket;
import com.garena.helpdesk.entity.NotificationType;
import com.garena.helpdesk.entity.Ticket;
import com.garena.helpdesk.entity.TicketStatus;
import com.garena.helpdesk.entity.User;
import com.garena.helpdesk.exception.NotFoundException;
import com.garena.helpdesk.exception.ValidationException;
import com.garena.helpdesk.service.AuditService;
import com.garena.helpdesk.service.MergeService;
import com.garena.helpdesk.service.NotificationService;
import java.time.LocalDateTime;
import java.util.List;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@Stateless
public class MergeServiceImpl implements MergeService {

    @EJB private TicketDao ticketDao;
    @EJB private AuditService auditService;
    @EJB private NotificationService notificationService;

    @PersistenceContext(unitName = "helpdeskPU")
    private EntityManager em;

    @Override
    public void mergeTickets(Long masterTicketId, List<Long> childTicketIds, String resolution, Long actorUserId) {
        if (childTicketIds == null || childTicketIds.isEmpty())
            throw new ValidationException("Can chon it nhat 1 ticket de gop");

        Ticket master = ticketDao.findById(masterTicketId).orElseThrow(() -> new NotFoundException("Khong tim thay ticket goc"));
        User actor = em.getReference(User.class, actorUserId);

        em.persist(IncidentTicket.builder().masterTicket(master).resolution(resolution).createdBy(actor).build());

        for (Long childId : childTicketIds) {
            if (childId.equals(masterTicketId)) continue;
            Ticket child = ticketDao.findById(childId).orElse(null);
            if (child == null) continue;

            child.setMergedIntoTicket(master);
            child.setStatus(TicketStatus.MERGED);
            child.setClosedAt(LocalDateTime.now());
            ticketDao.update(child);

            auditService.log(child, actor, "Gop vao ticket goc", child.getTicketCode(), master.getTicketCode(), resolution);
            notificationService.notifyUser(child.getUser().getId(), child,
                    "Ticket cua ban da duoc gop xu ly chung",
                    "Ticket " + child.getTicketCode() + " da duoc gop vao " + master.getTicketCode() + ": " + resolution,
                    NotificationType.CLOSE);
        }

        auditService.log(master, actor, "Tao Incident Master tu gop ticket", null,
                String.valueOf(childTicketIds.size()) + " ticket con", resolution);
    }
}
