package com.example.service;

import com.example.exception.ResursNijePronadenException;
import com.example.exception.SukobStanjaException;
import com.example.model.Knjiga;
import com.example.model.Korisnik;
import com.example.model.Posudba;
import com.example.model.Rezervacija;
import com.example.repository.KnjigaRepository;
import com.example.repository.KorisnikRepository;
import com.example.repository.PosudbaRepository;
import com.example.repository.RezervacijaRepository;
import org.hibernate.Hibernate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    @Autowired
    private PosudbaRepository posudbaRepo;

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

    public List<Rezervacija> getAktivneRezervacije() {
        return repo.findByDatumPreuzimanjaIsNull();
    }

    public List<Rezervacija> getAktivneRezervacijeKorisnika(UUID korisnikId) {
        return repo.findByKorisnikIdIdAndDatumPreuzimanjaIsNull(korisnikId);
    }

    public List<Rezervacija> getAktivneRezervacijeKnjige(UUID knjigaId) {
        return repo.findByKnjigaIdIdAndDatumPreuzimanjaIsNull(knjigaId);
    }

    @Transactional
    public boolean rezervirajKnjigu(UUID korisnikId, UUID knjigaId) throws Exception {
        Optional<Knjiga> knjigaOpt = knjigaRepo.findByIdForUpdate(knjigaId);
        Optional<Korisnik> korisnikOpt = korisnikRepo.findById(korisnikId);

        if (!korisnikOpt.isPresent() || !knjigaOpt.isPresent()) {
            throw new ResursNijePronadenException("Korisnik ili knjiga nisu pronađeni.");
        }

        if (repo.findByKnjigaIdIdAndKorisnikIdIdAndDatumPreuzimanjaIsNull(knjigaId, korisnikId).isPresent()) {
            throw new SukobStanjaException("Korisnik već ima aktivnu rezervaciju za ovu knjigu.");
        }

        Korisnik korisnik = korisnikOpt.get();
        Knjiga knjiga = knjigaOpt.get();

        if (knjiga.getDostupnoKopija().compareTo(BigInteger.ZERO) <= 0) {
            throw new SukobStanjaException("Knjiga nije dostupna za rezervaciju.");
        }

        Rezervacija rezervacija = new Rezervacija(korisnik, knjiga, new Date());
        repo.save(rezervacija);

        knjiga.setDostupnoKopija(knjiga.getDostupnoKopija().subtract(BigInteger.ONE));
        knjigaRepo.save(knjiga);

        return true;
    }

    @Transactional
    public boolean otkaziRezervaciju(UUID korisnikId, UUID knjigaId) throws Exception {
        UUID rezervacijaId = repo.findAktivnaRezervacijaId(knjigaId, korisnikId)
                .orElseThrow(() -> new SukobStanjaException("Otkazivanje nije moguće jer nema aktivne rezervacije."));
        Rezervacija rezervacija = repo.findByIdForUpdate(rezervacijaId)
                .orElseThrow(() -> new SukobStanjaException("Rezervacija više nije aktivna."));

        if (rezervacija.getDatumPreuzimanja() != null) {
            throw new SukobStanjaException("Rezervacija je već preuzeta i ne može se otkazati.");
        }

        Knjiga knjiga = knjigaRepo.findByIdForUpdate(knjigaId)
                .orElseThrow(() -> new Exception("Aktivna rezervacija nije pronadjena!"));
        if (!knjigaId.equals(rezervacija.getKnjigaId().getId())
                || !korisnikId.equals(rezervacija.getKorisnikId().getId())) {
            throw new SukobStanjaException("Otkazivanje nije moguće jer nema aktivne rezervacije.");
        }
        knjiga.setDostupnoKopija(knjiga.getDostupnoKopija().add(BigInteger.ONE));
        knjigaRepo.save(knjiga);
        repo.delete(rezervacija);

        return true;
    }

    @Transactional
    public Posudba potvrdiPreuzimanje(UUID rezervacijaId) throws Exception {
        Rezervacija rezervacija = repo.findByIdForUpdate(rezervacijaId)
                .orElseThrow(() -> new ResursNijePronadenException("Rezervacija nije pronađena."));

        if (rezervacija.getDatumPreuzimanja() != null) {
            throw new SukobStanjaException("Rezervacija je već preuzeta.");
        }

        Date danas = new Date();
        rezervacija.setDatumPreuzimanja(danas);
        repo.save(rezervacija);

        Posudba posudba = new Posudba();
        // Resolve the lazy references before returning the loan to the controller.
        posudba.setKorisnikId(Hibernate.unproxy(rezervacija.getKorisnikId(), Korisnik.class));
        posudba.setKnjigaId(Hibernate.unproxy(rezervacija.getKnjigaId(), Knjiga.class));
        posudba.setDatumPosudbe(danas);
        posudba.setDatumVracanja(null);

        return posudbaRepo.saveAndFlush(posudba);
    }
}
