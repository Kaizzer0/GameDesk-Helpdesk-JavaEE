package com.garena.helpdesk.dao.impl;

import com.garena.helpdesk.dao.SlaConfigDao;
import com.garena.helpdesk.entity.Priority;
import com.garena.helpdesk.entity.SlaConfig;
import java.util.List;
import java.util.Optional;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;

@Stateless
public class SlaConfigDaoImpl extends AbstractJpaDao<SlaConfig, Long> implements SlaConfigDao {
    @PersistenceContext(unitName = "helpdeskPU") private EntityManager em;
    @Override protected EntityManager em() { return em; }
    @Override protected Class<SlaConfig> getEntityClass() { return SlaConfig.class; }

    @Override
    public Optional<SlaConfig> findByPriority(Priority priority) {
        try {
            return Optional.of(em.createQuery("SELECT s FROM SlaConfig s WHERE s.priority = :p", SlaConfig.class)
                    .setParameter("p", priority).getSingleResult());
        } catch (NoResultException e) {
            return Optional.empty();
        }
    }

    @Override
    public List<SlaConfig> findAllOrdered() {
        return em.createQuery("SELECT s FROM SlaConfig s ORDER BY s.priority", SlaConfig.class).getResultList();
    }
}
