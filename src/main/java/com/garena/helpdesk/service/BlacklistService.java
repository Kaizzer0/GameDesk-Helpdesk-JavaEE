package com.garena.helpdesk.service;

import com.garena.helpdesk.dto.BlacklistDTO;
import java.time.LocalDateTime;
import java.util.List;

public interface BlacklistService {
    List<BlacklistDTO> listAll();
    BlacklistDTO add(String identifier, String type, String reason, LocalDateTime expiresAt, Long createdByUserId);
    void remove(Long id);
 /** dung boi Filter de kiem tra IP/HWID/Email co bi cam khong. */
    boolean isBlacklisted(String identifier);
}
