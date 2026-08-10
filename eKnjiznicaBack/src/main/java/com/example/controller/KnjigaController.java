package com.example.controller;

import com.example.model.Knjiga;
import com.example.service.KnjigaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("knjige")
public class KnjigaController {

    @Autowired
    private KnjigaService service;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('KNJIZNICAR')")
    public ResponseEntity insert(@RequestBody Knjiga entity) {
        try {
            Knjiga knjiga = service.insert(entity);
            return new ResponseEntity(knjiga, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity(e, HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('KNJIZNICAR') or hasRole('STUDENT')")
    public Knjiga findById(@PathVariable UUID id) throws Exception {
        Optional<Knjiga> entityOpt = service.findById(id);
        return entityOpt.orElse(null);
    }

    @PutMapping("{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('KNJIZNICAR')")
    public Knjiga update(@PathVariable UUID id, @RequestBody Knjiga entity) throws Exception {
        Knjiga updatedEntity = service.update(id, entity);
        return updatedEntity;
    }

    @DeleteMapping("{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('KNJIZNICAR')")
    public ResponseEntity<HttpStatus> delete(@PathVariable UUID id) throws Exception {
        service.delete(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('KNJIZNICAR') or hasRole('STUDENT')")
    public List<Knjiga> getAllKnjige() {
        return service.getAllKnjige();
    }

    @GetMapping("/pretraga")
    @PreAuthorize("hasRole('ADMIN') or hasRole('KNJIZNICAR') or hasRole('STUDENT')")
    public List<Knjiga> search(@RequestParam(required = false) String search) {
        return service.search(search);
    }

    @GetMapping("/dostupneKnjige")
    @PreAuthorize("hasRole('ADMIN') or hasRole('KNJIZNICAR') or hasRole('STUDENT')")
    public List<Knjiga> getAllDostupneKnjige() {
        return service.pregledDostupnihKnjiga();
    }
}
