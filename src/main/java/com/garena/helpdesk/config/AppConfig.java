package com.garena.helpdesk.config;

import java.math.BigDecimal;

/**
 * Hang so cau hinh toan he thong. Trong ban demo de o dang constant cho de doi;
 * neu muon chinh runtime khong can build lai, chuyen sang doc tu bang system_settings (tuong tu SlaConfig)
 * hoac bien moi truong GlassFish (JNDI env-entry trong web.xml).
 */
public final class AppConfig {

    private AppConfig() {}

 /** Nguong tu dong duyet hoan tien (VND). Day la quy tac CANONICAL lay tu prototype thuc te,
     *  khac voi quy tac "mua < 14 ngay va choi < 2 gio" trong tai lieu 1 - xem PHAN 1.7 trong bao cao. */
    public static final BigDecimal AUTO_REFUND_THRESHOLD = new BigDecimal("500000");

 /** Thoi gian khoa ticket khi 1 Staff nhan xu ly (phut). */
    public static final int TICKET_LOCK_MINUTES = 15;

 /** Chu ky quet SLA Daemon (phut). */
    public static final int SLA_SCAN_INTERVAL_MINUTES = 5;

    /** true = khong gui email that, chi log ra console/server log - bat khi chua cau hinh SMTP that. */
    public static final boolean EMAIL_DEV_MODE = true;

    public static final String SMTP_HOST = "smtp.gmail.com";
    public static final int SMTP_PORT = 587;
    public static final String SMTP_USERNAME = "CHANGE_ME@gmail.com";
    public static final String SMTP_APP_PASSWORD = "CHANGE_ME";

    public static final int OTP_EXPIRY_MINUTES = 10;
    public static final int EMAIL_VERIFICATION_EXPIRY_HOURS = 24;

    public static final int DEFAULT_PAGE_SIZE = 20;
}
