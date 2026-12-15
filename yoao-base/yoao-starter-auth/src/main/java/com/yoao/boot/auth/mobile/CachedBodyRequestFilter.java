package com.yoao.boot.auth.mobile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.util.StreamUtils;
import org.springframework.web.filter.OncePerRequestFilter;

public class CachedBodyRequestFilter extends OncePerRequestFilter {

    public static final String CACHED_BODY_ATTRIBUTE = "CACHED_REQUEST_BODY";

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        if (!shouldCache(request)) {
            filterChain.doFilter(request, response);
            return;
        }
        byte[] body = StreamUtils.copyToByteArray(request.getInputStream());
        request.setAttribute(CACHED_BODY_ATTRIBUTE, new String(body, StandardCharsets.UTF_8));
        filterChain.doFilter(new CachedBodyHttpServletRequest(request, body), response);
    }

    private boolean shouldCache(HttpServletRequest request) {
        String method = request.getMethod();
        if (!"POST".equalsIgnoreCase(method)
            && !"PUT".equalsIgnoreCase(method)
            && !"PATCH".equalsIgnoreCase(method)
            && !"DELETE".equalsIgnoreCase(method)) {
            return false;
        }
        String contentType = request.getContentType();
        return contentType != null && contentType.toLowerCase().contains("application/json");
    }
}
