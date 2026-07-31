package com.garena.helpdesk.listener;

import com.garena.helpdesk.service.TicketRoutingService;
import java.util.logging.Level;
import java.util.logging.Logger;
import jakarta.ejb.ActivationConfigProperty;
import jakarta.ejb.EJB;
import jakarta.ejb.MessageDriven;
import jakarta.jms.Message;
import jakarta.jms.MessageListener;
import jakarta.jms.ObjectMessage;

/**
 * Message-Driven Bean lang nghe JMS Queue "jms/TicketQueue" (khai bao trong
 * WEB-INF/glassfish/glassfish-resources.xml). Khi TicketService tao ticket moi, no gui 1
 * ObjectMessage chua ticketId vao queue nay; MDB xu ly BAT DONG BO nen KHONG lam cham
 * response tra ve cho nguoi dung khi submit ticket (dung yeu cau "khong block UI" trong tai lieu).
 */
@MessageDriven(activationConfig = {
        @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "jakarta.jms.Queue"),
        @ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "jms/TicketQueue"),
        @ActivationConfigProperty(propertyName = "acknowledgeMode", propertyValue = "Auto-acknowledge")
})
public class TicketRoutingMDB implements MessageListener {

    private static final Logger LOGGER = Logger.getLogger(TicketRoutingMDB.class.getName());

    @EJB
    private TicketRoutingService ticketRoutingService;

    @Override
    public void onMessage(Message message) {
        try {
            if (message instanceof ObjectMessage) {
                Long ticketId = (Long) ((ObjectMessage) message).getObject();
                ticketRoutingService.notifyAdminsNewTicket(ticketId);
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Loi xu ly TicketRoutingMDB", e);
        }
    }
}
