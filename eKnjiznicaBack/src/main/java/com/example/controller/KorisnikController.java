package com.example.controller;

import com.example.model.Korisnik;
import com.example.service.KorisnikService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/korisnici")
public class KorisnikController {

    @Autowired
    private KorisnikService service;

    @PostMapping
    private ResponseEntity insert(@RequestBody Korisnik entity) {
        try {
            Korisnik korisnik = service.insert(entity);
            return new ResponseEntity(korisnik, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity(e, HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("/{id}")
    public Korisnik findById(@PathVariable UUID id) throws Exception {
        Optional<Korisnik> entityOpt = service.findById(id);
        return entityOpt.orElse(null);
    }

    @PutMapping("/{id}")
    public Korisnik update(@PathVariable UUID id, @RequestBody Korisnik entity) throws Exception {
        Korisnik updatedEntity = service.update(id, entity);
        return updatedEntity;
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<HttpStatus> delete(@PathVariable UUID id) throws Exception {
        service.delete(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping
    public List<Korisnik> getAllKorisnici() {
        return service.getAllKorisnici();
    }
}
