package com.example.repository;

import com.example.model.Rezervacija;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Transactional
public interface RezervacijaRepository extends JpaRepository<Rezervacija, UUID> {

    public Optional<Rezervacija> findById(UUID id);

    public Optional<Rezervacija> findByKnjigaIdIdAndKorisnikIdId(UUID knjigaId, UUID korisnikId);

    public Optional<Rezervacija> findByKnjigaIdIdAndKorisnikIdIdAndDatumPreuzimanjaIsNull(UUID knjigaId, UUID korisnikId);

    public List<Rezervacija> findByDatumPreuzimanjaIsNull();

    public List<Rezervacija> findByKorisnikIdIdAndDatumPreuzimanjaIsNull(UUID korisnikId);

    public List<Rezervacija> findByKnjigaIdIdAndDatumPreuzimanjaIsNull(UUID knjigaId);
}
