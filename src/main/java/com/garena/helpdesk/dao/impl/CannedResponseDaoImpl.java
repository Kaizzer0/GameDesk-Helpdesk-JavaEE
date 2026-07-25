package com.garena.helpdesk.dao.impl;

import com.garena.helpdesk.dao.CannedResponseDao;
import com.garena.helpdesk.entity.CannedResponse;
import java.util.List;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@Stateless
public class CannedResponseDaoImpl extends AbstractJpaDao<CannedResponse, Long> implements CannedResponseDao {
    @PersistenceContext(unitName = "helpdeskPU") private EntityManager em;
    @Override protected EntityManager em() { return em; }
    @Override protected Class<CannedResponse> getEntityClass() { return CannedResponse.class; }

    @Override
    public List<CannedResponse> search(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return em.createQuery("SELECT c FROM CannedResponse c ORDER BY c.title", CannedResponse.class).getResultList();
        }
        return em.createQuery(
                "SELECT c FROM CannedResponse c WHERE LOWER(c.title) LIKE :kw OR LOWER(c.bodyTemplate) LIKE :kw ORDER BY c.title",
                CannedResponse.class)
                .setParameter("kw", "%" + keyword.toLowerCase() + "%")
                .getResultList();
    }
}
