package xyz.demorgan.userservice.config.jwt;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import xyz.demorgan.userservice.config.jwt.JwtUtil;

import java.io.IOException;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class JwtFilter extends OncePerRequestFilter {

    private final JwtUtil jwtTokenUtils;

    private static final String AUTH_HEADER = "Authorization";
    private static final String TOKEN_PREFIX = "Bearer ";

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {
        log.info("Processing JWT filter for request: {}", request.getRequestURI());

        if (request.getRequestURI().startsWith("/actuator")) {
            filterChain.doFilter(request, response);
            return;
        }

        if (isPreflightOrPublicEndpoint(request)) {
            filterChain.doFilter(request, response);
            return;
        }

        setCorsHeaders(request, response);

        String token = extractToken(request.getHeader(AUTH_HEADER));
        if (token == null) {
            log.info("No token provided, proceeding without authentication.");
            filterChain.doFilter(request, response);
            return;
        }

        try {
            if (jwtTokenUtils.validateToken(token)) {
                processTokenAuthentication(token);

                response.setHeader("USER-ID", jwtTokenUtils.getUserIdFromToken(token).toString());
                response.setHeader("USER-ROLES", String.join(",", jwtTokenUtils.getRolesFromToken(token)));
                response.setHeader("USER-NAME", jwtTokenUtils.getUsernameFromToken(token));
            } else {
                log.warn("Invalid token provided for request: {}", request.getRequestURI());
                SecurityContextHolder.clearContext();
            }
        } catch (Exception e) {
            log.warn("Token processing failed for request {}: {}", request.getRequestURI(), e.getMessage());
            SecurityContextHolder.clearContext();
        }

        filterChain.doFilter(request, response);
    }

    private boolean isPreflightOrPublicEndpoint(HttpServletRequest request) {
        return "OPTIONS".equalsIgnoreCase(request.getMethod());
    }

    private void setCorsHeaders(HttpServletRequest request, HttpServletResponse response) {
        response.setHeader("Access-Control-Allow-Origin", request.getHeader("Origin"));
        response.setHeader("Access-Control-Allow-Credentials", "true");
    }

    private String extractToken(String header) {
        if (header != null && header.startsWith(TOKEN_PREFIX)) {
            return header.substring(TOKEN_PREFIX.length());
        }
        return null;
    }

    private void processTokenAuthentication(String token) {

        String username = jwtTokenUtils.getUsernameFromToken(token);
        if (username == null || SecurityContextHolder.getContext().getAuthentication() != null) {
            return;
        }

        List<SimpleGrantedAuthority> authorities = jwtTokenUtils.getRolesFromToken(token).stream()
                .map(SimpleGrantedAuthority::new)
                .toList();

        UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                username, null, authorities);
        SecurityContextHolder.getContext().setAuthentication(authToken);

        log.info("JWT authenticated: {}", username);
    }
}