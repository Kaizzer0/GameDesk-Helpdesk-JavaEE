package com.garena.helpdesk.dao;

import com.garena.helpdesk.entity.EmailVerificationToken;
import java.util.Optional;

public interface EmailVerificationTokenDao extends BaseDao<EmailVerificationToken, Long> {
    Optional<EmailVerificationToken> findByToken(String token);
}
