package com.example.service;

import com.example.exception.ResursNijePronadenException;
import com.example.exception.SukobStanjaException;
import com.example.model.Knjiga;
import com.example.model.Posudba;
import com.example.model.PovijestPosudbe;
import com.example.repository.KnjigaRepository;
import com.example.repository.PosudbaRepository;
import com.example.repository.PovijestPosudbeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigInteger;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class PosudbaService {

    @Autowired
    private PosudbaRepository repo;

    @Autowired
    private PovijestPosudbeRepository povijestRepo;

    @Autowired
    private KnjigaRepository knjigaRepo;

    public Optional<Posudba> findById(UUID id) throws Exception {
        return repo.findById(id);
    }

    public Posudba insert(Posudba entity) throws Exception {
        return repo.saveAndFlush(entity);
    }

    public Posudba update(UUID id, Posudba entity) throws Exception {

        Posudba dbEntity = findById(id).get();
        dbEntity.setDatumPosudbe(entity.getDatumPosudbe());
        dbEntity.setDatumVracanja(entity.getDatumVracanja());
        dbEntity.setKnjigaId(entity.getKnjigaId());
        dbEntity.setKorisnikId(entity.getKorisnikId());
        repo.save(dbEntity);
        return dbEntity;
    }

    public void delete(UUID id) throws Exception {
        Optional<Posudba> dbEntity = findById(id);
        Posudba posudba = dbEntity.get();
        repo.delete(posudba);
    }

    public List<Posudba> getAllPosudbe() {
        return repo.findAll();
    }

    public List<Posudba> getAktivnePosudbe() {
        return repo.findByDatumVracanjaIsNull();
    }

    public List<Posudba> getAktivnePosudbeKorisnika(UUID korisnikId) {
        return repo.findByKorisnikIdIdAndDatumVracanjaIsNull(korisnikId);
    }

    public List<Posudba> getAktivnePosudbeKnjige(UUID knjigaId) {
        return repo.findByKnjigaIdIdAndDatumVracanjaIsNull(knjigaId);
    }

    @Transactional
    public PovijestPosudbe vratiKnjigu(UUID posudbaId) throws Exception {
        UUID knjigaId = repo.findKnjigaIdByPosudbaId(posudbaId)
                .orElseThrow(() -> new ResursNijePronadenException("Aktivna posudba nije pronađena."));
        Knjiga knjiga = knjigaRepo.findByIdForUpdate(knjigaId)
                .orElseThrow(() -> new Exception("Aktivna posudba nije pronadjena!"));

        // Ponovno pročitaj posudbu uz lock kako bi se vidio i povrat potvrđen tijekom čekanja.
        Posudba posudba = repo.findByIdAndKnjigaIdForUpdate(posudbaId, knjigaId)
                .orElseThrow(() -> new SukobStanjaException("Posudba više nije aktivna."));

        if (posudba.getDatumVracanja() != null) {
            throw new SukobStanjaException("Knjiga je već vraćena.");
        }

        Date danas = new Date();
        posudba.setDatumVracanja(danas);

        PovijestPosudbe povijest = new PovijestPosudbe();
        povijest.setKorisnikId(posudba.getKorisnikId());
        povijest.setKnjigaId(posudba.getKnjigaId());
        povijest.setDatumPosudbe(posudba.getDatumPosudbe());
        povijest.setDatumVracanja(danas);
        PovijestPosudbe spremljenaPovijest = povijestRepo.saveAndFlush(povijest);

        knjiga.setDostupnoKopija(knjiga.getDostupnoKopija().add(BigInteger.ONE));
        knjigaRepo.save(knjiga);

        repo.delete(posudba);

        return spremljenaPovijest;
    }
}
