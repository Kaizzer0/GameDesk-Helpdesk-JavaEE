package com.garena.helpdesk.dao;

import com.garena.helpdesk.entity.TicketMessage;
import java.util.List;

public interface TicketMessageDao extends BaseDao<TicketMessage, Long> {
    List<TicketMessage> findByTicket(Long ticketId);
}
