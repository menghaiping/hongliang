package com.yoao.boot.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.yoao.boot.auth.TokenSession;
import com.yoao.boot.auth.TokenSessionService;
import com.yoao.boot.auth.annotation.AuthSystemResolver;
import com.yoao.boot.auth.annotation.AuthSystemRule;
import com.yoao.boot.auth.annotation.AuthSystemType;
import com.yoao.boot.auth.mobile.CachedBodyRequestFilter;
import com.yoao.boot.common.ApiResponse;
import java.io.IOException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.server.RequestPath;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityCustomizer;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerExecutionChain;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;
import org.springframework.web.util.ServletRequestPathUtils;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@Slf4j
public class SecurityConfig {

    private final SecurityUserLoader securityUserLoader;
    private final TokenSessionService tokenSessionService;
    private final ObjectMapper objectMapper;
    private final RequestMappingHandlerMapping requestMappingHandlerMapping;
    private final CachedBodyRequestFilter cachedBodyRequestFilter;

    public SecurityConfig(SecurityUserLoader securityUserLoader,
                          TokenSessionService tokenSessionService,
                          ObjectMapper objectMapper,
                          RequestMappingHandlerMapping requestMappingHandlerMapping,
                          CachedBodyRequestFilter cachedBodyRequestFilter) {
        this.securityUserLoader = securityUserLoader;
        this.tokenSessionService = tokenSessionService;
        this.objectMapper = objectMapper;
        this.requestMappingHandlerMapping = requestMappingHandlerMapping;
        this.cachedBodyRequestFilter = cachedBodyRequestFilter;
    }

    @Bean
    WebSecurityCustomizer webSecurityCustomizer() {
        return web -> web.ignoring().requestMatchers(
            "/",
            "/index.html",
            "/favicon.ico",
            "/assets/**",
            "/static/**",
            "/swagger-ui/**",
            "/swagger-ui.html",
            "/v3/api-docs/**",
            "/ws/**"
        );
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http.csrf(csrf -> csrf.disable())
            .headers(headers -> headers.frameOptions(frame -> frame.disable()))
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(requests -> requests.requestMatchers(
                "/",
                "/index.html",
                "/favicon.ico",
                "/login",
                "/dashboard",
                "/profile",
                "/websocket",
                "/system/**",
                "/assets/**",
                "/static/**",
                "/api/auth/login",
                "/api/auth/sms-code/send",
                "/api/auth/login/sms-code",
                "/api/auth/login/app-secret",
                "/api/auth/password/forgot/reset",
                "/api/auth/refresh",
                "/api/auth/app-clients",
                "/error",
                "/h2-console/**",
                "/api/admin/plugins/reload",
                "/FLIEHZUamN.txt"
            ).permitAll()
            .requestMatchers(HttpMethod.GET, "/report-public/brand", "/report-public/auth-config").permitAll()
            .requestMatchers(new AuthSystemPermitAllMatcher(requestMappingHandlerMapping, tokenSessionService)).permitAll()
            .requestMatchers(HttpMethod.GET, "/actuator/health").permitAll()
            .anyRequest().authenticated())
            .exceptionHandling(exceptions -> exceptions
                .authenticationEntryPoint((request, response, ex) -> writeJson(response, HttpServletResponse.SC_UNAUTHORIZED, "请先登录"))
                .accessDeniedHandler((request, response, ex) -> writeJson(response, HttpServletResponse.SC_FORBIDDEN, "暂无权限")))
            .addFilterBefore(cachedBodyRequestFilter, UsernamePasswordAuthenticationFilter.class)
            .addFilterBefore(new RedisTokenAuthenticationFilter(securityUserLoader, tokenSessionService), UsernamePasswordAuthenticationFilter.class).build();
    }

    @Bean
    public AuthenticationManager authenticationManagerBean(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    private void writeJson(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        response.setCharacterEncoding("UTF-8");
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write(objectMapper.writeValueAsString(ApiResponse.fail(message)));
    }

    static class RedisTokenAuthenticationFilter extends OncePerRequestFilter {

        private final SecurityUserLoader securityUserLoader;
        private final TokenSessionService tokenSessionService;

        RedisTokenAuthenticationFilter(SecurityUserLoader securityUserLoader, TokenSessionService tokenSessionService) {
            this.securityUserLoader = securityUserLoader;
            this.tokenSessionService = tokenSessionService;
        }

        @Override
        protected void doFilterInternal(HttpServletRequest request,
                                        HttpServletResponse response,
                                        FilterChain filterChain) throws ServletException, IOException {
            SecurityContextHolder.clearContext();
            String token = resolveToken(request);
            if (StringUtils.hasText(token)) {
                TokenSession session = tokenSessionService.getAccessSession(token);
                if (session != null && session.getSystemType() == AuthSystemType.ADMIN) {
                    try {
                        SecurityUser securityUser = session.getPrincipalId() == null
                            ? securityUserLoader.loadUserByUsername(session.getAccount())
                            : securityUserLoader.loadUserById(session.getPrincipalId());
                        SecurityContextHolder.getContext().setAuthentication(
                            new JwtAuthenticationToken(securityUser, securityUser.getAuthorities())
                        );
                    } catch (Exception ex) {
                        SecurityContextHolder.clearContext();
                    }
                }
            }
            try {
                filterChain.doFilter(request, response);
            } finally {
                SecurityContextHolder.clearContext();
            }
        }

        private String resolveToken(HttpServletRequest request) {
            String authorization = request.getHeader("Authorization");
            if (StringUtils.hasText(authorization) && authorization.startsWith("Bearer ")) {
                return authorization.substring(7).trim();
            }
            return null;
        }
    }

    static class AuthSystemPermitAllMatcher implements RequestMatcher {

        private final RequestMappingHandlerMapping requestMappingHandlerMapping;
        private final TokenSessionService tokenSessionService;

        AuthSystemPermitAllMatcher(RequestMappingHandlerMapping requestMappingHandlerMapping,
                                    TokenSessionService tokenSessionService) {
            this.requestMappingHandlerMapping = requestMappingHandlerMapping;
            this.tokenSessionService = tokenSessionService;
        }

        @Override
        public boolean matches(HttpServletRequest request) {
            boolean parsedInMatcher = false;
            try {
                Object cachedPath = request.getAttribute(ServletRequestPathUtils.PATH_ATTRIBUTE);
                if (!(cachedPath instanceof RequestPath)) {
                    ServletRequestPathUtils.parseAndCache(request);
                    parsedInMatcher = true;
                }
                HandlerExecutionChain executionChain = requestMappingHandlerMapping.getHandler(request);
                if (executionChain == null || !(executionChain.getHandler() instanceof HandlerMethod)) {
                    return false;
                }
                HandlerMethod handlerMethod = (HandlerMethod) executionChain.getHandler();
                if (!AuthSystemResolver.hasAnnotation(handlerMethod)) {
                    return false;
                }
                AuthSystemRule rule = AuthSystemResolver.resolveRule(handlerMethod, request, tokenSessionService);
                if (!rule.isLogin()) {
                    return true;
                }
                if (!rule.supports(AuthSystemType.MOBILE)) {
                    return false;
                }
                if (!rule.supports(AuthSystemType.ADMIN)) {
                    return true;
                }
                return AuthSystemResolver.resolveTokenSystem(request, tokenSessionService) == AuthSystemType.MOBILE;
            } catch (Exception ex) {
                log.error("AuthSystemPermitAllMatcher error: {}", ex.getMessage(), ex);
                return false;
            } finally {
                if (parsedInMatcher) {
                    ServletRequestPathUtils.clearParsedRequestPath(request);
                }
            }
        }
    }
}
