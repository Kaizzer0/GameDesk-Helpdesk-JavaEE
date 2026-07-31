package com.garena.helpdesk.service;

public interface TicketRoutingService {
    void notifyAdminsNewTicket(Long ticketId);
    void assignToStaff(Long ticketId, Long staffId, Long adminUserId);
}
