package com.garena.helpdesk.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Sinh ma ticket dang TK-YYYYMMDD-NNN, khop voi quy uoc da dung trong Figma prototype.
 * Bo dem theo ngay - du dung cho khoi luong ticket cua 1 do an; neu chay nhieu instance server
 * song song can chuyen sang DB SEQUENCE de dam bao khong trung ma.
 */
public final class TicketCodeGenerator {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyyMMdd");
    private static final AtomicInteger COUNTER = new AtomicInteger(0);
    private static volatile String lastDate = "";

    private TicketCodeGenerator() {}

    public static synchronized String next() {
        String today = LocalDate.now().format(FMT);
        if (!today.equals(lastDate)) {
            lastDate = today;
            COUNTER.set(0);
        }
        int seq = COUNTER.incrementAndGet();
        return String.format("TK-%s-%03d", today, seq);
    }
}
