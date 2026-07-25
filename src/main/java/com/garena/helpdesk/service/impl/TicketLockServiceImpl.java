package com.garena.helpdesk.service.impl;

import com.garena.helpdesk.config.AppConfig;
import com.garena.helpdesk.dao.TicketDao;
import com.garena.helpdesk.entity.Ticket;
import com.garena.helpdesk.entity.User;
import com.garena.helpdesk.exception.ConflictException;
import com.garena.helpdesk.exception.NotFoundException;
import com.garena.helpdesk.service.AuditService;
import com.garena.helpdesk.service.TicketLockService;
import java.time.LocalDateTime;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import jakarta.ejb.EJB;
import jakarta.ejb.Lock;
import jakarta.ejb.LockType;
import jakarta.ejb.Singleton;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

/**
 * Co che khoa ticket. Day la vi du dien hinh cho Singleton Bean thread-safe theo yeu cau mon hoc:
 * chi co DUY NHAT 1 instance cua bean nay trong toan bo ung dung, moi request deu goi vao cung 1 instance,
 * nen phai dung @Lock(WRITE) de dam bao khong co 2 Staff cung "nhan" duoc 1 ticket khi request toi gan
 * nhu dong thoi (race condition).
 *
 * Trang thai khoa duoc giu o 2 noi CO CHU DICH khac nhau:
 *  - ConcurrentHashMap (bo nho) la nguon "su that" de quyet dinh ai duoc khoa truoc (chinh xac tuyet doi,
 *    khong can round-trip DB trong vung tranh chap).
 *  - Cot tickets.locked_by / locked_until trong DB chi de HIEN THI (vi du danh dau "dang xu ly" khi
 *    Staff khac xem danh sach hang doi) va de ton tai qua lan restart server o muc chap nhan duoc.
 */
@Singleton
public class TicketLockServiceImpl implements TicketLockService {

    private static class LockInfo {
        final Long staffId;
        final long expiresAtMillis;
        LockInfo(Long staffId, long expiresAtMillis) { this.staffId = staffId; this.expiresAtMillis = expiresAtMillis; }
    }

    private final ConcurrentHashMap<Long, LockInfo> locks = new ConcurrentHashMap<>();

    @EJB private TicketDao ticketDao;
    @EJB private AuditService auditService;

    @PersistenceContext(unitName = "helpdeskPU")
    private EntityManager em;

    @Override
    @Lock(LockType.WRITE)
    public void lock(Long ticketId, Long staffId, String staffName) {
        LockInfo existing = locks.get(ticketId);
        long now = System.currentTimeMillis();
        if (existing != null && existing.expiresAtMillis > now && !existing.staffId.equals(staffId)) {
            throw new ConflictException("Ticket dang duoc xu ly boi nhan vien khac, vui long thu lai sau");
        }

        long expiresAt = now + TimeUnit.MINUTES.toMillis(AppConfig.TICKET_LOCK_MINUTES);
        locks.put(ticketId, new LockInfo(staffId, expiresAt));

        Ticket ticket = ticketDao.findById(ticketId).orElseThrow(() -> new NotFoundException("Khong tim thay ticket"));
        User staff = em.getReference(User.class, staffId);
        ticket.setLockedBy(staff);
        ticket.setLockedUntil(LocalDateTime.now().plusMinutes(AppConfig.TICKET_LOCK_MINUTES));
        ticketDao.update(ticket);

        auditService.log(ticket, staff, "Nhan ticket (khoa " + AppConfig.TICKET_LOCK_MINUTES + " phut)", null, staffName, null);
    }

    @Override
    @Lock(LockType.WRITE)
    public void unlock(Long ticketId, Long staffId) {
        LockInfo existing = locks.get(ticketId);
        if (existing != null && !existing.staffId.equals(staffId)) {
            return; // khong phai chu so huu khoa, bo qua thay vi bao loi de tranh lo thong tin
        }
        locks.remove(ticketId);

        ticketDao.findById(ticketId).ifPresent(t -> {
            t.setLockedBy(null);
            t.setLockedUntil(null);
            ticketDao.update(t);
        });
    }

    @Override
    @Lock(LockType.READ)
    public boolean isLocked(Long ticketId) {
        LockInfo info = locks.get(ticketId);
        return info != null && info.expiresAtMillis > System.currentTimeMillis();
    }
}
