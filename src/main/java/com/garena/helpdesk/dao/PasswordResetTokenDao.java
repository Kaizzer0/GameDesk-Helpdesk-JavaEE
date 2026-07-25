package com.garena.helpdesk.dao;

import com.garena.helpdesk.entity.PasswordResetToken;
import java.util.Optional;

public interface PasswordResetTokenDao extends BaseDao<PasswordResetToken, Long> {
    Optional<PasswordResetToken> findByToken(String token);
    Optional<PasswordResetToken> findLatestValidByUserAndOtp(Long userId, String otpCode);
}
