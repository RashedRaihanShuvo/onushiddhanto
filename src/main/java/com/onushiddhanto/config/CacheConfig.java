package com.onushiddhanto.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCache;
import org.springframework.cache.support.SimpleCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Configuration
@EnableCaching
public class CacheConfig {

    @Bean
    public CacheManager cacheManager() {
        SimpleCacheManager manager = new SimpleCacheManager();
        manager.setCaches(List.of(
                buildCache("dashboard",           5),
                buildCache("dashboard-stats",     5),
                buildCache("improvement-graph",  10),
                buildCache("weak-topics",        10),
                buildCache("leaderboard",        10),
                buildCache("category-leaderboard", 10),
                buildCache("my-rank",             2),
                buildCache("public-profile",     10)
        ));
        return manager;
    }

    private CaffeineCache buildCache(String name, int ttlMinutes) {
        return new CaffeineCache(name, Caffeine.newBuilder()
                .maximumSize(500)
                .expireAfterWrite(ttlMinutes, TimeUnit.MINUTES)
                .build());
    }
}
