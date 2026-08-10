package com.example.controller;

import com.example.model.PovijestPosudbe;
import com.example.security.UserPrincipal;
import com.example.service.PovijestPosudbeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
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
    @PreAuthorize("hasRole('ADMIN') or hasRole('KNJIZNICAR')")
    public ResponseEntity insert(@RequestBody PovijestPosudbe entity) {
        try {
            PovijestPosudbe povijestPosudbe = service.insert(entity);
            return new ResponseEntity(povijestPosudbe, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('KNJIZNICAR') or hasRole('STUDENT')")
    public ResponseEntity findById(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal user
    ) throws Exception {
        Optional<PovijestPosudbe> entityOpt = service.findById(id);
        if (!entityOpt.isPresent()) {
            return ResponseEntity.notFound().build();
        }

        PovijestPosudbe povijest = entityOpt.get();
        if (!canAccessUserData(user, povijest.getKorisnikId().getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Pristup nije dozvoljen.");
        }

        return ResponseEntity.ok(povijest);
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
    @PreAuthorize("hasRole('ADMIN') or hasRole('KNJIZNICAR')")
    public List<PovijestPosudbe> getAll() {
        return service.getAllPovijesPosudbi();
    }

    @GetMapping("korisnik/{korisnikId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('KNJIZNICAR') or hasRole('STUDENT')")
    public ResponseEntity getByKorisnik(
            @PathVariable UUID korisnikId,
            @AuthenticationPrincipal UserPrincipal user
    ) {
        if (!canAccessUserData(user, korisnikId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Pristup nije dozvoljen.");
        }

        return ResponseEntity.ok(service.findByKorisnik(korisnikId));
    }

    @GetMapping("knjiga/{knjigaId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('KNJIZNICAR')")
    public List<PovijestPosudbe> getByKnjiga(@PathVariable UUID knjigaId) {
        return service.findByKnjiga(knjigaId);
    }

    private boolean canAccessUserData(UserPrincipal user, UUID korisnikId) {
        if (user == null) {
            return false;
        }

        if ("ADMIN".equals(user.getRole()) || "KNJIZNICAR".equals(user.getRole())) {
            return true;
        }

        return "STUDENT".equals(user.getRole()) && user.getId().equals(korisnikId);
    }
}
