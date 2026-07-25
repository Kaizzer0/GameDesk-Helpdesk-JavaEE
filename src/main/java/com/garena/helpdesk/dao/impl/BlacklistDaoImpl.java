package com.garena.helpdesk.dao.impl;

import com.garena.helpdesk.dao.BlacklistDao;
import com.garena.helpdesk.entity.Blacklist;
import java.time.LocalDateTime;
import java.util.List;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@Stateless
public class BlacklistDaoImpl extends AbstractJpaDao<Blacklist, Long> implements BlacklistDao {
    @PersistenceContext(unitName = "helpdeskPU") private EntityManager em;
    @Override protected EntityManager em() { return em; }
    @Override protected Class<Blacklist> getEntityClass() { return Blacklist.class; }

    @Override
    public List<Blacklist> findActiveMatches(String identifier) {
        return em.createQuery(
                "SELECT b FROM Blacklist b WHERE b.identifier = :id AND (b.expiresAt IS NULL OR b.expiresAt > :now)",
                Blacklist.class)
                .setParameter("id", identifier)
                .setParameter("now", LocalDateTime.now())
                .getResultList();
    }
}
