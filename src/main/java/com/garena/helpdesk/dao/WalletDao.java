package com.garena.helpdesk.dao;

import com.garena.helpdesk.entity.Wallet;
import java.util.Optional;

public interface WalletDao extends BaseDao<Wallet, Long> {
    Optional<Wallet> findByUserId(Long userId);
}
