package com.garena.helpdesk.listener;

import com.garena.helpdesk.entity.Game;
import com.garena.helpdesk.entity.Priority;
import com.garena.helpdesk.entity.Role;
import com.garena.helpdesk.entity.SlaConfig;
import com.garena.helpdesk.entity.TargetQueue;
import com.garena.helpdesk.entity.TicketCategory;
import com.garena.helpdesk.entity.User;
import com.garena.helpdesk.entity.UserStatus;
import com.garena.helpdesk.entity.Wallet;
import com.garena.helpdesk.util.PasswordUtil;
import java.math.BigDecimal;
import java.util.logging.Logger;
import jakarta.annotation.Resource;
import jakarta.ejb.EJB;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import jakarta.transaction.UserTransaction;

/**
 * Seed du lieu khoi dong (3 tai khoan demo + danh muc + SLA mac dinh) de nhom co the chay thu
 * ngay sau khi deploy ma khong can insert tay. Chi seed khi bang users con trong (idempotent).
 *
 * Ghi chu: ServletContextListener KHONG the @PersistenceContext/@EJB inject truc tiep mot cach
 * dang tin cay tren moi phien ban GlassFish, nen o day dung EntityManagerFactory thu cong +
 * UserTransaction JTA tra ve tu JNDI - cach lam an toan, portable cho moi container Java EE 8.
 */
@WebListener
public class AppContextListener implements ServletContextListener {

    private static final Logger LOGGER = Logger.getLogger(AppContextListener.class.getName());

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        EntityManagerFactory emf = Persistence.createEntityManagerFactory("helpdeskPU");
        EntityManager em = emf.createEntityManager();
        try {
            Long userCount = em.createQuery("SELECT COUNT(u) FROM User u", Long.class).getSingleResult();
            if (userCount != null && userCount > 0) {
                LOGGER.info("AppContextListener: du lieu da ton tai, bo qua seed.");
                return;
            }

            javax.naming.InitialContext ctx = new javax.naming.InitialContext();
            UserTransaction tx = (UserTransaction) ctx.lookup("java:comp/UserTransaction");
            tx.begin();
            em.joinTransaction();

            User admin = User.builder().email("admin@garena-helpdesk.vn").passwordHash(PasswordUtil.hash("Admin@123"))
                    .fullName("Quan Tri Vien").role(Role.ADMIN).status(UserStatus.ACTIVE).build();
            User staff = User.builder().email("staff@garena-helpdesk.vn").passwordHash(PasswordUtil.hash("Staff@123"))
                    .fullName("Nhan Vien Ho Tro").role(Role.STAFF).status(UserStatus.ACTIVE).build();
            User user = User.builder().email("user@garena-helpdesk.vn").passwordHash(PasswordUtil.hash("User@123"))
                    .fullName("Nguoi Choi Demo").role(Role.USER).status(UserStatus.ACTIVE).build();
            em.persist(admin); em.persist(staff); em.persist(user);

            Game lienquan = Game.builder().name("Lien Quan Mobile").genre("MOBA").colorHex("#f5484f").build();
            Game freefire = Game.builder().name("Free Fire").genre("Battle Royale").colorHex("#ff8a00").build();
            em.persist(lienquan); em.persist(freefire);

            TicketCategory refund = TicketCategory.builder().code("REFUND").name("Thanh toan & Nap tien")
                    .defaultPriority(Priority.HIGH).targetQueue(TargetQueue.BILLING).build();
            TicketCategory account = TicketCategory.builder().code("ACCOUNT").name("Tai khoan")
                    .defaultPriority(Priority.MEDIUM).targetQueue(TargetQueue.SECURITY).build();
            TicketCategory technical = TicketCategory.builder().code("TECHNICAL").name("Loi ky thuat")
                    .defaultPriority(Priority.MEDIUM).targetQueue(TargetQueue.TECH).build();
            TicketCategory other = TicketCategory.builder().code("OTHER").name("Khac")
                    .defaultPriority(Priority.LOW).targetQueue(TargetQueue.GENERAL).build();
            em.persist(refund); em.persist(account); em.persist(technical); em.persist(other);

            em.persist(SlaConfig.builder().priority(Priority.HIGH).responseHours(4).build());
            em.persist(SlaConfig.builder().priority(Priority.MEDIUM).responseHours(8).build());
            em.persist(SlaConfig.builder().priority(Priority.LOW).responseHours(24).build());

            em.flush();
            em.persist(Wallet.builder().userId(user.getId()).balance(BigDecimal.ZERO).build());

            tx.commit();
            LOGGER.info("AppContextListener: seed du lieu mau thanh cong.");
        } catch (Exception e) {
            LOGGER.severe("AppContextListener: loi khi seed du lieu - " + e.getMessage());
        } finally {
            em.close();
            emf.close();
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        // khong can xu ly dac biet
    }
}
