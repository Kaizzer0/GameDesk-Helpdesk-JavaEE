package com.garena.helpdesk.dto;

import java.util.List;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class DashboardStatsDTO {
    private Map<String, Long> ticketCountByStatus;
    private Map<String, Long> ticketCountByPriority;
    private Double avgResolutionHours;
    private Double satisfactionRatePercent;
    private List<StaffWorkloadDTO> staffWorkload;
    private long newTicketsToday;
    private long slaBreachedCount;
}
