package com.garena.helpdesk.service;

import com.garena.helpdesk.dto.DashboardStatsDTO;

public interface DashboardService {
 /** Ket qua duoc cache (TTL 5 phut) de tranh chay lai aggregation query lien tuc. */
    DashboardStatsDTO getStats();
}
