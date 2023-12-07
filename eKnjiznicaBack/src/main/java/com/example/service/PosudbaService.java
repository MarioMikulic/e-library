package com.example.service;

import com.example.model.Posudba;
import com.example.repository.PosudbaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class PosudbaService {

    @Autowired
    private PosudbaRepository repo;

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
}
