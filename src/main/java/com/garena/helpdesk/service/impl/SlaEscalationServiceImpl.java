package com.garena.helpdesk.service.impl;

import com.garena.helpdesk.config.AppConfig;
import com.garena.helpdesk.dao.TicketDao;
import com.garena.helpdesk.dao.UserDao;
import com.garena.helpdesk.entity.NotificationType;
import com.garena.helpdesk.entity.Priority;
import com.garena.helpdesk.entity.Role;
import com.garena.helpdesk.entity.Ticket;
import com.garena.helpdesk.entity.User;
import com.garena.helpdesk.service.AuditService;
import com.garena.helpdesk.service.NotificationService;
import java.time.LocalDateTime;
import java.util.List;
import java.util.logging.Logger;
import jakarta.ejb.EJB;
import jakarta.ejb.Schedule;
import jakarta.ejb.Singleton;
import jakarta.ejb.Startup;

/**
 * "SLA Daemon". EJB Timer Service tu dong (@Schedule) - KHONG can cron ngoai, KHONG can
 * Quartz, GlassFish tu goi phuong thuc nay dinh ky. @Singleton + @Startup de bean duoc khoi tao
 * ngay khi app deploy (dam bao timer duoc dang ky tu dau, khong doi request dau tien).
 *
 * Theo tai lieu goc: quet moi 5 phut, ticket HIGH chua duoc nhan qua 30 phut -> nang len CRITICAL
 * va bao Supervisor. O day tong quat hoa: dung sla_deadline (tu SlaConfig, xem AppConfig) thay vi
 * hang so "30 phut" cung nhac de linh hoat theo tung muc priority do Admin cau hinh (UC-17).
 */
@Singleton
@Startup
public class SlaEscalationServiceImpl {

    private static final Logger LOGGER = Logger.getLogger(SlaEscalationServiceImpl.class.getName());

    @EJB private TicketDao ticketDao;
    @EJB private UserDao userDao;
    @EJB private AuditService auditService;
    @EJB private NotificationService notificationService;

    @Schedule(minute = "*/5", hour = "*", persistent = false, info = "SLA escalation scan - moi 5 phut")
    public void scanAndEscalate() {
        LocalDateTime now = LocalDateTime.now();
        List<Ticket> breaching = ticketDao.findAllBreachingSla(now);
        if (breaching.isEmpty()) return;

        List<User> admins = userDao.findByRole(Role.ADMIN);

        for (Ticket ticket : breaching) {
            int oldLevel = ticket.getEscalationLevel();
            int newLevel = Math.min(3, oldLevel + 1);
            ticket.setEscalationLevel(newLevel);
            if (ticket.getPriority() != Priority.HIGH) {
                ticket.setPriority(Priority.HIGH);
            }
            ticketDao.update(ticket);

            auditService.logSystem(ticket, "System (SLA Daemon)", "Tu dong leo thang do vi pham SLA",
                    "L" + oldLevel, "L" + newLevel, "Qua han sla_deadline=" + ticket.getSlaDeadline());

            for (User admin : admins) {
                notificationService.notifyUser(admin.getId(), ticket, "Ticket vi pham SLA",
                        "Ticket " + ticket.getTicketCode() + " da tu dong leo thang len L" + newLevel + " do qua han xu ly.",
                        NotificationType.ESCALATE);
            }
        }
        LOGGER.info("SLA Daemon: da xu ly " + breaching.size() + " ticket vi pham SLA luc " + now);
    }
}
