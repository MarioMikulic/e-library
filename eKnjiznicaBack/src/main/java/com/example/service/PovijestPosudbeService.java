package com.example.service;

import com.example.model.PovijestPosudbe;
import com.example.repository.PovijestPosudbeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class PovijestPosudbeService {

    @Autowired
    private PovijestPosudbeRepository repo;

    public Optional<PovijestPosudbe> findById(UUID id) throws Exception {
        return repo.findById(id);
    }

    public PovijestPosudbe insert(PovijestPosudbe entity) throws Exception {
        return repo.saveAndFlush(entity);
    }

    public PovijestPosudbe update(UUID id, PovijestPosudbe entity) throws Exception {

        PovijestPosudbe dbEntity = findById(id).get();
        dbEntity.setDatumPosudbe(entity.getDatumPosudbe());
        dbEntity.setDatumVracanja(entity.getDatumVracanja());
        dbEntity.setKnjigaId(entity.getKnjigaId());
        dbEntity.setKorisnikId(entity.getKorisnikId());
        repo.save(dbEntity);
        return dbEntity;
    }

    public void delete(UUID id) throws Exception {
        Optional<PovijestPosudbe> dbEntity = findById(id);
        PovijestPosudbe povijestPosudbe = dbEntity.get();
        repo.delete(povijestPosudbe);
    }

    public List<PovijestPosudbe> getAllPovijesPosudbi() {
        return repo.findAll();
    }

    public List<PovijestPosudbe> findByKorisnik(UUID korisnikId) {
        return repo.findByKorisnikIdId(korisnikId);
    }

    public List<PovijestPosudbe> findByKnjiga(UUID knjigaId) {
        return repo.findByKnjigaIdId(knjigaId);
    }
}
