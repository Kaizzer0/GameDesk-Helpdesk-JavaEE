package com.garena.helpdesk.dao;

import java.io.Serializable;
import java.util.List;
import java.util.Optional;

/**
 * DAO generic dung chung cho moi Entity - tranh lap lai CRUD boilerplate cho 20 bang.
 * Cac DAO co truy van nghiep vu rieng se extend interface nay va bo sung method.
 */
public interface BaseDao<T, ID extends Serializable> {

    Optional<T> findById(ID id);

    List<T> findAll();

    T save(T entity);

    T update(T entity);

    void delete(T entity);

    void deleteById(ID id);

    long count();
}
