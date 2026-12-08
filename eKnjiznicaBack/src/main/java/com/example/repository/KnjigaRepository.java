package com.example.repository;

import com.example.model.Knjiga;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.LockModeType;

import java.math.BigInteger;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Transactional
public interface KnjigaRepository extends JpaRepository<Knjiga, UUID> {

    public Optional<Knjiga> findById(UUID id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select k from Knjiga k where k.id = :id")
    Optional<Knjiga> findByIdForUpdate(@Param("id") UUID id);

    @Query("SELECT k FROM Knjiga k"
            + " WHERE k.dostupnoKopija > :dostupnoKopija")
    public List<Knjiga> findByDostupnoKopija(BigInteger dostupnoKopija);

    public List<Knjiga> findByNaslovContainingIgnoreCaseOrAutorContainingIgnoreCase(String naslov, String autor);
}
