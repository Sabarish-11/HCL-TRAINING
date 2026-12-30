package com.hcltraining.day38.security;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import com.hcltraining.day38.repository.RevokedAccessTokenRepository;

import java.io.IOException;
import java.util.List;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final JwtService jwtService;
    private final RevokedAccessTokenRepository revokedTokens;
    public JwtAuthenticationFilter(JwtService jwtService,
                                   RevokedAccessTokenRepository revokedTokens){
        this.jwtService=jwtService; this.revokedTokens=revokedTokens;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String header=request.getHeader("Authorization");
        if(header != null && header.startsWith("Bearer ")) {
            try {
                Claims claims=jwtService.parseAndValidate(header.substring(7));
                if(claims.getId()!=null && revokedTokens.existsById(claims.getId())) {
                    throw new IllegalArgumentException("Access token revoked");
                }
                String role=String.valueOf(claims.get("role"));
                if(!"USER".equals(role)&&!"ADMIN".equals(role)) throw new IllegalArgumentException("Invalid role");
                SecurityContextHolder.getContext().setAuthentication(
                        new UsernamePasswordAuthenticationToken(claims.getSubject(), null,
                                List.of(new SimpleGrantedAuthority("ROLE_"+role))));
            } catch(Exception ignored) {
                SecurityContextHolder.clearContext();
            }
        }
        chain.doFilter(request,response);
    }
}
