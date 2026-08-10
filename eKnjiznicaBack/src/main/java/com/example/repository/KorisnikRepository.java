package com.example.repository;


import com.example.model.Korisnik;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Transactional
public interface KorisnikRepository extends JpaRepository<Korisnik, UUID> {

    public Optional<Korisnik> findById(UUID id);

    public Optional<Korisnik> findByKorisnickoIme(String korisnickoIme);

    public List<Korisnik> findByRazinaOvlasti(Korisnik.RazinaOvlasti razinaOvlasti);

    public List<Korisnik> findByRazinaOvlastiAndKorisnickoImeContainingIgnoreCase(
            Korisnik.RazinaOvlasti razinaOvlasti,
            String korisnickoIme
    );
}
