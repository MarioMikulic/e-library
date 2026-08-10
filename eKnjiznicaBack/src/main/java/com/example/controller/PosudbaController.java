package com.example.controller;

import com.example.model.Posudba;
import com.example.model.PovijestPosudbe;
import com.example.security.UserPrincipal;
import com.example.service.PosudbaService;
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
@RequestMapping("posudbe")
public class PosudbaController {

    @Autowired
    private PosudbaService service;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('KNJIZNICAR')")
    public ResponseEntity insert(@RequestBody Posudba entity) {
        try {
            Posudba posudba = service.insert(entity);
            return new ResponseEntity(posudba, HttpStatus.OK);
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
        Optional<Posudba> entityOpt = service.findById(id);
        if (!entityOpt.isPresent()) {
            return ResponseEntity.notFound().build();
        }

        Posudba posudba = entityOpt.get();
        if (!canAccessUserData(user, posudba.getKorisnikId().getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Pristup nije dozvoljen.");
        }

        return ResponseEntity.ok(posudba);
    }

    @PutMapping("{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('KNJIZNICAR')")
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
    @PreAuthorize("hasRole('ADMIN') or hasRole('KNJIZNICAR')")
    public List<Posudba> getAll() {
        return service.getAllPosudbe();
    }

    @GetMapping("aktivne")
    @PreAuthorize("hasRole('ADMIN') or hasRole('KNJIZNICAR')")
    public List<Posudba> getAktivnePosudbe() {
        return service.getAktivnePosudbe();
    }

    @GetMapping("aktivne/korisnik/{korisnikId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('KNJIZNICAR') or hasRole('STUDENT')")
    public ResponseEntity getAktivnePosudbeKorisnika(
            @PathVariable UUID korisnikId,
            @AuthenticationPrincipal UserPrincipal user
    ) {
        if (!canAccessUserData(user, korisnikId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Pristup nije dozvoljen.");
        }

        return ResponseEntity.ok(service.getAktivnePosudbeKorisnika(korisnikId));
    }

    @GetMapping("aktivne/knjiga/{knjigaId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('KNJIZNICAR')")
    public List<Posudba> getAktivnePosudbeKnjige(@PathVariable UUID knjigaId) {
        return service.getAktivnePosudbeKnjige(knjigaId);
    }

    @PostMapping("{posudbaId}/vrati")
    @PreAuthorize("hasRole('ADMIN') or hasRole('KNJIZNICAR')")
    public ResponseEntity vratiKnjigu(@PathVariable UUID posudbaId) {
        try {
            PovijestPosudbe povijest = service.vratiKnjigu(posudbaId);
            return new ResponseEntity(povijest, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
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
