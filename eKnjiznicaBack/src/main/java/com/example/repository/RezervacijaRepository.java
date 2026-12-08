package com.example.repository;

import com.example.model.Rezervacija;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Transactional
public interface RezervacijaRepository extends JpaRepository<Rezervacija, UUID> {

    public Optional<Rezervacija> findById(UUID id);

    // Keep the associated book unloaded until its own locking read.
    @EntityGraph(attributePaths = "datumPreuzimanja")
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from Rezervacija r where r.id = :id")
    Optional<Rezervacija> findByIdForUpdate(@Param("id") UUID id);

    @Query("select r.id from Rezervacija r where r.knjigaId.id = :knjigaId "
            + "and r.korisnikId.id = :korisnikId and r.datumPreuzimanja is null")
    Optional<UUID> findAktivnaRezervacijaId(@Param("knjigaId") UUID knjigaId, @Param("korisnikId") UUID korisnikId);

    public Optional<Rezervacija> findByKnjigaIdIdAndKorisnikIdId(UUID knjigaId, UUID korisnikId);

    public Optional<Rezervacija> findByKnjigaIdIdAndKorisnikIdIdAndDatumPreuzimanjaIsNull(UUID knjigaId, UUID korisnikId);

    public List<Rezervacija> findByDatumPreuzimanjaIsNull();

    public List<Rezervacija> findByKorisnikIdIdAndDatumPreuzimanjaIsNull(UUID korisnikId);

    public List<Rezervacija> findByKnjigaIdIdAndDatumPreuzimanjaIsNull(UUID knjigaId);
}
