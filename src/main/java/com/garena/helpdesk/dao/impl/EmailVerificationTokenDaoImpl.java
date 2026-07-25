package com.garena.helpdesk.dao.impl;

import com.garena.helpdesk.dao.EmailVerificationTokenDao;
import com.garena.helpdesk.entity.EmailVerificationToken;
import java.util.Optional;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;

@Stateless
public class EmailVerificationTokenDaoImpl extends AbstractJpaDao<EmailVerificationToken, Long> implements EmailVerificationTokenDao {
    @PersistenceContext(unitName = "helpdeskPU") private EntityManager em;
    @Override protected EntityManager em() { return em; }
    @Override protected Class<EmailVerificationToken> getEntityClass() { return EmailVerificationToken.class; }

    @Override
    public Optional<EmailVerificationToken> findByToken(String token) {
        try {
            return Optional.of(em.createQuery(
                    "SELECT t FROM EmailVerificationToken t WHERE t.token = :tok", EmailVerificationToken.class)
                    .setParameter("tok", token).getSingleResult());
        } catch (NoResultException e) {
            return Optional.empty();
        }
    }
}
