package com.garena.helpdesk.service;

public interface TicketLockService {
    /** Staff nhan ticket. Neu dang bi Staff khac khoa va con hieu luc -> ConflictException. */
    void lock(Long ticketId, Long staffId, String staffName);
    void unlock(Long ticketId, Long staffId);
    boolean isLocked(Long ticketId);
}
