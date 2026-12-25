package com.otel.backend.repository;

import java.util.Optional;

import com.otel.backend.entity.Misafir;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MisafirRepository extends JpaRepository<Misafir, Integer> {

    Optional<Misafir> findByKullanici_Email(String email);
}
