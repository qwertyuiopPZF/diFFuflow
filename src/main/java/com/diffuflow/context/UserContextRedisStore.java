package com.diffuflow.context;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Duration;
import java.util.Optional;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

@Component
public class UserContextRedisStore {

    private static final String PREFIX = "diffuflow:ctx:";
    private static final Duration TTL = Duration.ofHours(24);

    private final StringRedisTemplate redis;
    private final ObjectMapper objectMapper;

    public UserContextRedisStore(StringRedisTemplate redis, ObjectMapper objectMapper) {
        this.redis = redis;
        this.objectMapper = objectMapper;
    }

    public void save(String taskId, UserContext ctx) {
        try {
            redis.opsForValue().set(key(taskId), objectMapper.writeValueAsString(ctx), TTL);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("serialize UserContext", e);
        }
    }

    public Optional<UserContext> load(String taskId) {
        String json = redis.opsForValue().get(key(taskId));
        if (json == null) {
            return Optional.empty();
        }
        try {
            return Optional.of(objectMapper.readValue(json, UserContext.class));
        } catch (JsonProcessingException e) {
            return Optional.empty();
        }
    }

    public void delete(String taskId) {
        redis.delete(key(taskId));
    }

    private static String key(String taskId) {
        return PREFIX + taskId;
    }
}
