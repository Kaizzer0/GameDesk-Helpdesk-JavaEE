package com.garena.helpdesk.service.impl;

import com.garena.helpdesk.dao.TicketDao;
import com.garena.helpdesk.dao.UserDao;
import com.garena.helpdesk.dto.TicketListItemDTO;
import com.garena.helpdesk.dto.UserDTO;
import com.garena.helpdesk.entity.Role;
import com.garena.helpdesk.entity.User;
import com.garena.helpdesk.entity.UserStatus;
import com.garena.helpdesk.exception.NotFoundException;
import com.garena.helpdesk.mapper.TicketMapper;
import com.garena.helpdesk.mapper.UserMapper;
import com.garena.helpdesk.service.AuditService;
import com.garena.helpdesk.service.UserService;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;

/** UC-15, quan ly tai khoan (man hinh Admin Accounts trong Figma). */
@Stateless
public class UserServiceImpl implements UserService {

    @EJB private UserDao userDao;
    @EJB private TicketDao ticketDao;
    @EJB private AuditService auditService;

    @Override
    public List<UserDTO> listByRole(String role) {
        List<User> users = (role == null || role.isBlank()) ? userDao.findAll() : userDao.findByRole(Role.valueOf(role));
        return users.stream().map(UserMapper::toDto).collect(Collectors.toList());
    }

    @Override
    public void setStatus(Long userId, String status, Long actorAdminId) {
        User u = userDao.findById(userId).orElseThrow(() -> new NotFoundException("Khong tim thay tai khoan"));
        UserStatus old = u.getStatus();
        u.setStatus(UserStatus.valueOf(status));
        userDao.update(u);
        auditService.logSystem(null, "Admin", "Doi trang thai tai khoan " + u.getEmail(), old.name(), status, null);
    }

    @Override
    public void changeRole(Long userId, String role, Long actorAdminId) {
        User u = userDao.findById(userId).orElseThrow(() -> new NotFoundException("Khong tim thay tai khoan"));
        Role old = u.getRole();
        u.setRole(Role.valueOf(role));
        userDao.update(u);
        auditService.logSystem(null, "Admin", "Phan quyen lai tai khoan " + u.getEmail(), old.name(), role, null);
    }

    @Override
    public List<TicketListItemDTO> lookupHistoryByEmail(String email) {
        User u = userDao.findByEmail(email).orElse(null);
        if (u == null) return Collections.emptyList();
        return ticketDao.findByUser(u.getId()).stream().map(TicketMapper::toListItem).collect(Collectors.toList());
    }
}
