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
    public void assignBestStaff(Long ticketId) {
        Ticket ticket = ticketDao.findById(ticketId).orElse(null);
        if (ticket == null) {
            LOGGER.warning("assignBestStaff: khong tim thay ticket id=" + ticketId);
            return;
        }
        if (ticket.getStaff() != null) return; // da co nguoi xu ly, khong gan lai

        List<User> candidates = userDao.findStaffOrderByWorkloadAsc();
        if (candidates.isEmpty()) {
            LOGGER.warning("assignBestStaff: khong co Staff nao dang ACTIVE de dieu phoi ticket " + ticket.getTicketCode());
            return;
        }

        User staff = candidates.get(0);
        ticket.setStaff(staff);
        ticket.setStatus(com.garena.helpdesk.entity.TicketStatus.OPEN);
        ticketDao.update(ticket);

        staff.setCurrentWorkload(staff.getCurrentWorkload() + 1);
        userDao.update(staff);

        auditService.logSystem(ticket, "System (Auto-routing)", "Tu dong dieu phoi ticket",
                null, staff.getFullName(), "Can bang tai theo workload thap nhat trong hang doi " + ticket.getCategory().getTargetQueue());

        notificationService.notifyUser(staff.getId(), ticket, "Ban duoc giao ticket moi",
                "Ticket " + ticket.getTicketCode() + " (" + ticket.getTitle() + ") vua duoc dieu phoi cho ban.",
                NotificationType.ASSIGN);
    }
}
