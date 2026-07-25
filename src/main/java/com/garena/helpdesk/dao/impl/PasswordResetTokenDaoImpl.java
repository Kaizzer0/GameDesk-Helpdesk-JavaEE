package com.garena.helpdesk.dao.impl;

import com.garena.helpdesk.dao.PasswordResetTokenDao;
import com.garena.helpdesk.entity.PasswordResetToken;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;

@Stateless
public class PasswordResetTokenDaoImpl extends AbstractJpaDao<PasswordResetToken, Long> implements PasswordResetTokenDao {
    @PersistenceContext(unitName = "helpdeskPU") private EntityManager em;
    @Override protected EntityManager em() { return em; }
    @Override protected Class<PasswordResetToken> getEntityClass() { return PasswordResetToken.class; }

    @Override
    public Optional<PasswordResetToken> findByToken(String token) {
        try {
            return Optional.of(em.createQuery(
                    "SELECT t FROM PasswordResetToken t WHERE t.token = :tok", PasswordResetToken.class)
                    .setParameter("tok", token).getSingleResult());
        } catch (NoResultException e) {
            return Optional.empty();
        }
    }

    @Override
    public Optional<PasswordResetToken> findLatestValidByUserAndOtp(Long userId, String otpCode) {
        List<PasswordResetToken> results = em.createQuery(
                "SELECT t FROM PasswordResetToken t WHERE t.user.id = :uid AND t.otpCode = :otp " +
                "AND t.usedAt IS NULL AND t.expiresAt > :now ORDER BY t.createdAt DESC", PasswordResetToken.class)
                .setParameter("uid", userId)
                .setParameter("otp", otpCode)
                .setParameter("now", LocalDateTime.now())
                .setMaxResults(1)
                .getResultList();
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }
}
