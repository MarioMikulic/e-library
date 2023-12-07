package com.example.controller;

import com.example.model.PovijestPosudbe;
import com.example.service.PovijestPosudbeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("povijestPosudbi")
public class PovijestPosudbeController {

    @Autowired
    private PovijestPosudbeService service;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('KNJIZNICAR') or hasRole('STUDENT')")
    private ResponseEntity insert(@RequestBody PovijestPosudbe entity) {
        try {
            PovijestPosudbe povijestPosudbe = service.insert(entity);
            return new ResponseEntity(povijestPosudbe, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity(e, HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('KNJIZNICAR') or hasRole('STUDENT')")
    public PovijestPosudbe findById(@PathVariable UUID id) throws Exception {
        Optional<PovijestPosudbe> entityOpt = service.findById(id);
        return entityOpt.orElse(null);
    }

    @PutMapping("{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('KNJIZNICAR')")
    public PovijestPosudbe update(@PathVariable UUID id, @RequestBody PovijestPosudbe entity) throws Exception {
        PovijestPosudbe updatedEntity = service.update(id, entity);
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
    public List<PovijestPosudbe> getAll() {
        return service.getAllPovijesPosudbi();
    }
}
