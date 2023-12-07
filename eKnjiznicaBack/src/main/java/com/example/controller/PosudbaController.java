package com.example.controller;

import com.example.model.Posudba;
import com.example.service.PosudbaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("posudbe")
public class PosudbaController {

    @Autowired
    private PosudbaService service;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('KNJIZNICAR') or hasRole('STUDENT')")
    private ResponseEntity insert(@RequestBody Posudba entity) {
        try {
            Posudba posudba = service.insert(entity);
            return new ResponseEntity(posudba, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity(e, HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('KNJIZNICAR') or hasRole('STUDENT')")
    public Posudba findById(@PathVariable UUID id) throws Exception {
        Optional<Posudba> entityOpt = service.findById(id);
        return entityOpt.orElse(null);
    }

    @PutMapping("{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('KNJIZNICAR') or hasRole('STUDENT')")
    public Posudba update(@PathVariable UUID id, @RequestBody Posudba entity) throws Exception {
        Posudba updatedEntity = service.update(id, entity);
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
    public List<Posudba> getAll() {
        return service.getAllPosudbe();
    }
}
