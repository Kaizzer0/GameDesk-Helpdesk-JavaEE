package com.garena.helpdesk.dao.impl;

import com.garena.helpdesk.dao.FaqArticleDao;
import com.garena.helpdesk.entity.FaqArticle;
import java.util.List;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;

@Stateless
public class FaqArticleDaoImpl extends AbstractJpaDao<FaqArticle, Long> implements FaqArticleDao {
    @PersistenceContext(unitName = "helpdeskPU") private EntityManager em;
    @Override protected EntityManager em() { return em; }
    @Override protected Class<FaqArticle> getEntityClass() { return FaqArticle.class; }

    @Override
    public List<FaqArticle> search(String keyword, String category) {
        StringBuilder jpql = new StringBuilder("SELECT f FROM FaqArticle f WHERE 1=1");
        if (category != null && !category.equalsIgnoreCase("all")) jpql.append(" AND f.category = :cat");
        if (keyword != null && !keyword.isBlank()) jpql.append(" AND (LOWER(f.question) LIKE :kw OR LOWER(f.answer) LIKE :kw)");
        jpql.append(" ORDER BY f.viewCount DESC");
        TypedQuery<FaqArticle> q = em.createQuery(jpql.toString(), FaqArticle.class);
        if (category != null && !category.equalsIgnoreCase("all")) q.setParameter("cat", category);
        if (keyword != null && !keyword.isBlank()) q.setParameter("kw", "%" + keyword.toLowerCase() + "%");
        return q.getResultList();
    }

    @Override
    public void incrementViewCount(Long id) {
        em.createQuery("UPDATE FaqArticle f SET f.viewCount = f.viewCount + 1 WHERE f.id = :id")
                .setParameter("id", id).executeUpdate();
    }
}
