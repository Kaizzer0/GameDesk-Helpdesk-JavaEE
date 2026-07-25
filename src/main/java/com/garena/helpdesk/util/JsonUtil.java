package com.garena.helpdesk.util;

import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;
import jakarta.json.bind.JsonbConfig;

/**
 * Wrapper cho JSON-B (Yasson) - co san trong Java EE 8 / GlassFish 5, khong can them thu vien
 * ngoai nhu Gson/Jackson. Dung chung cho toan bo Servlet khi doc/ghi JSON.
 */
public final class JsonUtil {

    private static final Jsonb JSONB = JsonbBuilder.create(
            new JsonbConfig().withFormatting(false).withNullValues(true));

    private JsonUtil() {}

    public static String toJson(Object obj) {
        return JSONB.toJson(obj);
    }

    public static <T> T fromJson(String json, Class<T> type) {
        return JSONB.fromJson(json, type);
    }
}
