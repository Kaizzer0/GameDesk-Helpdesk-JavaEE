package com.garena.helpdesk.dao.impl;

import com.garena.helpdesk.dao.BaseDao;
import java.io.Serializable;
import java.util.List;
import java.util.Optional;
import jakarta.persistence.EntityManager;

/**
 * Trien khai JPA dung chung. Moi DAO cu the ke thua lop nay va chi can khai bao
 * getEntityClass() + cac method truy van rieng (neu co).
 */
public abstract class AbstractJpaDao<T, ID extends Serializable> implements BaseDao<T, ID> {

    protected abstract EntityManager em();

    protected abstract Class<T> getEntityClass();

    @Override
    public Optional<T> findById(ID id) {
        return Optional.ofNullable(em().find(getEntityClass(), id));
    }

    @Override
    public List<T> findAll() {
        String jpql = "SELECT e FROM " + getEntityClass().getSimpleName() + " e";
        return em().createQuery(jpql, getEntityClass()).getResultList();
    }

    @Override
    public T save(T entity) {
        em().persist(entity);
        // QA fix: cac entity dung GenerationType.IDENTITY (Ticket, Notification, TicketMessage...)
        // CAN co ID ngay sau persist() de code goi tiep (vi du TicketServiceImpl.createTicket() dung
        // ticket.getId() de gui JMS / goi getDetail()). flush() ep EclipseLink thuc thi INSERT ngay,
        // thay vi de provider tu quyet dinh thoi diem - tranh loi "null PK" xuat hien ngau nhien tuy
        // theo driver/connection pool cua tung moi truong.
        em().flush();
        return entity;
    }

    @Override
    public T update(T entity) {
        return em().merge(entity);
    }

    @Override
    public void delete(T entity) {
        em().remove(em().contains(entity) ? entity : em().merge(entity));
    }

    @Override
    public void deleteById(ID id) {
        findById(id).ifPresent(this::delete);
    }

    @Override
    public long count() {
        String jpql = "SELECT COUNT(e) FROM " + getEntityClass().getSimpleName() + " e";
        return em().createQuery(jpql, Long.class).getSingleResult();
    }
}
