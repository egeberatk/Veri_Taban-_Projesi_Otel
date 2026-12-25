package com.otel.backend.repository;

import java.util.List;
import java.time.LocalDate;

import com.otel.backend.entity.SezonFiyati;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SezonFiyatiRepository extends JpaRepository<SezonFiyati, Integer> {

    List<SezonFiyati> findByOdaTipi_OdaTipiIdAndBaslangicTarihiLessThanAndBitisTarihiGreaterThan(
            Integer odaTipiId, LocalDate cikis, LocalDate giris);
}
