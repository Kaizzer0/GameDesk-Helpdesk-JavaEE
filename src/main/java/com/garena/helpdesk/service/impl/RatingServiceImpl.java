package com.garena.helpdesk.service.impl;

import com.garena.helpdesk.dao.RatingDao;
import com.garena.helpdesk.dao.TicketDao;
import com.garena.helpdesk.entity.Rating;
import com.garena.helpdesk.entity.Ticket;
import com.garena.helpdesk.entity.TicketStatus;
import com.garena.helpdesk.exception.ConflictException;
import com.garena.helpdesk.exception.ForbiddenException;
import com.garena.helpdesk.exception.NotFoundException;
import com.garena.helpdesk.exception.ValidationException;
import com.garena.helpdesk.service.AuditService;
import com.garena.helpdesk.service.RatingService;
import java.time.LocalDateTime;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;

/** Danh gia & xac nhan dich vu. Chi cho phep khi ticket da RESOLVED, sau do dong ticket. */
@Stateless
public class RatingServiceImpl implements RatingService {

    @EJB private RatingDao ratingDao;
    @EJB private TicketDao ticketDao;
    @EJB private AuditService auditService;

    @Override
    public void submitRating(Long ticketId, Long userId, int score, String comment) {
        if (score < 1 || score > 5) throw new ValidationException("Diem danh gia phai tu 1 den 5");

        Ticket ticket = ticketDao.findById(ticketId).orElseThrow(() -> new NotFoundException("Khong tim thay ticket"));
        if (!ticket.getUser().getId().equals(userId)) throw new ForbiddenException("Ban khong co quyen danh gia ticket nay");
        if (ticket.getStatus() != TicketStatus.RESOLVED) throw new ConflictException("Chi co the danh gia ticket da duoc giai quyet");
        if (ratingDao.findByTicket(ticketId).isPresent()) throw new ConflictException("Ticket nay da duoc danh gia");

        ratingDao.save(Rating.builder()
                .ticket(ticket).staff(ticket.getStaff()).user(ticket.getUser())
                .score(score).comment(comment).build());

        ticket.setStatus(TicketStatus.CLOSED);
        ticket.setClosedAt(LocalDateTime.now());
        ticketDao.update(ticket);

        auditService.log(ticket, ticket.getUser(), "Xac nhan da giai quyet + danh gia dich vu",
                TicketStatus.RESOLVED.name(), TicketStatus.CLOSED.name(), "Diem: " + score);
    }

    @Override
    public double getStaffAverage(Long staffId) {
        return ratingDao.avgScoreByStaff(staffId);
    }
}
