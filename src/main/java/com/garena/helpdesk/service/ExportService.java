package com.garena.helpdesk.service;

import java.time.LocalDate;

public interface ExportService {
    /** UC-20 - Xuat danh sach ticket trong khoang thoi gian ra dinh dang CSV (mo duoc bang Excel). */
    String exportTicketsCsv(LocalDate from, LocalDate to);
}
