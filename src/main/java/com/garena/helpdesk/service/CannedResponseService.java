package com.garena.helpdesk.service;

import com.garena.helpdesk.dto.CannedResponseDTO;
import com.garena.helpdesk.entity.Ticket;
import com.garena.helpdesk.entity.User;
import java.util.List;

public interface CannedResponseService {
    List<CannedResponseDTO> search(String keyword);
    CannedResponseDTO create(String shortcut, String title, String bodyTemplate, Long createdByUserId);
 /** Dien Dynamic Macros: {tenNguoiDung} {maTicket} {game} {loaiLoi} {tenNhanVien} {trangThai} */
    String applyMacros(String template, Ticket ticket, User staff);
}
