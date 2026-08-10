package com.example.controller;

import com.example.model.Korisnik;
import com.example.service.KorisnikService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("korisnici")
public class KorisnikController {

    @Autowired
    private KorisnikService service;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity insert(@RequestBody Korisnik entity) {
        try {
            Korisnik korisnik = service.insert(entity);
            return new ResponseEntity(korisnik, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity(e, HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('KNJIZNICAR')")
    public Korisnik findById(@PathVariable UUID id) throws Exception {
        Optional<Korisnik> entityOpt = service.findById(id);
        return entityOpt.orElse(null);
    }

    @PutMapping("{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Korisnik update(@PathVariable UUID id, @RequestBody Korisnik entity) throws Exception {
        Korisnik updatedEntity = service.update(id, entity);
        return updatedEntity;
    }

    @DeleteMapping("{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<HttpStatus> delete(@PathVariable UUID id) throws Exception {
        service.delete(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<Korisnik> getAllKorisnici() {
        return service.getAllKorisnici();
    }

    @GetMapping("studenti")
    @PreAuthorize("hasRole('ADMIN') or hasRole('KNJIZNICAR')")
    public List<Korisnik> getStudenti(@RequestParam(required = false) String search) {
        return service.getStudenti(search);
    }
}
