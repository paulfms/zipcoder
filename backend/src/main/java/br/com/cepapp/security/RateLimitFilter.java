package br.com.cepapp.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

/** Fixed windows are local to one process; do not trust forwarded IP headers. */
@Component
public class RateLimitFilter extends OncePerRequestFilter {
    private static final long WINDOW_MS = 60_000;
    private static final int MAX_KEYS = 10_000;
    private final Map<String, Window> windows = new HashMap<>();
    private final ObjectMapper mapper;
    private record Window(long start, int count) {}
    public RateLimitFilter(ObjectMapper mapper) { this.mapper = mapper; }

    private synchronized boolean allow(String key, int limit, long now) {
        windows.entrySet().removeIf(e -> now - e.getValue().start() >= WINDOW_MS);
        Window current = windows.get(key);
        if (current == null) {
            if (windows.size() >= MAX_KEYS) return false;
            windows.put(key, new Window(now, 1));
            return true;
        }
        if (current.count() >= limit) return false;
        windows.put(key, new Window(current.start(), current.count() + 1));
        return true;
    }

    @Override protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain) throws ServletException, IOException {
        String path = request.getRequestURI();
        boolean auth = "POST".equals(request.getMethod()) && (path.equals("/api/auth/login") || path.equals("/api/auth/register"));
        boolean cep = ("GET".equals(request.getMethod()) && path.startsWith("/api/cep/"))
            || ("POST".equals(request.getMethod()) && path.equals("/api/addresses"))
            || ("PUT".equals(request.getMethod()) && path.matches("/api/addresses/[0-9]+"));
        if ((auth || cep) && !allow(request.getRemoteAddr() + ":" + (auth ? path : "/api/cep"), auth ? 20 : 60, System.currentTimeMillis())) {
            response.setStatus(429);
            response.setHeader("Retry-After", "60");
            response.setContentType("application/json;charset=UTF-8");
            mapper.writeValue(response.getWriter(), Map.of("timestamp", Instant.now().toString(), "status", 429, "message", "Muitas requisições. Tente novamente mais tarde."));
            return;
        }
        chain.doFilter(request, response);
    }
}
