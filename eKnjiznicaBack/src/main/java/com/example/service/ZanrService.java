package com.example.service;

import com.example.model.Zanr;
import com.example.repository.ZanrRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class ZanrService {

    @Autowired
    private ZanrRepository repo;

    public Optional<Zanr> findById(UUID id) throws Exception {
        return repo.findById(id);
    }

    public Zanr insert(Zanr entity) throws Exception {
        return repo.saveAndFlush(entity);
    }

    public Zanr update(UUID id, Zanr entity) throws Exception {

        Zanr dbEntity = findById(id).get();
        dbEntity.setNaziv(entity.getNaziv());
        repo.save(dbEntity);
        return dbEntity;
    }

    public void delete(UUID id) throws Exception {
        Optional<Zanr> dbEntity = findById(id);
        Zanr zanr = dbEntity.get();
        repo.delete(zanr);
    }

    public List<Zanr> getAllZanrovi() {
        return repo.findAll();
    }
}
