package ru.student.variant30.playverse.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import ru.student.variant30.playverse.exception.AppException;

import java.io.IOException;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;


@Component
public class RateLimiterFilter extends OncePerRequestFilter {
    private static final int MAX_REQUESTS_PER_MINUTE = 120;
    private final Map<String, Deque<Instant>> requests = new ConcurrentHashMap<>();

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String ip = request.getRemoteAddr();
        if (ip == null) ip = "unknown";
        Instant now = Instant.now();
        Deque<Instant> times = requests.computeIfAbsent(ip, k -> new ArrayDeque<>());
        long minuteAgo = now.minusSeconds(60).toEpochMilli();
        while (!times.isEmpty() && times.peekFirst().toEpochMilli() < minuteAgo) {
            times.pollFirst();
        }
        if (times.size() >= MAX_REQUESTS_PER_MINUTE) {
            response.setStatus(AppException.ErrorCode.TOO_MANY_REQUESTS.httpStatus().value());
            response.setContentType("application/json; charset=UTF-8");
            response.getWriter().write("""
                {
                  "error": {
                    "code": "TOO_MANY_REQUESTS",
                    "message": "Превышен лимит запросов",
                    "details": []
                  }
                }
                """);
            return;
        }
        times.addLast(now);
        chain.doFilter(request, response);
    }
}
