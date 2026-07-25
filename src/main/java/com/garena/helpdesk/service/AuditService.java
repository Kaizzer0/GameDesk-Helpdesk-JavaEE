package com.garena.helpdesk.service;

import com.garena.helpdesk.entity.Ticket;
import com.garena.helpdesk.entity.User;

/** Ghi log dung chung cho UC-11 (cap nhat trang thai), UC-18 (Admin override), UC-19 (xem lich su). */
public interface AuditService {
    void log(Ticket ticket, User actor, String action, String oldValue, String newValue, String reason);
    /** actorName dung khi hanh dong la tu dong (SYSTEM) - khong gan voi 1 User cu the. */
    void logSystem(Ticket ticket, String actorName, String action, String oldValue, String newValue, String reason);
}
