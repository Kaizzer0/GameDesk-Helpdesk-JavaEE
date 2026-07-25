package com.garena.helpdesk.dao.impl;

import com.garena.helpdesk.dao.WalletDao;
import com.garena.helpdesk.entity.Wallet;
import java.util.Optional;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@Stateless
public class WalletDaoImpl extends AbstractJpaDao<Wallet, Long> implements WalletDao {
    @PersistenceContext(unitName = "helpdeskPU") private EntityManager em;
    @Override protected EntityManager em() { return em; }
    @Override protected Class<Wallet> getEntityClass() { return Wallet.class; }

    @Override
    public Optional<Wallet> findByUserId(Long userId) {
        return findById(userId);
    }
}
