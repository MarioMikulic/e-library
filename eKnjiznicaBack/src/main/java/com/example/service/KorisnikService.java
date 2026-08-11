package com.example.service;

import com.example.model.Korisnik;
import com.example.repository.KorisnikRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class KorisnikService {

    @Autowired
    private KorisnikRepository repo;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public Optional<Korisnik> findById(UUID id) throws Exception {
        return repo.findById(id);
    }

    public Korisnik insert(Korisnik entity) throws Exception {
        if (entity.getLozinka() != null && !entity.getLozinka().trim().isEmpty()) {
            entity.setLozinka(encodePasswordIfNeeded(entity.getLozinka()));
        }
        return repo.saveAndFlush(entity);
    }

    public Korisnik update(UUID id, Korisnik entity) throws Exception {

        Korisnik dbEntity = findById(id).get();
        if (entity.getLozinka() != null && !entity.getLozinka().trim().isEmpty()) {
            dbEntity.setLozinka(encodePasswordIfNeeded(entity.getLozinka()));
        }
        dbEntity.setKorisnickoIme(entity.getKorisnickoIme());
        dbEntity.setRazinaOvlasti(entity.getRazinaOvlasti());
        repo.save(dbEntity);
        return dbEntity;
    }

    public void delete(UUID id) throws Exception {
        Optional<Korisnik> dbEntity = findById(id);
        Korisnik korisnik = dbEntity.get();
        repo.delete(korisnik);
    }

    public List<Korisnik> getAllKorisnici() {
        return repo.findAll();
    }

    public List<Korisnik> getStudenti(String search) {
        if (search == null || search.trim().isEmpty()) {
            return repo.findByRazinaOvlasti(Korisnik.RazinaOvlasti.Student);
        }

        return repo.findByRazinaOvlastiAndKorisnickoImeContainingIgnoreCase(
                Korisnik.RazinaOvlasti.Student,
                search.trim()
        );
    }

    private String encodePasswordIfNeeded(String password) {
        if (password.startsWith("$2a$") || password.startsWith("$2b$") || password.startsWith("$2y$")) {
            return password;
        }

        return passwordEncoder.encode(password);
    }
}
