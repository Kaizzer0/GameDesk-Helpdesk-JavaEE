package com.garena.helpdesk.dao;

import java.util.List;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

/**
 * DAO dung chung cho cac Entity CHI can CRUD co ban, khong co truy van nghiep vu rieng
 * (Game, TicketCategory, TicketAttachment, Purchase, WalletTransaction, IncidentTicket).
 * Muc dich: tranh sinh them 6 cap interface/impl chi de goi lai CRUD giong het nhau.
 * Neu sau nay 1 entity can truy van rieng, tach no ra thanh DAO chuyen bien nhu cac vi du o tren.
 */
@Stateless
public class GenericJpaDao {

    @PersistenceContext(unitName = "helpdeskPU")
    private EntityManager em;

    public <T> T find(Class<T> type, Object id) {
        return em.find(type, id);
    }

    public <T> List<T> findAll(Class<T> type) {
        return em.createQuery("SELECT e FROM " + type.getSimpleName() + " e", type).getResultList();
    }

    public <T> T save(T entity) {
        em.persist(entity);
        return entity;
    }

    public <T> T update(T entity) {
        return em.merge(entity);
    }

    public void delete(Object entity) {
        em.remove(em.contains(entity) ? entity : em.merge(entity));
    }
}
