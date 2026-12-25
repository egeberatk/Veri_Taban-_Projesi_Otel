package com.otel.backend.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;
import java.util.List;

import com.otel.backend.entity.Konaklama;
import org.springframework.data.jpa.repository.JpaRepository;

public interface KonaklamaRepository extends JpaRepository<Konaklama, Integer> {

    @Query("select k from Konaklama k join k.rezervasyon r join r.misafir m join m.kullanici u " +
           "where u.email = :email and k.durum = 'tamamlandi' and k.gercekCikis is not null " +
           "order by k.gercekCikis desc")
    List<Konaklama> gecmisKonaklamalar(@Param("email") String email);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Konaklama e where e.konaklamaId = :id")
    Optional<Konaklama> kilitliBul(@Param("id") Integer id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select k from Konaklama k where k.rezervasyon.rezervasyonId = :id")
    Optional<Konaklama> rezervasyonIleKilitliBul(@Param("id") Integer id);
}
