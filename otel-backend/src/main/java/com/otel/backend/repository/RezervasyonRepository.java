package com.otel.backend.repository;

import java.util.List;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

import com.otel.backend.entity.Rezervasyon;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RezervasyonRepository extends JpaRepository<Rezervasyon, Integer> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Rezervasyon e where e.rezervasyonId = :id")
    Optional<Rezervasyon> kilitliBul(@Param("id") Integer id);

    List<Rezervasyon> findByMisafir_MisafirIdOrderByGirisTarihiDesc(Integer misafirId);
}
