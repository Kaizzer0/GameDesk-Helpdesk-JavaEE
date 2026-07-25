package com.garena.helpdesk.service.impl;

import com.garena.helpdesk.dao.CannedResponseDao;
import com.garena.helpdesk.dto.CannedResponseDTO;
import com.garena.helpdesk.entity.CannedResponse;
import com.garena.helpdesk.entity.Ticket;
import com.garena.helpdesk.entity.User;
import com.garena.helpdesk.mapper.CannedResponseMapper;
import com.garena.helpdesk.service.CannedResponseService;
import java.util.List;
import java.util.stream.Collectors;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@Stateless
public class CannedResponseServiceImpl implements CannedResponseService {

    @EJB private CannedResponseDao cannedResponseDao;

    @PersistenceContext(unitName = "helpdeskPU")
    private EntityManager em;

    @Override
    public List<CannedResponseDTO> search(String keyword) {
        return cannedResponseDao.search(keyword).stream().map(CannedResponseMapper::toDto).collect(Collectors.toList());
    }

    @Override
    public CannedResponseDTO create(String shortcut, String title, String bodyTemplate, Long createdByUserId) {
        User creator = em.getReference(User.class, createdByUserId);
        CannedResponse cr = cannedResponseDao.save(CannedResponse.builder()
                .shortcut(shortcut).title(title).bodyTemplate(bodyTemplate).createdBy(creator).build());
        return CannedResponseMapper.toDto(cr);
    }

    @Override
    public String applyMacros(String template, Ticket ticket, User staff) {
        if (template == null) return "";
        String result = template;
        result = result.replace("{tenNguoiDung}", ticket.getUser() != null ? ticket.getUser().getFullName() : "");
        result = result.replace("{maTicket}", ticket.getTicketCode() != null ? ticket.getTicketCode() : "");
        result = result.replace("{game}", ticket.getGame() != null ? ticket.getGame().getName() : "");
        result = result.replace("{loaiLoi}", ticket.getCategory() != null ? ticket.getCategory().getName() : "");
        result = result.replace("{tenNhanVien}", staff != null ? staff.getFullName() : "");
        result = result.replace("{trangThai}", ticket.getStatus() != null ? ticket.getStatus().name() : "");
        return result;
    }
}
