package com.hmdp.utils;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;
import java.util.function.Function;

@Slf4j
@Component
public class CacheClient {

    private final StringRedisTemplate stringRedisTemplate;

    /** Caffeine本地缓存，10分钟过期，最大1000条 */
    private final Cache<String, String> localCache = Caffeine.newBuilder()
            .maximumSize(1000)
            .expireAfterWrite(10, TimeUnit.MINUTES)
            .build();

    public CacheClient(StringRedisTemplate stringRedisTemplate) {
        this.stringRedisTemplate = stringRedisTemplate;
    }

    /**
     * 二级缓存查询：Caffeine → Redis → DB
     */
    public <R> R queryWithCache(
            String key, Class<R> type, Long redisTtl, TimeUnit unit,
            Function<String, R> dbFallback) {

        // 1. 查Caffeine本地缓存
        String localValue = localCache.getIfPresent(key);
        if (StrUtil.isNotBlank(localValue)) {
            return JSONUtil.toBean(localValue, type);
        }

        // 2. 查Redis
        String redisValue = stringRedisTemplate.opsForValue().get(key);
        if (StrUtil.isNotBlank(redisValue)) {
            localCache.put(key, redisValue);
            return JSONUtil.toBean(redisValue, type);
        }

        // 3. 查DB
        R result = dbFallback.apply(key);
        if (result == null) {
            return null;
        }

        // 4. 写入Redis和Caffeine
        String json = JSONUtil.toJsonStr(result);
        stringRedisTemplate.opsForValue().set(key, json, redisTtl, unit);
        localCache.put(key, json);

        return result;
    }

    /**
     * 写入时清除两级缓存
     */
    public void evict(String key) {
        localCache.invalidate(key);
        stringRedisTemplate.delete(key);
    }
}