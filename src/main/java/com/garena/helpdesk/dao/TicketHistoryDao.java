package com.garena.helpdesk.dao;

import com.garena.helpdesk.entity.TicketHistory;
import java.util.List;

public interface TicketHistoryDao extends BaseDao<TicketHistory, Long> {
    List<TicketHistory> findByTicket(Long ticketId);
    List<TicketHistory> search(String keyword, int page, int pageSize);
}
