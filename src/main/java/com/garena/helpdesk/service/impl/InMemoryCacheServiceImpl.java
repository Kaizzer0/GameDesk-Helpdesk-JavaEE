package com.garena.helpdesk.service.impl;

import com.garena.helpdesk.service.CacheService;
import java.util.concurrent.ConcurrentHashMap;
import jakarta.ejb.Singleton;

/**
 * Trien khai cache mac dinh cho do an - dung ConcurrentHashMap trong bo nho, KHONG can cai them
 * Redis server. Neu nhom muon lam diem cong voi Redis that (Duc da quen thuoc TTL Redis),
 * chi can viet RedisCacheServiceImpl implements CacheService roi doi @Inject sang no,
 * phan con lai cua he thong khong doi gi ca vi da lap trinh theo interface.
 */
@Singleton
public class InMemoryCacheServiceImpl implements CacheService {

    private static class Entry {
        final Object value;
        final long expiresAtMillis;
        Entry(Object value, long expiresAtMillis) { this.value = value; this.expiresAtMillis = expiresAtMillis; }
    }

    private final ConcurrentHashMap<String, Entry> store = new ConcurrentHashMap<>();

    @Override
    public void put(String key, Object value, int ttlSeconds) {
        store.put(key, new Entry(value, System.currentTimeMillis() + ttlSeconds * 1000L));
    }

    @Override
    public Object get(String key) {
        Entry e = store.get(key);
        if (e == null) return null;
        if (System.currentTimeMillis() > e.expiresAtMillis) {
            store.remove(key);
            return null;
        }
        return e.value;
    }

    @Override
    public void evict(String key) {
        store.remove(key);
    }
}
