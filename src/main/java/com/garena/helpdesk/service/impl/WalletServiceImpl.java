package com.garena.helpdesk.service.impl;

import com.garena.helpdesk.dao.WalletDao;
import com.garena.helpdesk.dto.WalletDTO;
import com.garena.helpdesk.dto.WalletTransactionDTO;
import com.garena.helpdesk.entity.Ticket;
import com.garena.helpdesk.entity.Wallet;
import com.garena.helpdesk.entity.WalletTransaction;
import com.garena.helpdesk.entity.WalletTxnType;
import com.garena.helpdesk.service.WalletService;
import java.math.BigDecimal;
import java.util.List;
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
    public WalletDTO getWalletDetails(Long userId) {
        ensureWalletExists(userId);
        Wallet wallet = walletDao.findByUserId(userId).orElseThrow();
        
        List<WalletTransaction> txns = em.createQuery(
                "SELECT t FROM WalletTransaction t LEFT JOIN FETCH t.ticket WHERE t.wallet.userId = :walletId ORDER BY t.createdAt DESC",
                WalletTransaction.class)
                .setParameter("walletId", wallet.getUserId())
                .getResultList();

        List<WalletTransactionDTO> txnDtos = txns.stream().map(t -> WalletTransactionDTO.builder()
                .id(t.getId())
                .amount(t.getAmount())
                .type(t.getType().name())
                .ticketCode(t.getTicket() != null ? t.getTicket().getTicketCode() : null)
                .createdAt(t.getCreatedAt())
                .build()).collect(java.util.stream.Collectors.toList());

        return WalletDTO.builder()
                .balance(wallet.getBalance())
                .transactions(txnDtos)
                .build();
    }

    @Override
    public void ensureWalletExists(Long userId) {
        if (!walletDao.findByUserId(userId).isPresent()) {
            Wallet w = Wallet.builder()
                .userId(userId)
                .user(em.getReference(com.garena.helpdesk.entity.User.class, userId))
                .balance(BigDecimal.ZERO)
                .build();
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
