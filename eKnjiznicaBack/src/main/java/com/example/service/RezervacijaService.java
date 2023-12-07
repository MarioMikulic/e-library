package com.example.service;

import com.example.model.Knjiga;
import com.example.model.Korisnik;
import com.example.model.Rezervacija;
import com.example.repository.KnjigaRepository;
import com.example.repository.KorisnikRepository;
import com.example.repository.RezervacijaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.math.BigInteger;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class RezervacijaService {

    @Autowired
    private RezervacijaRepository repo;

    @Autowired
    private KorisnikRepository korisnikRepo;

    @Autowired
    private KnjigaRepository knjigaRepo;

    public Optional<Rezervacija> findById(UUID id) throws Exception {
        return repo.findById(id);
    }

    public Rezervacija insert(Rezervacija entity) throws Exception {
        return repo.saveAndFlush(entity);
    }

    public Rezervacija update(UUID id, Rezervacija entity) throws Exception {

        Rezervacija dbEntity = findById(id).get();
        dbEntity.setDatumPreuzimanja(entity.getDatumPreuzimanja());
        dbEntity.setDatumRezervacije(entity.getDatumRezervacije());
        dbEntity.setKnjigaId(entity.getKnjigaId());
        dbEntity.setKorisnikId(entity.getKorisnikId());
        repo.save(dbEntity);
        return dbEntity;
    }

    public void delete(UUID id) throws Exception {
        Optional<Rezervacija> dbEntity = findById(id);
        Rezervacija rezervacija = dbEntity.get();
        repo.delete(rezervacija);
    }

    public List<Rezervacija> getAllRezervacije() {
        return repo.findAll();
    }

    public boolean rezervirajKnjigu(UUID korisnikId, UUID knjigaId) throws Exception {
        Optional<Korisnik> korisnikOpt = korisnikRepo.findById(korisnikId);
        Optional<Knjiga> knjigaOpt = knjigaRepo.findById(knjigaId);

        if (!korisnikOpt.isPresent() || !knjigaOpt.isPresent()) {
            throw new Exception("Korisnik ili knjiga nisu pronađeni!");
        }

        Korisnik korisnik = korisnikOpt.get();
        Knjiga knjiga = knjigaOpt.get();

        if (knjiga.getDostupnoKopija().compareTo(BigInteger.ZERO) > 0) {
            Rezervacija rezervacija = new Rezervacija(korisnik, knjiga, new Date());
            repo.save(rezervacija);

            knjiga.setDostupnoKopija(knjiga.getDostupnoKopija().subtract(BigInteger.ONE));
            knjigaRepo.save(knjiga);

            return true;
        } else {
            throw new Exception("Knjiga nije dostupna za rezervaciju!");
        }
    }

    public boolean otkaziRezervaciju(UUID korisnikId, UUID knjigaId) throws Exception {
        Optional<Rezervacija> rezervacijaOpt = repo.findByKnjigaIdIdAndKorisnikIdId(knjigaId, korisnikId);
        if (!rezervacijaOpt.isPresent()) {
            throw new Exception("Nije pronađena rezervacija!");
        } else {
            Rezervacija rezervacija = rezervacijaOpt.get();
            repo.delete(rezervacija);

            Knjiga knjiga = knjigaRepo.findById(knjigaId).orElse(null);
            if (knjiga != null) {
                knjiga.setDostupnoKopija(knjiga.getDostupnoKopija().add(BigInteger.ONE));
                knjigaRepo.save(knjiga);
            }
        }
        return true;
    }
}
