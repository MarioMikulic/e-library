package com.example.repository;

import com.example.model.PovijestPosudbe;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Transactional
public interface PovijestPosudbeRepository extends JpaRepository<PovijestPosudbe, UUID> {

    public Optional<PovijestPosudbe> findById(UUID id);

    public List<PovijestPosudbe> findByKorisnikIdId(UUID korisnikId);

    public List<PovijestPosudbe> findByKnjigaIdId(UUID knjigaId);
}
