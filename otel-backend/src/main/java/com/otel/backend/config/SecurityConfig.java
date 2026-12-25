package com.otel.backend.config;

import com.otel.backend.security.JwtAuthenticationFilter;
import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtFilter) {
        this.jwtFilter = jwtFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
            .csrf(csrf -> csrf.disable())

            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS))

            .formLogin(form -> form.disable())
            .httpBasic(basic -> basic.disable())

            .exceptionHandling(exception -> exception
                .authenticationEntryPoint((request, response, ex) ->
                    response.sendError(401, "Giris yapmaniz gerekiyor"))
                .accessDeniedHandler((request, response, ex) ->
                    response.sendError(403, "Bu islem icin yetkiniz yok")))

            .authorizeHttpRequests(auth -> auth
                .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                .requestMatchers(HttpMethod.GET, "/", "/index.html",
                    "/misafir.html", "/resepsiyon.html", "/yonetici.html",
                    "/css/**", "/js/**", "/images/**", "/favicon.ico").permitAll()
                // Swagger
                .requestMatchers(
                    "/swagger-ui/**",
                    "/swagger-ui.html",
                    "/v3/api-docs/**"
                ).permitAll()

                // Giris ve kayit
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/auth/login",
                    "/api/auth/register"
                ).permitAll()

                // Herkesin gorebilecegi bilgiler
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/odalar",
                    "/api/odalar/**",
                    "/api/oda-tipleri",
                    "/api/oda-tipleri/**",
                    "/api/sezon-fiyatlari/**",
                    "/api/ek-hizmetler/**"
                ).permitAll()

                .requestMatchers(HttpMethod.GET, "/api/personeller", "/api/personeller/**")
                    .hasAnyRole("RESEPSIYON", "YONETICI")
                .requestMatchers("/api/raporlar/aylik").hasRole("YONETICI")
                .requestMatchers("/api/raporlar/**").hasAnyRole("RESEPSIYON", "YONETICI")

                // Yoneticiye ozel bilgiler
                .requestMatchers(
                    "/api/kullanicilar/**",
                    "/api/personeller/**",
                    "/api/islem-loglari/**"
                ).hasRole("YONETICI")

                .requestMatchers(HttpMethod.GET, "/api/konaklamalar/benim")
                    .hasRole("MISAFIR")

                // Resepsiyon ve yonetici islemleri
                .requestMatchers(
                    "/api/konaklamalar/**",
                    "/api/odemeler/**",
                    "/api/konaklama-hizmetleri/**",
                    "/api/temizlik-kayitlari/**",
                    "/api/misafirler/**"
                ).hasAnyRole("RESEPSIYON", "YONETICI")

                // Yonetim islemleri
                .requestMatchers(
                    "/api/odalar/**",
                    "/api/oda-tipleri/**",
                    "/api/sezon-fiyatlari/**",
                    "/api/ek-hizmetler/**"
                ).hasRole("YONETICI")

                .requestMatchers("/api/rezervasyonlar/benim", "/api/rezervasyonlar/benim/**")
                    .hasRole("MISAFIR")

                // Mevcut genel rezervasyon listesi
                .requestMatchers(
                    "/api/rezervasyonlar/**"
                ).hasAnyRole("RESEPSIYON", "YONETICI")

                // Tanimlanmamis adresleri engelle
                .anyRequest().denyAll()
            )

            .addFilterBefore(
                jwtFilter,
                UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }
}