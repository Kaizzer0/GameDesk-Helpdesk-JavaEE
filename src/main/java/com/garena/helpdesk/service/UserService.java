package com.garena.helpdesk.service;

import com.garena.helpdesk.dto.TicketListItemDTO;
import com.garena.helpdesk.dto.UserDTO;
import java.util.List;

public interface UserService {
    List<UserDTO> listByRole(String role);
    void setStatus(Long userId, String status, Long actorAdminId);
    void changeRole(Long userId, String role, Long actorAdminId);
    /** UC-15 - Staff/Admin tra cuu toan bo lich su ticket cua 1 nguoi dung theo email. */
    List<TicketListItemDTO> lookupHistoryByEmail(String email);
}
