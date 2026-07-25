package com.garena.helpdesk.service;

public interface TicketRoutingService {
 /** Gan ticket cho Staff phu hop nhat trong hang doi tuong ung (workload thap nhat). */
    void assignBestStaff(Long ticketId);
}
