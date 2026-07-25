package com.garena.helpdesk.dao;

import com.garena.helpdesk.entity.Priority;
import com.garena.helpdesk.entity.SlaConfig;
import java.util.List;
import java.util.Optional;

public interface SlaConfigDao extends BaseDao<SlaConfig, Long> {
    Optional<SlaConfig> findByPriority(Priority priority);
    List<SlaConfig> findAllOrdered();
}
