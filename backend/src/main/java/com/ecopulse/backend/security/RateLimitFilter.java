package com.ecopulse.backend.security;

import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class RateLimitFilter extends OncePerRequestFilter {

    private static class Window { long start; int count; }
    private final Map<String, Window> map = new ConcurrentHashMap<>();
    private final int LIMIT = 120; // requests per minute per IP

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String ip = request.getRemoteAddr();
        Window w = map.computeIfAbsent(ip, k -> { Window x = new Window(); x.start = Instant.now().getEpochSecond(); x.count = 0; return x; });
        long now = Instant.now().getEpochSecond();
        if (now - w.start >= 60) { w.start = now; w.count = 0; }
        w.count++;
        if (w.count > LIMIT) {
            response.setStatus(429);
            response.getWriter().write("rate limit exceeded");
            return;
        }
        filterChain.doFilter(request, response);
    }
}
