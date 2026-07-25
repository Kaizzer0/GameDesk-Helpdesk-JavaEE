package com.garena.helpdesk.service.impl;

import com.garena.helpdesk.config.AppConfig;
import com.garena.helpdesk.dao.RefundRequestDao;
import com.garena.helpdesk.dao.TicketDao;
import com.garena.helpdesk.entity.NotificationType;
import com.garena.helpdesk.entity.RefundRequest;
import com.garena.helpdesk.entity.RefundResult;
import com.garena.helpdesk.entity.Ticket;
import com.garena.helpdesk.entity.TicketStatus;
import com.garena.helpdesk.exception.NotFoundException;
import com.garena.helpdesk.service.AuditService;
import com.garena.helpdesk.service.NotificationService;
import com.garena.helpdesk.service.RefundEngineService;
import com.garena.helpdesk.service.WalletService;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;

/** Stateless Session Bean: tinh toan nhanh, khong giu trang thai giua cac request. */
@Stateless
public class RefundEngineServiceImpl implements RefundEngineService {

    @EJB private TicketDao ticketDao;
    @EJB private RefundRequestDao refundRequestDao;
    @EJB private WalletService walletService;
    @EJB private AuditService auditService;
    @EJB private NotificationService notificationService;

    @Override
    public RefundResult evaluate(Long ticketId) {
        Ticket ticket = ticketDao.findById(ticketId).orElseThrow(() -> new NotFoundException("Khong tim thay ticket"));
        RefundRequest refund = refundRequestDao.findByTicket(ticketId).orElseThrow(() -> new NotFoundException("Ticket nay khong co yeu cau hoan tien"));

        RefundResult result;
        BigDecimal amount = refund.getAmount();
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            result = RefundResult.REJECTED;
        } else if (amount.compareTo(AppConfig.AUTO_REFUND_THRESHOLD) <= 0) {
            result = RefundResult.AUTO_APPROVED;
        } else {
            result = RefundResult.PENDING_REVIEW;
        }

        refund.setResult(result);
        refund.setReviewedAt(LocalDateTime.now());
        refundRequestDao.update(refund);

        if (result == RefundResult.AUTO_APPROVED) {
            walletService.credit(ticket.getUser().getId(), amount, ticket);
            ticket.setStatus(TicketStatus.RESOLVED);
            ticket.setResolvedAt(LocalDateTime.now());
            ticketDao.update(ticket);
            auditService.logSystem(ticket, "System (Refund Engine)", "Tu dong duyet hoan tien",
                    null, amount + " VND", "So tien <= nguong " + AppConfig.AUTO_REFUND_THRESHOLD + " VND");
            notificationService.notifyUser(ticket.getUser().getId(), ticket, "Yeu cau hoan tien da duoc duyet",
                    "Ticket " + ticket.getTicketCode() + " da duoc tu dong hoan " + amount + " VND vao vi.",
                    NotificationType.CLOSE);
        } else if (result == RefundResult.REJECTED) {
            auditService.logSystem(ticket, "System (Refund Engine)", "Tu dong tu choi hoan tien",
                    null, null, "So tien khong hop le");
        } else {
            auditService.logSystem(ticket, "System (Refund Engine)", "Chuyen vao hang doi Billing xet duyet thu cong",
                    null, null, "So tien > nguong tu dong " + AppConfig.AUTO_REFUND_THRESHOLD + " VND");
        }
        return result;
    }
}
