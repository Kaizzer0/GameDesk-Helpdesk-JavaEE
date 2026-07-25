package com.garena.helpdesk.service.impl;

import com.garena.helpdesk.entity.Ticket;
import com.garena.helpdesk.service.ExportService;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

/**
 * Xuat CSV thuan (khong phu thuoc thu vien ngoai) - mo truc tiep duoc bang Excel/Google Sheet.
 * Neu muon xuat .xlsx that (dinh dang, nhieu sheet...), them dependency Apache POI vao pom.xml
 * va thay phan ghi chuoi ben duoi bang XSSFWorkbook - khong anh huong cac tang khac vi Servlet
 * chi goi exportTicketsCsv() va ghi ra OutputStream.
 */
@Stateless
public class ExportServiceImpl implements ExportService {

    @PersistenceContext(unitName = "helpdeskPU")
    private EntityManager em;

    @Override
    public String exportTicketsCsv(LocalDate from, LocalDate to) {
        LocalDateTime start = from.atStartOfDay();
        LocalDateTime end = to.plusDays(1).atStartOfDay();

        List<Ticket> tickets = em.createQuery(
                "SELECT t FROM Ticket t WHERE t.createdAt >= :start AND t.createdAt < :end ORDER BY t.createdAt",
                Ticket.class)
                .setParameter("start", start).setParameter("end", end).getResultList();

        StringBuilder sb = new StringBuilder();
        sb.append("Ma ticket,Tieu de,Nguoi gui,Nhan vien xu ly,Trang thai,Uu tien,Ngay tao,Ngay dong\n");
        for (Ticket t : tickets) {
            sb.append(csv(t.getTicketCode())).append(',')
              .append(csv(t.getTitle())).append(',')
              .append(csv(t.getUser() != null ? t.getUser().getFullName() : "")).append(',')
              .append(csv(t.getStaff() != null ? t.getStaff().getFullName() : "")).append(',')
              .append(csv(t.getStatus().name())).append(',')
              .append(csv(t.getPriority().name())).append(',')
              .append(csv(String.valueOf(t.getCreatedAt()))).append(',')
              .append(csv(t.getClosedAt() != null ? t.getClosedAt().toString() : ""))
              .append('\n');
        }
        return sb.toString();
    }

    private String csv(String value) {
        if (value == null) return "";
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}
