package com.otel.backend.security;

import com.otel.backend.entity.Kullanici;
import com.otel.backend.repository.KullaniciRepository;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final KullaniciRepository kullaniciRepository;

    public JwtAuthenticationFilter(
            JwtService jwtService,
            KullaniciRepository kullaniciRepository) {

        this.jwtService = jwtService;
        this.kullaniciRepository = kullaniciRepository;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(7);

        if (jwtService.tokenGecerliMi(token)
                && SecurityContextHolder.getContext()
                    .getAuthentication() == null) {

            String email = jwtService.emailGetir(token);

            Kullanici kullanici = kullaniciRepository
                    .findByEmail(email)
                    .orElse(null);

            if (kullanici != null
                    && Boolean.TRUE.equals(kullanici.getAktifMi())
                    && List.of("MISAFIR", "RESEPSIYON", "YONETICI")
                           .contains(kullanici.getRol())) {

                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                kullanici.getEmail(),
                                null,
                                List.of(new SimpleGrantedAuthority(
                                    "ROLE_" + kullanici.getRol()))
                        );

                SecurityContextHolder.getContext()
                        .setAuthentication(authentication);
            }
        }

        filterChain.doFilter(request, response);
    }
}