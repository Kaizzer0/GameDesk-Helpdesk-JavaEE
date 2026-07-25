package com.garena.helpdesk.dao;

import com.garena.helpdesk.entity.Blacklist;
import java.util.List;

public interface BlacklistDao extends BaseDao<Blacklist, Long> {
 /** tim ban ghi con hieu luc (chua het han) trung voi identifier - dung cho Filter. */
    List<Blacklist> findActiveMatches(String identifier);
}
