package com.garena.helpdesk.service;

import java.util.List;

public interface MergeService {
 /** Gop nhieu ticket trung lap thanh 1 Incident chinh (master). */
    void mergeTickets(Long masterTicketId, List<Long> childTicketIds, String resolution, Long actorUserId);
}
