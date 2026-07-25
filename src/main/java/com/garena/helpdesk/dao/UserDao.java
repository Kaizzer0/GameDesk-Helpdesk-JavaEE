package com.garena.helpdesk.dao;

import com.garena.helpdesk.entity.Role;
import com.garena.helpdesk.entity.User;
import java.util.List;
import java.util.Optional;

public interface UserDao extends BaseDao<User, Long> {
    Optional<User> findByEmail(String email);
    List<User> findByRole(Role role);
 /** Danh sach Staff sap xep theo workload tang dan - dung cho can bang tai. */
    List<User> findStaffOrderByWorkloadAsc();
}
