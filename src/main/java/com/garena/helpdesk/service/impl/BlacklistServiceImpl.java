package com.garena.helpdesk.service.impl;

import com.garena.helpdesk.dao.BlacklistDao;
import com.garena.helpdesk.dto.BlacklistDTO;
import com.garena.helpdesk.entity.Blacklist;
import com.garena.helpdesk.entity.BlacklistType;
import com.garena.helpdesk.entity.User;
import com.garena.helpdesk.mapper.BlacklistMapper;
import com.garena.helpdesk.service.BlacklistService;
import com.garena.helpdesk.service.CacheService;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

/** (quan ly danh sach) + (kiem tra khi loc ticket dau vao). Tach 2 trach nhiem trong cung 1 service
 *  nhung expose 2 method rieng biet (add/remove CRUD vs isBlacklisted read-only) de giu Single Responsibility
 * o muc phuong thuc, dung nhu tai lieu goc yeu cau tach . */
@Stateless
public class BlacklistServiceImpl implements BlacklistService {

    @EJB private BlacklistDao blacklistDao;
    @EJB private CacheService cacheService;

    @PersistenceContext(unitName = "helpdeskPU")
    private EntityManager em;

    private static final int CACHE_TTL_SECONDS = 3600; // 1 gio, khop voi tai lieu goc

    @Override
    public List<BlacklistDTO> listAll() {
        return blacklistDao.findAll().stream().map(BlacklistMapper::toDto).collect(Collectors.toList());
    }

    @Override
    public BlacklistDTO add(String identifier, String type, String reason, LocalDateTime expiresAt, Long createdByUserId) {
        User creator = em.getReference(User.class, createdByUserId);
        Blacklist b = blacklistDao.save(Blacklist.builder()
                .identifier(identifier).type(BlacklistType.valueOf(type))
                .reason(reason).expiresAt(expiresAt).createdBy(creator).build());
        cacheService.evict("blacklist:" + identifier);
        return BlacklistMapper.toDto(b);
    }

    @Override
    public void remove(Long id) {
        blacklistDao.findById(id).ifPresent(b -> {
            blacklistDao.delete(b);
            cacheService.evict("blacklist:" + b.getIdentifier());
        });
    }

    @Override
    public boolean isBlacklisted(String identifier) {
        String cacheKey = "blacklist:" + identifier;
        Object cached = cacheService.get(cacheKey);
        if (cached != null) return (Boolean) cached;

        boolean result = !blacklistDao.findActiveMatches(identifier).isEmpty();
        cacheService.put(cacheKey, result, CACHE_TTL_SECONDS);
        return result;
    }
}
