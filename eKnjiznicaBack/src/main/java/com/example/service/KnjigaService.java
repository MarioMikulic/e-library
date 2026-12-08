package com.example.service;

import com.example.model.Knjiga;
import com.example.repository.KnjigaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigInteger;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class KnjigaService {

    @Autowired
    private KnjigaRepository repo;

    public Optional<Knjiga> findById(UUID id) throws Exception {
        return repo.findById(id);
    }

    public Knjiga insert(Knjiga entity) throws Exception {
        return repo.saveAndFlush(entity);
    }

    @Transactional
    public Knjiga update(UUID id, Knjiga entity) throws Exception {

        Knjiga dbEntity = repo.findByIdForUpdate(id).orElseThrow();
        dbEntity.setAutor(entity.getAutor());
        dbEntity.setGodinaIzdanja(entity.getGodinaIzdanja());
        dbEntity.setNaslov(entity.getNaslov());
        dbEntity.setZanrId(entity.getZanrId());
        repo.save(dbEntity);
        return dbEntity;
    }

    public void delete(UUID id) throws Exception {
        Optional<Knjiga> dbEntity = findById(id);
        Knjiga knjiga = dbEntity.get();
        repo.delete(knjiga);
    }

    public List<Knjiga> getAllKnjige() {
        return repo.findAll();
    }

    public List<Knjiga> search(String search) {
        if (search == null || search.trim().isEmpty()) {
            return repo.findAll();
        }

        String query = search.trim();
        return repo.findByNaslovContainingIgnoreCaseOrAutorContainingIgnoreCase(query, query);
    }

    public List<Knjiga> pregledDostupnihKnjiga() {
        return repo.findByDostupnoKopija(BigInteger.ZERO);
    }
}
