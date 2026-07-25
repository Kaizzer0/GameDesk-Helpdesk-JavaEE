package com.garena.helpdesk.service.impl;

import com.garena.helpdesk.dao.UserDao;
import com.garena.helpdesk.dto.DashboardStatsDTO;
import com.garena.helpdesk.dto.StaffWorkloadDTO;
import com.garena.helpdesk.entity.Role;
import com.garena.helpdesk.entity.TicketStatus;
import com.garena.helpdesk.entity.User;
import com.garena.helpdesk.service.CacheService;
import com.garena.helpdesk.service.DashboardService;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;

/** Stateless Session Bean thuc hien aggregation query, ket qua cache 5 phut (Redis TTL trong tai lieu goc,
 *  o day dung CacheService de co the doi implementation ma khong sua code o day - xem CacheService). */
@Stateless
public class DashboardServiceImpl implements DashboardService {

    private static final String CACHE_KEY = "dashboard:stats";
    private static final int CACHE_TTL_SECONDS = 300;

    @PersistenceContext(unitName = "helpdeskPU")
    private EntityManager em;

    @EJB private UserDao userDao;
    @EJB private CacheService cacheService;

    @Override
    @SuppressWarnings("unchecked")
    public DashboardStatsDTO getStats() {
        Object cached = cacheService.get(CACHE_KEY);
        if (cached != null) return (DashboardStatsDTO) cached;

        Map<String, Long> byStatus = new LinkedHashMap<>();
        for (TicketStatus s : TicketStatus.values()) {
            Long count = em.createQuery("SELECT COUNT(t) FROM Ticket t WHERE t.status = :s", Long.class)
                    .setParameter("s", s).getSingleResult();
            byStatus.put(s.name(), count);
        }

        Map<String, Long> byPriority = new LinkedHashMap<>();
        List<Object[]> rows = em.createQuery(
                "SELECT t.priority, COUNT(t) FROM Ticket t GROUP BY t.priority", Object[].class).getResultList();
        for (Object[] row : rows) byPriority.put(row[0].toString(), (Long) row[1]);

        // QA fix: JPQL FUNCTION('TIMESTAMPDIFF', ...) la cu phap rieng cua MySQL, EclipseLink khong
        // dich duoc sang T-SQL cua SQL Server (bao loi NullPointerException trong HermesParser o
        // moi lan goi /api/dashboard/stats). Thay vi phu thuoc ham SQL cua 1 hang cu the, lay ve
        // 2 cot thoi gian roi tinh trung binh ngay trong Java - chay dung tren moi loai CSDL.
        List<Object[]> resolvedTimes = em.createQuery(
                "SELECT t.createdAt, t.resolvedAt FROM Ticket t WHERE t.resolvedAt IS NOT NULL", Object[].class)
                .getResultList();
        double avgResolutionHours = resolvedTimes.isEmpty() ? 0.0 : resolvedTimes.stream()
                .mapToLong(row -> ChronoUnit.HOURS.between((LocalDateTime) row[0], (LocalDateTime) row[1]))
                .average().orElse(0.0);

        Long totalRated = em.createQuery("SELECT COUNT(r) FROM Rating r", Long.class).getSingleResult();
        Long totalSatisfied = em.createQuery("SELECT COUNT(r) FROM Rating r WHERE r.score >= 4", Long.class).getSingleResult();
        double satisfactionRate = (totalRated == null || totalRated == 0) ? 0.0 : (totalSatisfied * 100.0 / totalRated);

        List<User> staffList = userDao.findByRole(Role.STAFF);
        List<StaffWorkloadDTO> workload = staffList.stream().map(s -> {
            Long avgRatingLong = null;
            Double avg = em.createQuery("SELECT AVG(r.score) FROM Rating r WHERE r.staff.id = :sid", Double.class)
                    .setParameter("sid", s.getId()).getSingleResult();
            return StaffWorkloadDTO.builder()
                    .staffId(s.getId()).staffName(s.getFullName())
                    .openTicketCount(s.getCurrentWorkload())
                    .avgRating(avg == null ? 0.0 : avg)
                    .build();
        }).collect(Collectors.toList());

        long newToday = em.createQuery("SELECT COUNT(t) FROM Ticket t WHERE t.createdAt >= :start", Long.class)
                .setParameter("start", LocalDate.now().atStartOfDay()).getSingleResult();

        long slaBreached = em.createQuery(
                "SELECT COUNT(t) FROM Ticket t WHERE t.status NOT IN :closed AND t.slaDeadline < :now", Long.class)
                .setParameter("closed", java.util.Arrays.asList(TicketStatus.RESOLVED, TicketStatus.CLOSED, TicketStatus.MERGED))
                .setParameter("now", LocalDateTime.now()).getSingleResult();

        DashboardStatsDTO dto = DashboardStatsDTO.builder()
                .ticketCountByStatus(byStatus)
                .ticketCountByPriority(byPriority)
                .avgResolutionHours(avgResolutionHours)
                .satisfactionRatePercent(satisfactionRate)
                .staffWorkload(workload)
                .newTicketsToday(newToday)
                .slaBreachedCount(slaBreached)
                .build();

        cacheService.put(CACHE_KEY, dto, CACHE_TTL_SECONDS);
        return dto;
    }
}
