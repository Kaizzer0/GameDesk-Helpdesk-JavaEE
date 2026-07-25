package com.garena.helpdesk.service;

import com.garena.helpdesk.entity.Ticket;
import java.math.BigDecimal;

public interface WalletService {
    BigDecimal getBalance(Long userId);
    void credit(Long userId, BigDecimal amount, Ticket ticket);
    void ensureWalletExists(Long userId);
}
