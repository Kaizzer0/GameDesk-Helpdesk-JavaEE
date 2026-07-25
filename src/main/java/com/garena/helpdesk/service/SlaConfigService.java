package com.garena.helpdesk.service;

import com.garena.helpdesk.entity.SlaConfig;
import java.util.List;

public interface SlaConfigService {
    List<SlaConfig> listAll();
    void update(String priority, int responseHours, Long adminUserId);
}
