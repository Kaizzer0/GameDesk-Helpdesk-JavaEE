package com.garena.helpdesk.dao;

import com.garena.helpdesk.entity.RefundRequest;
import java.util.Optional;

public interface RefundRequestDao extends BaseDao<RefundRequest, Long> {
    Optional<RefundRequest> findByTicket(Long ticketId);
}
