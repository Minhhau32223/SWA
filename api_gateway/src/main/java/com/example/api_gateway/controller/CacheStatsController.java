package com.example.api_gateway.controller;

import com.github.benmanes.caffeine.cache.stats.CacheStats;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.CacheManager;
import org.springframework.cache.caffeine.CaffeineCache;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/actuator/cache")
@RequiredArgsConstructor
public class CacheStatsController {

    private final CacheManager cacheManager;

    @GetMapping("/stats")
    public Map<String, Object> getCacheStats() {
        Map<String, Object> result = new HashMap<>();

        CaffeineCache cache = (CaffeineCache) cacheManager.getCache("gatewayCache");
        if (cache != null) {
            CacheStats stats = cache.getNativeCache().stats();

            Map<String, Object> statsMap = new HashMap<>();
            statsMap.put("hitCount", stats.hitCount());
            statsMap.put("missCount", stats.missCount());
            statsMap.put("hitRate", String.format("%.2f%%", stats.hitRate() * 100));
            statsMap.put("missRate", String.format("%.2f%%", stats.missRate() * 100));
            statsMap.put("evictionCount", stats.evictionCount());
            statsMap.put("cacheSize", cache.getNativeCache().estimatedSize());
            statsMap.put("totalLoadTime", stats.totalLoadTime());
            statsMap.put("averageLoadPenalty", stats.averageLoadPenalty());

            result.put("statistics", statsMap);
            result.put("cacheName", "gatewayCache");
        } else {
            result.put("error", "Cache not found");
        }

        return result;
    }

    @GetMapping("/keys")
    public Map<String, Object> getCacheKeys() {
        Map<String, Object> result = new HashMap<>();

        CaffeineCache cache = (CaffeineCache) cacheManager.getCache("gatewayCache");
        if (cache != null) {
            Set<Object> keys = cache.getNativeCache().asMap().keySet();
            result.put("keys", keys);
            result.put("count", keys.size());
        } else {
            result.put("error", "Cache not found");
        }

        return result;
    }

    @GetMapping("/entries")
    public Map<String, Object> getCacheEntries() {
        Map<String, Object> result = new HashMap<>();

        CaffeineCache cache = (CaffeineCache) cacheManager.getCache("gatewayCache");
        if (cache != null) {
            Map<String, String> entries = cache.getNativeCache().asMap().entrySet().stream()
                    .collect(Collectors.toMap(
                            e -> e.getKey().toString(),
                            e -> {
                                String value = e.getValue().toString();
                                return value.length() > 100 ? value.substring(0, 100) + "..." : value;
                            }
                    ));
            result.put("entries", entries);
            result.put("count", entries.size());
        } else {
            result.put("error", "Cache not found");
        }

        return result;
    }

    @DeleteMapping("/clear")
    public Map<String, String> clearCache() {
        CaffeineCache cache = (CaffeineCache) cacheManager.getCache("gatewayCache");
        if (cache != null) {
            cache.clear();
            return Map.of("message", "Cache cleared successfully");
        }
        return Map.of("error", "Cache not found");
    }
}