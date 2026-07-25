package com.garena.helpdesk.dao.impl;

import com.garena.helpdesk.dao.UserDao;
import com.garena.helpdesk.entity.Role;
import com.garena.helpdesk.entity.User;
import java.util.List;
import java.util.Optional;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;

@Stateless
public class UserDaoImpl extends AbstractJpaDao<User, Long> implements UserDao {

    @PersistenceContext(unitName = "helpdeskPU")
    private EntityManager em;

    @Override protected EntityManager em() { return em; }
    @Override protected Class<User> getEntityClass() { return User.class; }

    @Override
    public Optional<User> findByEmail(String email) {
        try {
            User u = em.createQuery("SELECT u FROM User u WHERE u.email = :email", User.class)
                    .setParameter("email", email)
                    .getSingleResult();
            return Optional.of(u);
        } catch (NoResultException e) {
            return Optional.empty();
        }
    }

    @Override
    public List<User> findByRole(Role role) {
        return em.createQuery("SELECT u FROM User u WHERE u.role = :role ORDER BY u.fullName", User.class)
                .setParameter("role", role)
                .getResultList();
    }

    @Override
    public List<User> findStaffOrderByWorkloadAsc() {
        return em.createQuery(
                "SELECT u FROM User u WHERE u.role = :role AND u.status = com.garena.helpdesk.entity.UserStatus.ACTIVE " +
                "ORDER BY u.currentWorkload ASC", User.class)
                .setParameter("role", Role.STAFF)
                .getResultList();
    }
}
