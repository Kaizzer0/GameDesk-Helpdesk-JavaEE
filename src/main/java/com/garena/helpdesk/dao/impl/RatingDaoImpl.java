package com.garena.helpdesk.dao.impl;

import com.garena.helpdesk.dao.RatingDao;
import com.garena.helpdesk.entity.Rating;
import java.util.Optional;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;

@Stateless
public class RatingDaoImpl extends AbstractJpaDao<Rating, Long> implements RatingDao {
    @PersistenceContext(unitName = "helpdeskPU") private EntityManager em;
    @Override protected EntityManager em() { return em; }
    @Override protected Class<Rating> getEntityClass() { return Rating.class; }

    @Override
    public Optional<Rating> findByTicket(Long ticketId) {
        try {
            return Optional.of(em.createQuery("SELECT r FROM Rating r WHERE r.ticket.id = :tid", Rating.class)
                    .setParameter("tid", ticketId).getSingleResult());
        } catch (NoResultException e) {
            return Optional.empty();
        }
    }

    @Override
    public Double avgScoreByStaff(Long staffId) {
        Double avg = em.createQuery("SELECT AVG(r.score) FROM Rating r WHERE r.staff.id = :sid", Double.class)
                .setParameter("sid", staffId).getSingleResult();
        return avg == null ? 0.0 : avg;
    }

    @Override
    public long countByStaff(Long staffId) {
        return em.createQuery("SELECT COUNT(r) FROM Rating r WHERE r.staff.id = :sid", Long.class)
                .setParameter("sid", staffId).getSingleResult();
    }
}
