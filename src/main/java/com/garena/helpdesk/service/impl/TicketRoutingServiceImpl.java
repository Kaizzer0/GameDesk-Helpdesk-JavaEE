package com.garena.helpdesk.service.impl;

import com.garena.helpdesk.dao.TicketDao;
import com.garena.helpdesk.dao.UserDao;
import com.garena.helpdesk.entity.Notification;
import com.garena.helpdesk.entity.NotificationType;
import com.garena.helpdesk.entity.Ticket;
import com.garena.helpdesk.entity.User;
import com.garena.helpdesk.service.AuditService;
import com.garena.helpdesk.service.NotificationService;
import com.garena.helpdesk.service.TicketRoutingService;
import java.util.List;
import java.util.logging.Logger;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;

/**
 * Logic phan loai/dieu phoi thuan tuy, tach rieng khoi TicketRoutingMDB de:
 *  1) Co the unit-test logic ma khong can khoi dong JMS.
 *  2) Servlet co the goi truc tiep (dong bo) trong moi truong demo neu chua cau hinh JMS xong,
 *     chi can doi noi goi tu "gui JMS message" sang "goi thang service nay".
 */
@Stateless
public class TicketRoutingServiceImpl implements TicketRoutingService {

    private static final Logger LOGGER = Logger.getLogger(TicketRoutingServiceImpl.class.getName());

    @EJB private TicketDao ticketDao;
    @EJB private UserDao userDao;
    @EJB private AuditService auditService;
    @EJB private NotificationService notificationService;

    @Override
    public void notifyAdminsNewTicket(Long ticketId) {
        Ticket ticket = ticketDao.findById(ticketId).orElse(null);
        if (ticket == null) {
            LOGGER.warning("notifyAdminsNewTicket: khong tim thay ticket id=" + ticketId);
            return;
        }

        List<User> admins = userDao.findByRole(com.garena.helpdesk.entity.Role.ADMIN);
        for (User admin : admins) {
            notificationService.notifyUser(admin.getId(), ticket, "Ticket moi cho phan cong",
                    "Ticket " + ticket.getTicketCode() + " (" + ticket.getTitle() + ") dang cho phan cong.",
                    NotificationType.NEW);
        }
    }

    @Override
    public void assignToStaff(Long ticketId, Long staffId, Long adminUserId) {
        Ticket ticket = ticketDao.findById(ticketId).orElse(null);
        if (ticket == null) {
            throw new IllegalArgumentException("Khong tim thay ticket");
        }
        
        if (ticket.getStatus() != com.garena.helpdesk.entity.TicketStatus.PENDING_ASSIGNMENT || ticket.getStaff() != null) {
            throw new IllegalArgumentException("Ticket khong o trang thai cho phan cong");
        }

        User staff = userDao.findById(staffId).orElse(null);
        if (staff == null || staff.getRole() != com.garena.helpdesk.entity.Role.STAFF) {
            throw new IllegalArgumentException("Staff khong hop le");
        }

        User admin = userDao.findById(adminUserId).orElse(null);

        ticket.setStaff(staff);
        ticket.setStatus(com.garena.helpdesk.entity.TicketStatus.OPEN);
        ticketDao.update(ticket);

        staff.setCurrentWorkload(staff.getCurrentWorkload() + 1);
        userDao.update(staff);

        auditService.logSystem(ticket, admin != null ? admin.getFullName() : "Admin", "Phan cong ticket",
                null, staff.getFullName(), "Admin chon staff " + staff.getFullName() + " de xu ly ticket");

        notificationService.notifyUser(staff.getId(), ticket, "Ban duoc giao ticket moi",
                "Ticket " + ticket.getTicketCode() + " (" + ticket.getTitle() + ") vua duoc phan cong cho ban boi Admin.",
                NotificationType.ASSIGN);
    }
}
