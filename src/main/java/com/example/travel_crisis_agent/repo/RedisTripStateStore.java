package com.example.travel_crisis_agent.repo;

import com.example.travel_crisis_agent.dto.TripState;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.time.Duration;
import java.util.Optional;

@RequiredArgsConstructor
@Component
public class RedisTripStateStore {
    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    @Value("${app.redis.trip-key-prefix}")
    private String keyPrefix;

    @Value("${app.redis.trip-ttl-hours}")
    private long ttlHours;

    public void save(TripState state) {
        try {
            String json = objectMapper.writeValueAsString(state);
            redisTemplate.opsForValue().set(keyPrefix + state.tripId(), json, Duration.ofHours(ttlHours));
        } catch (Exception e) {
            throw new RuntimeException("Failed to save TripState to Redis", e);
        }
    }

    public Optional<TripState> findById(String tripId) {
        try {
            String json = redisTemplate.opsForValue().get(keyPrefix + tripId);
            if (json == null) {
                return Optional.empty();
            }
            return Optional.of(objectMapper.readValue(json, TripState.class));
        } catch (Exception e) {
            throw new RuntimeException("Failed to read TripState from Redis", e);
        }
    }

    public void delete(String tripId) {
        redisTemplate.delete(keyPrefix + tripId);
    }
}
