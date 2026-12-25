package com.otel.backend.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

import com.otel.backend.entity.TemizlikKaydi;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TemizlikKaydiRepository extends JpaRepository<TemizlikKaydi, Integer> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from TemizlikKaydi e where e.temizlikId = :id")
    Optional<TemizlikKaydi> kilitliBul(@Param("id") Integer id);

    boolean existsByOda_OdaIdAndDurum(Integer odaId, String durum);
}
