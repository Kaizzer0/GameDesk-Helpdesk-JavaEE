package com.garena.helpdesk.service.impl;

import com.garena.helpdesk.dao.WalletDao;
import com.garena.helpdesk.entity.Ticket;
import com.garena.helpdesk.entity.Wallet;
import com.garena.helpdesk.entity.WalletTransaction;
import com.garena.helpdesk.entity.WalletTxnType;
import com.garena.helpdesk.service.WalletService;
import java.math.BigDecimal;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@Stateless
public class WalletServiceImpl implements WalletService {

    @EJB
    private WalletDao walletDao;

    @PersistenceContext(unitName = "helpdeskPU")
    private EntityManager em;

    @Override
    public BigDecimal getBalance(Long userId) {
        return walletDao.findByUserId(userId).map(Wallet::getBalance).orElse(BigDecimal.ZERO);
    }

    @Override
    public void ensureWalletExists(Long userId) {
        if (!walletDao.findByUserId(userId).isPresent()) {
            Wallet w = Wallet.builder().userId(userId).balance(BigDecimal.ZERO).build();
            walletDao.save(w);
        }
    }

    @Override
    public void credit(Long userId, BigDecimal amount, Ticket ticket) {
        ensureWalletExists(userId);
        Wallet wallet = walletDao.findByUserId(userId).orElseThrow();
        wallet.setBalance(wallet.getBalance().add(amount));
        walletDao.update(wallet);

        em.persist(WalletTransaction.builder()
                .wallet(wallet)
                .ticket(ticket)
                .amount(amount)
                .type(WalletTxnType.REFUND)
                .build());
    }
}
