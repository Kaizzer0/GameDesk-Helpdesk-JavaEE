package com.garena.helpdesk.service.impl;

import com.garena.helpdesk.dao.GenericJpaDao;
import com.garena.helpdesk.dao.RefundRequestDao;
import com.garena.helpdesk.dao.SlaConfigDao;
import com.garena.helpdesk.dao.TicketDao;
import com.garena.helpdesk.dao.TicketHistoryDao;
import com.garena.helpdesk.dao.TicketMessageDao;
import com.garena.helpdesk.dto.TicketCreateRequest;
import com.garena.helpdesk.dto.TicketDetailDTO;
import com.garena.helpdesk.dto.TicketListItemDTO;
import com.garena.helpdesk.entity.Game;
import com.garena.helpdesk.entity.NotificationType;
import com.garena.helpdesk.entity.Priority;
import com.garena.helpdesk.entity.RefundRequest;
import com.garena.helpdesk.entity.RefundResult;
import com.garena.helpdesk.entity.Rating;
import com.garena.helpdesk.entity.Role;
import com.garena.helpdesk.entity.SlaConfig;
import com.garena.helpdesk.entity.Ticket;
import com.garena.helpdesk.entity.TicketAttachment;
import com.garena.helpdesk.entity.TicketCategory;
import com.garena.helpdesk.entity.TicketMessage;
import com.garena.helpdesk.entity.TicketStatus;
import com.garena.helpdesk.entity.User;
import com.garena.helpdesk.exception.ConflictException;
import com.garena.helpdesk.exception.ForbiddenException;
import com.garena.helpdesk.exception.NotFoundException;
import com.garena.helpdesk.exception.ValidationException;
import com.garena.helpdesk.mapper.TicketMapper;
import com.garena.helpdesk.service.AuditService;
import com.garena.helpdesk.service.NotificationService;
import com.garena.helpdesk.service.RefundEngineService;
import com.garena.helpdesk.service.TicketLockService;
import com.garena.helpdesk.service.TicketRoutingService;
import com.garena.helpdesk.service.TicketService;
import com.garena.helpdesk.util.TicketCodeGenerator;
import com.garena.helpdesk.util.JsonUtil;
import com.garena.helpdesk.websocket.ChatSocketRegistry;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import jakarta.annotation.Resource;
import jakarta.ejb.EJB;
import jakarta.inject.Inject;
import jakarta.jms.JMSContext;
import jakarta.jms.Queue;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.ejb.Stateless;

@Stateless
public class TicketServiceImpl implements TicketService {

    @EJB private TicketDao ticketDao;
    @EJB private TicketMessageDao ticketMessageDao;
    @EJB private TicketHistoryDao ticketHistoryDao;
    @EJB private SlaConfigDao slaConfigDao;
    @EJB private RefundRequestDao refundRequestDao;
    @EJB private GenericJpaDao genericJpaDao;
    @EJB private AuditService auditService;
    @EJB private NotificationService notificationService;
    @EJB private TicketLockService ticketLockService;
    @EJB private RefundEngineService refundEngineService;
    @EJB private TicketRoutingService ticketRoutingService;

    @PersistenceContext(unitName = "helpdeskPU")
    private EntityManager em;

    /** Khai bao trong WEB-INF/glassfish/glassfish-resources.xml. Neu chua cau hinh JMS, xem ghi chu trong docs/08. */
    @Resource(lookup = "jms/TicketQueue")
    private Queue ticketQueue;

    @Inject
    private JMSContext jmsContext;

    /** CDI bean dung chung toan app - xem com.garena.helpdesk.websocket.ChatSocketRegistry.
     *  Dung de day (push) tin nhan moi ra moi client dang mo cung ticket ngay lap tuc (realtime). */
    @Inject
    private ChatSocketRegistry chatSocketRegistry;

    @Override
    public TicketDetailDTO createTicket(Long userId, TicketCreateRequest request) {
        if (request.getTitle() == null || request.getTitle().isBlank())
            throw new ValidationException("Tieu de ticket khong duoc de trong");

        User user = em.getReference(User.class, userId);
        Game game = genericJpaDao.find(Game.class, request.getGameId());
        TicketCategory category = genericJpaDao.find(TicketCategory.class, request.getCategoryId());
        if (game == null) throw new NotFoundException("Khong tim thay game");
        if (category == null) throw new NotFoundException("Khong tim thay danh muc ticket");

        Priority priority = category.getDefaultPriority();
        int slaHours = slaConfigDao.findByPriority(priority).map(SlaConfig::getResponseHours).orElse(24);

        Ticket ticket = Ticket.builder()
                .ticketCode(TicketCodeGenerator.next())
                .user(user).game(game).category(category)
                .title(request.getTitle()).description(request.getDescription())
                .priority(priority).escalationLevel(1).status(TicketStatus.PENDING_ASSIGNMENT)
                .slaDeadline(LocalDateTime.now().plusHours(slaHours))
                .refundRequested(Boolean.TRUE.equals(request.getRefundRequested()))
                .build();
        ticketDao.save(ticket);

        if (request.getAttachmentUrls() != null) {
            for (String url : request.getAttachmentUrls()) {
                em.persist(TicketAttachment.builder().ticket(ticket).fileName(url).fileUrl(url).build());
            }
        }

        if (Boolean.TRUE.equals(request.getRefundRequested())) {
            RefundRequest refund = RefundRequest.builder()
                    .ticket(ticket).amount(request.getRefundAmount())
                    .paymentMethod(request.getRefundPaymentMethod())
                    .bankAccount(request.getRefundBankAccount())
                    .reason(request.getDescription())
                    .result(RefundResult.PENDING_REVIEW)
                    .build();
            refundRequestDao.save(refund);
        }

        auditService.log(ticket, user, "Tao ticket moi", null, ticket.getStatus().name(), null);

 // KHONG con tu dong gan Staff - chi bao cho Admin biet co ticket moi dang cho phan cong
        ticketRoutingService.notifyAdminsNewTicket(ticket.getId());

 // neu co yeu cau hoan tien, cham dut o day: Refund Engine tu quyet dinh duyet/tu choi/cho duyet.
        if (Boolean.TRUE.equals(request.getRefundRequested())) {
            refundEngineService.evaluate(ticket.getId());
        }

        return getDetail(ticket.getId());
    }

    @Override
    public List<TicketListItemDTO> myTickets(Long userId) {
        return ticketDao.findByUser(userId).stream().map(TicketMapper::toListItem).collect(Collectors.toList());
    }

    @Override
    public List<TicketListItemDTO> search(TicketStatus status, Priority priority, String keyword, int page, int pageSize) {
        return ticketDao.search(status, priority, keyword, page, pageSize).stream()
                .map(TicketMapper::toListItem).collect(Collectors.toList());
    }

    @Override
    public List<TicketListItemDTO> queueForStaff(Long staffId, TicketStatus status, Priority priority) {
        return ticketDao.findByStaff(staffId).stream()
                .filter(t -> status == null || t.getStatus() == status)
                .filter(t -> priority == null || t.getPriority() == priority)
                .map(TicketMapper::toListItem).collect(Collectors.toList());
    }

    @Override
    public TicketDetailDTO getDetail(Long ticketId) {
        Ticket ticket = ticketDao.findById(ticketId).orElseThrow(() -> new NotFoundException("Khong tim thay ticket"));
        List<TicketAttachment> attachments = em.createQuery(
                "SELECT a FROM TicketAttachment a WHERE a.ticket.id = :tid", TicketAttachment.class)
                .setParameter("tid", ticketId).getResultList();
        List<TicketMessage> messages = ticketMessageDao.findByTicket(ticketId);
        var history = ticketHistoryDao.findByTicket(ticketId);
        Integer ratingScore = em.createQuery("SELECT r FROM Rating r WHERE r.ticket.id = :tid", Rating.class)
                .setParameter("tid", ticketId).getResultList().stream().findFirst().map(Rating::getScore).orElse(null);

        return TicketMapper.toDetail(ticket, attachments, messages, history, ratingScore);
    }

    @Override
    public void updateStatus(Long ticketId, Long actorUserId, TicketStatus newStatus, String reason) {
        Ticket ticket = ticketDao.findById(ticketId).orElseThrow(() -> new NotFoundException("Khong tim thay ticket"));
        User actor = em.getReference(User.class, actorUserId);
        TicketStatus old = ticket.getStatus();

        ticket.setStatus(newStatus);
        if (newStatus == TicketStatus.RESOLVED) ticket.setResolvedAt(LocalDateTime.now());
        if (newStatus == TicketStatus.CLOSED) ticket.setClosedAt(LocalDateTime.now());
        ticketDao.update(ticket);

        auditService.log(ticket, actor, "Cap nhat trang thai", old.name(), newStatus.name(), reason);

        if (newStatus == TicketStatus.RESOLVED) {
            notificationService.notifyUser(ticket.getUser().getId(), ticket, "Ticket da duoc giai quyet",
                    "Ticket " + ticket.getTicketCode() + " da chuyen sang trang thai Resolved. Vui long xac nhan.",
                    NotificationType.REPLY);
        }

        if (ticket.getStaff() != null && (newStatus == TicketStatus.RESOLVED || newStatus == TicketStatus.CLOSED)) {
            User staff = ticket.getStaff();
            staff.setCurrentWorkload(Math.max(0, staff.getCurrentWorkload() - 1));
            em.merge(staff);
            ticketLockService.unlock(ticketId, staff.getId());
        }
    }

    @Override
    public void reopen(Long ticketId, Long userId, String reason) {
        Ticket ticket = ticketDao.findById(ticketId).orElseThrow(() -> new NotFoundException("Khong tim thay ticket"));
        if (!ticket.getUser().getId().equals(userId)) throw new ForbiddenException("Ban khong co quyen mo lai ticket nay");
        if (ticket.getStatus() != TicketStatus.CLOSED && ticket.getStatus() != TicketStatus.RESOLVED)
            throw new ConflictException("Chi co the mo lai ticket da Resolved/Closed");

        TicketStatus old = ticket.getStatus();
        ticket.setStatus(TicketStatus.OPEN);
        ticket.setClosedAt(null);
        ticketDao.update(ticket);

        auditService.log(ticket, ticket.getUser(), "Mo lai ticket (UC-08)", old.name(), TicketStatus.OPEN.name(), reason);

        if (ticket.getStaff() != null) {
            notificationService.notifyUser(ticket.getStaff().getId(), ticket, "Ticket duoc mo lai",
                    "Nguoi dung da mo lai ticket " + ticket.getTicketCode() + ". Ly do: " + reason, NotificationType.REPLY);
        }
    }

    @Override
    public void sendMessage(Long ticketId, Long senderId, String message) {
        if (message == null || message.isBlank()) throw new ValidationException("Noi dung tin nhan khong duoc trong");
        Ticket ticket = ticketDao.findById(ticketId).orElseThrow(() -> new NotFoundException("Khong tim thay ticket"));
        User sender = em.getReference(User.class, senderId);

        TicketMessage saved = ticketMessageDao.save(TicketMessage.builder()
                .ticket(ticket).sender(sender).senderRole(resolveRole(sender)).message(message).build());

        // Realtime: day tin nhan vua luu toi moi client (User + Staff) dang mo cung ticket nay.
        // Khong lam nghiep vu that bai neu WebSocket loi - broadcast() da tu bat try/catch noi bo.
        chatSocketRegistry.broadcast(ticketId,
                JsonUtil.toJson(Map.of("type", "message", "data", TicketMapper.toMessageDto(saved))));

        Long notifyTargetId = sender.getId().equals(ticket.getUser().getId())
                ? (ticket.getStaff() != null ? ticket.getStaff().getId() : null)
                : ticket.getUser().getId();
        if (notifyTargetId != null) {
            notificationService.notifyUser(notifyTargetId, ticket, "Tin nhan moi tren ticket " + ticket.getTicketCode(),
                    message.length() > 100 ? message.substring(0, 100) + "..." : message, NotificationType.REPLY);
        }
    }

    private Role resolveRole(User u) {
        return u.getRole();
    }

    @Override
    public void escalate(Long ticketId, Long actorUserId, int newLevel, String reason) {
        if (newLevel < 1 || newLevel > 3) throw new ValidationException("Cap leo thang phai tu 1 den 3");
        Ticket ticket = ticketDao.findById(ticketId).orElseThrow(() -> new NotFoundException("Khong tim thay ticket"));
        User actor = em.getReference(User.class, actorUserId);
        int old = ticket.getEscalationLevel();

        ticket.setEscalationLevel(newLevel);
        ticket.setStatus(TicketStatus.PENDING);
        ticketDao.update(ticket);

        auditService.log(ticket, actor, "Escalate ticket (UC-13)", "L" + old, "L" + newLevel, reason);
    }

    @Override
    public void overrideStatus(Long ticketId, Long adminUserId, TicketStatus newStatus, String reason) {
        if (reason == null || reason.isBlank())
            throw new ValidationException("Admin Override bat buoc phai nhap ly do (UC-18)");
        Ticket ticket = ticketDao.findById(ticketId).orElseThrow(() -> new NotFoundException("Khong tim thay ticket"));
        User admin = em.getReference(User.class, adminUserId);
        TicketStatus old = ticket.getStatus();

        ticket.setStatus(newStatus);
        ticketDao.update(ticket);

        auditService.log(ticket, admin, "Admin Override trang thai ticket (UC-18)", old.name(), newStatus.name(), reason);
    }

    @Override
    public void assignToStaff(Long ticketId, Long adminUserId, Long staffId) {
        ticketRoutingService.assignToStaff(ticketId, staffId, adminUserId);
    }
}
