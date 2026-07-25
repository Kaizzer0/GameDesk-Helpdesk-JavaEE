package com.garena.helpdesk.service;

import com.garena.helpdesk.entity.RefundResult;
import java.math.BigDecimal;

public interface RefundEngineService {
    /**
 * Danh gia hoan tien tu dong. Quy tac CHINH THUC (lay tu prototype thuc te da duoc xac nhan
     * trong TASK 8 cua tai lieu Figma-prompt): so tien <= 500.000d -> tu dong duyet; > 500.000d -> vao
     * hang doi Billing de Staff xet duyet thu cong; <= 0 -> tu choi.
     * (Tai lieu 1 mo ta quy tac khac - theo ngay mua/gio choi - xem giai thich trong PHAN 1.7 cua bao cao.)
     */
    RefundResult evaluate(Long ticketId);
}
