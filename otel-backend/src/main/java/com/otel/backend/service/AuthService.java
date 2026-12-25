package com.otel.backend.service;

import com.otel.backend.dto.*;
import com.otel.backend.entity.Kullanici;
import com.otel.backend.entity.Misafir;
import com.otel.backend.repository.KullaniciRepository;
import com.otel.backend.repository.MisafirRepository;
import com.otel.backend.security.JwtService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.Locale;
import java.nio.charset.StandardCharsets;

@Service
public class AuthService {

    private final KullaniciRepository kullaniciRepository;
    private final MisafirRepository misafirRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            KullaniciRepository kullaniciRepository,
            MisafirRepository misafirRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {

        this.kullaniciRepository = kullaniciRepository;
        this.misafirRepository = misafirRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse kayitOl(RegisterRequest request) {

        String email = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        if (kullaniciRepository.existsByEmail(email)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Bu email zaten kayitli");
        }

        if (request.sifre().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Sifre cok uzun");
        }

        Kullanici kullanici = new Kullanici();

        kullanici.setEmail(email);
        kullanici.setSifreHash(
                passwordEncoder.encode(request.sifre()));

        kullanici.setRol("MISAFIR");
        kullanici.setAktifMi(true);

        kullanici = kullaniciRepository.save(kullanici);

        Misafir misafir = new Misafir();

        misafir.setAd(request.ad());
        misafir.setSoyad(request.soyad());
        misafir.setEmail(email);
        misafir.setTelefon(request.telefon());
        misafir.setKullanici(kullanici);

        misafirRepository.save(misafir);

        String token = jwtService.tokenOlustur(
                kullanici.getEmail(),
                kullanici.getRol());

        return new AuthResponse(
                token,
                kullanici.getKullaniciId(),
                kullanici.getEmail(),
                kullanici.getRol());
    }

    @Transactional(readOnly = true)
    public AuthResponse girisYap(LoginRequest request) {

        String email = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        Kullanici kullanici = kullaniciRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.UNAUTHORIZED,
                                "Email veya sifre hatali"));

        if (!Boolean.TRUE.equals(kullanici.getAktifMi())
                || request.sifre().getBytes(StandardCharsets.UTF_8).length > 72
                || !passwordEncoder.matches(
                        request.sifre(),
                        kullanici.getSifreHash())) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Email veya sifre hatali");
        }

        String token = jwtService.tokenOlustur(
                kullanici.getEmail(),
                kullanici.getRol());

        return new AuthResponse(
                token,
                kullanici.getKullaniciId(),
                kullanici.getEmail(),
                kullanici.getRol());
    }
}