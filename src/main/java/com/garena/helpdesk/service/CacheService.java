package com.garena.helpdesk.service;

/**
 * Interface truu tuong cho cache - cho phep doi InMemoryCacheServiceImpl sang Redis sau nay
 * ma khong sua tang Service goi no ( Dashboard, Blacklist lookup).
 */
public interface CacheService {
    void put(String key, Object value, int ttlSeconds);
    Object get(String key);
    void evict(String key);
}
