package com.garena.helpdesk.dao;

import com.garena.helpdesk.entity.Priority;
import com.garena.helpdesk.entity.Ticket;
import com.garena.helpdesk.entity.TicketStatus;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface TicketDao extends BaseDao<Ticket, Long> {
    Optional<Ticket> findByTicketCode(String ticketCode);
    List<Ticket> findByUser(Long userId);
    List<Ticket> findByStaff(Long staffId);
    List<Ticket> search(TicketStatus status, Priority priority, String keyword, int page, int pageSize);
    long countByStaffAndOpenStatuses(Long staffId);
 /** SLA Daemon: ticket HIGH/CRITICAL con mo, chua giao, qua han canh bao. */
    List<Ticket> findUnassignedBreachingSla(LocalDateTime now);
    List<Ticket> findAllBreachingSla(LocalDateTime now);
}
