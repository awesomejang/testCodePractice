package com.liar.mca.service;

import com.liar.mca.exception.RestServerErrorException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class RedisService {
    private final RedisTemplate<String, Object> redisTemplate;
    private final StringRedisTemplate stringRedisTemplate;

    public String createKey(String prefix, String... parts) {
        return prefix + ":" + String.join(":", parts);
    }

    public void set(String key, Object value, Duration ttl) {
        try {
            redisTemplate.opsForValue().set(key, value, ttl);
            log.debug("set redis key [{}] value [{}]", key, value);
        } catch (Exception e) {
            log.error("Failed to set value - key: {}", key, e);
            throw new RestServerErrorException("Failed to set value - key: " + key, e);
        }
    }

    public void setString(String key, String value, Duration ttl) {
        try {
            stringRedisTemplate.opsForValue().set(key, value, ttl);
            log.debug("set redis key [{}] value [{}]", key, value);
        } catch (Exception e) {
            log.error("Failed to set value - key: {}", key, e);
            throw new RestServerErrorException("Failed to set value - key: " + key, e);
        }
    }

    public void set(String key, Object value) {
        try {
            redisTemplate.opsForValue().set(key, value);
            log.debug("Redis SET - key: {}", key);
        } catch (Exception e) {
            log.error("Failed to set value - key: {}", key, e);
            throw new RestServerErrorException("Redis operation failed", e);
        }
    }

    @SuppressWarnings("unchecked")
    public <T> T get(String key, Class<T> type) {
        try {
            Object value = redisTemplate.opsForValue().get(key);
            if (type.isInstance(value)) {
                log.debug("Redis GET - key: {} [HIT]", key);
                return (T) value;
            }
            log.debug("Redis GET - key: {} [MISS]", key);
            return null;
        } catch (Exception e) {
            log.error("Failed to set value - key: {}", key, e);
            return null;
        }
    }

    public String getString(String key) {
        try {
            return stringRedisTemplate.opsForValue().get(key);
        } catch (Exception e) {
            log.error("Failed to get string value - key: {}", key, e);
            return null;
        }
    }

    public boolean exists(String key) {
        try {
            Boolean result = redisTemplate.hasKey(key);
            return result != null && result;
        } catch (Exception e) {
            log.error("Failed to check existence - key: {}", key, e);
            return false;
        }
    }

    public boolean delete(String key) {
        try {
            Boolean result = redisTemplate.delete(key);
            log.debug("Redis DELETE - key: {}, result: {}", key, result);
            return result;
        } catch (Exception e) {
            log.error("Failed to delete - key: {}", key, e);
            return false;
        }
    }

    public boolean expire(String key, Duration ttl) {
        try {
            Boolean result = redisTemplate.expire(key, ttl);
            log.debug("Redis EXPIRE - key: {}, ttl: {}", key, ttl);
            return result != null && result;
        } catch (Exception e) {
            log.error("Failed to set expiration - key: {}", key, e);
            return false;
        }
    }

    public Long getTtl(String key) {
        try {
            return redisTemplate.getExpire(key, TimeUnit.SECONDS);
        } catch (Exception e) {
            log.error("Failed to get TTL - key: {}", key, e);
            return -2L;  // -2: 키가 존재하지 않음
        }
    }
}
