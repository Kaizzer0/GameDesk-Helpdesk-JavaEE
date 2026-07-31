package com.garena.helpdesk.service;

import com.garena.helpdesk.dto.TicketCreateRequest;
import com.garena.helpdesk.dto.TicketDetailDTO;
import com.garena.helpdesk.dto.TicketListItemDTO;
import com.garena.helpdesk.entity.Priority;
import com.garena.helpdesk.entity.TicketStatus;
import java.util.List;

public interface TicketService {
 /** Tao ticket moi. Gia dinh request DA di qua BlacklistFilter truoc khi toi day. */
    TicketDetailDTO createTicket(Long userId, TicketCreateRequest request);

    List<TicketListItemDTO> myTickets(Long userId);

    List<TicketListItemDTO> search(TicketStatus status, Priority priority, String keyword, int page, int pageSize);

    List<TicketListItemDTO> queueForStaff(Long staffId, TicketStatus status, Priority priority);

    TicketDetailDTO getDetail(Long ticketId);

    void updateStatus(Long ticketId, Long actorUserId, TicketStatus newStatus, String reason);

    /** UC-08 - Mo lai ticket da dong. */
    void reopen(Long ticketId, Long userId, String reason);

 /** Staff gui phan hoi (co the la Canned Response da dien Dynamic Macro). */
    void sendMessage(Long ticketId, Long senderId, String message);

    /** UC-13 - Staff tu chuyen len cap xu ly cao hon. */
    void escalate(Long ticketId, Long actorUserId, int newLevel, String reason);

    /** UC-18 - Admin ep doi trang thai (Override), luon phai co ly do va duoc ghi audit rieng. */
    void overrideStatus(Long ticketId, Long adminUserId, TicketStatus newStatus, String reason);

    void assignToStaff(Long ticketId, Long adminUserId, Long staffId);
}
