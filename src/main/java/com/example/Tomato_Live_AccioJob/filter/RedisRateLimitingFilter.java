package com.example.Tomato_Live_AccioJob.filter;

import java.io.IOException;
import java.time.Duration;

import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class RedisRateLimitingFilter extends OncePerRequestFilter {
    private final StringRedisTemplate redis;
    private final int limit;
    private final Duration window;

    public RedisRateLimitingFilter(StringRedisTemplate redis,
                                   @org.springframework.beans.factory.annotation.Value("${app.rate-limit.requests:100}") int limit,
                                   @org.springframework.beans.factory.annotation.Value("${app.rate-limit.window-seconds:60}") long windowSeconds) {
        this.redis = redis;
        this.limit = limit;
        this.window = Duration.ofSeconds(windowSeconds);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return path.startsWith("/actuator/health")
                || path.startsWith("/actuator/info");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String clientId = request.getRemoteAddr();
        String bucket = "rate-limit:" + clientId + ":" + request.getRequestURI()
                + ":" + (System.currentTimeMillis() / window.toMillis());

        try {
            Long count = redis.opsForValue().increment(bucket);
            if (count != null && count == 1L) {
                redis.expire(bucket, window);
            }
            if (count != null && count > limit) {
                response.setStatus(429);
                response.setContentType("application/json");
                response.getWriter().write("{\"error\":\"Too many requests\"}");
                return;
            }
        } catch (RedisConnectionFailureException ex) {
            response.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
            response.setContentType("application/json");
            response.getWriter().write("{\"error\":\"Rate limiting service unavailable\"}");
            return;
        }

        filterChain.doFilter(request, response);
    }
}
