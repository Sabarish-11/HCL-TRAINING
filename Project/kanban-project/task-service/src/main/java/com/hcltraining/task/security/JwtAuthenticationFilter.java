package com.hcltraining.task.security;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final JwtValidator jwtValidator;
    private final AccessRevocationLookup revocationLookup;

    public JwtAuthenticationFilter(JwtValidator jwtValidator,
                                   AccessRevocationLookup revocationLookup) {
        this.jwtValidator = jwtValidator;
        this.revocationLookup = revocationLookup;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            try {
                Claims claims = jwtValidator.parseAndValidate(header.substring(7));
                String role = String.valueOf(claims.get("role"));
                if (claims.getSubject() == null || claims.getSubject().isBlank()
                        || claims.getExpiration() == null
                        || claims.getId() == null
                        || !"access".equals(claims.get("token_type"))) {
                    throw new IllegalArgumentException("Required token claims are missing");
                }
                if (!"USER".equals(role) && !"ADMIN".equals(role)) {
                    throw new IllegalArgumentException("Unsupported role");
                }
                if (revocationLookup.isRevoked(claims.getId())) {
                    throw new IllegalArgumentException("Access token has been revoked");
                }
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(claims.getSubject(), null,
                                List.of(new SimpleGrantedAuthority("ROLE_" + role)));
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authentication);
            } catch (Exception ignored) {
                SecurityContextHolder.clearContext();
            }
        }
        filterChain.doFilter(request, response);
    }
}
