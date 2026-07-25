package com.garena.helpdesk.dao;

import com.garena.helpdesk.entity.CannedResponse;
import java.util.List;

public interface CannedResponseDao extends BaseDao<CannedResponse, Long> {
    List<CannedResponse> search(String keyword);
}
