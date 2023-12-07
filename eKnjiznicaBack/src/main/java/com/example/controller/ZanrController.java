package com.example.controller;

import com.example.model.Zanr;
import com.example.service.ZanrService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("zanrovi")
public class ZanrController {

    @Autowired
    private ZanrService service;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('KNJIZNICAR')")
    private ResponseEntity insert(@RequestBody Zanr entity) {
        try {
            Zanr zanr = service.insert(entity);
            return new ResponseEntity(zanr, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity(e, HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('KNJIZNICAR') or hasRole('STUDENT')")
    public Zanr findById(@PathVariable UUID id) throws Exception {
        Optional<Zanr> entityOpt = service.findById(id);
        return entityOpt.orElse(null);
    }

    @PutMapping("{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('KNJIZNICAR')")
    public Zanr update(@PathVariable UUID id, @RequestBody Zanr entity) throws Exception {
        Zanr updatedEntity = service.update(id, entity);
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
    public List<Zanr> getAll() {
        return service.getAllZanrovi();
    }
}
