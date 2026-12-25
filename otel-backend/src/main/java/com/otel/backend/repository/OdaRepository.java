package com.otel.backend.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

import com.otel.backend.entity.Oda;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OdaRepository extends JpaRepository<Oda, Integer> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Oda e where e.odaId = :id")
    Optional<Oda> kilitliBul(@Param("id") Integer id);
}
