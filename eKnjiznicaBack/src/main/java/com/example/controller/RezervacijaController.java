package com.example.controller;

import com.example.model.Posudba;
import com.example.model.Rezervacija;
import com.example.security.UserPrincipal;
import com.example.service.RezervacijaService;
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
@RequestMapping("rezervacije")
public class RezervacijaController {

    @Autowired
    private RezervacijaService service;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('KNJIZNICAR')")
    public ResponseEntity insert(@RequestBody Rezervacija entity) {
        try {
            Rezervacija rezervacija = service.insert(entity);
            return new ResponseEntity(rezervacija, HttpStatus.OK);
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
        Optional<Rezervacija> entityOpt = service.findById(id);
        if (!entityOpt.isPresent()) {
            return ResponseEntity.notFound().build();
        }

        Rezervacija rezervacija = entityOpt.get();
        if (!canAccessUserData(user, rezervacija.getKorisnikId().getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Pristup nije dozvoljen.");
        }

        return ResponseEntity.ok(rezervacija);
    }

    @PutMapping("{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('KNJIZNICAR')")
    public Rezervacija update(@PathVariable UUID id, @RequestBody Rezervacija entity) throws Exception {
        Rezervacija updatedRezervacija = service.update(id, entity);
        return updatedRezervacija;
    }

    @DeleteMapping("{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('KNJIZNICAR')")
    public ResponseEntity<HttpStatus> delete(@PathVariable UUID id) throws Exception {
        service.delete(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('KNJIZNICAR')")
    public List<Rezervacija> getAll() {
        return service.getAllRezervacije();
    }

    @GetMapping("aktivne")
    @PreAuthorize("hasRole('ADMIN') or hasRole('KNJIZNICAR')")
    public List<Rezervacija> getAktivneRezervacije() {
        return service.getAktivneRezervacije();
    }

    @GetMapping("aktivne/korisnik/{korisnikId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('KNJIZNICAR') or hasRole('STUDENT')")
    public ResponseEntity getAktivneRezervacijeKorisnika(
            @PathVariable UUID korisnikId,
            @AuthenticationPrincipal UserPrincipal user
    ) {
        if (!canAccessUserData(user, korisnikId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Pristup nije dozvoljen.");
        }

        return ResponseEntity.ok(service.getAktivneRezervacijeKorisnika(korisnikId));
    }

    @GetMapping("aktivne/knjiga/{knjigaId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('KNJIZNICAR')")
    public List<Rezervacija> getAktivneRezervacijeKnjige(@PathVariable UUID knjigaId) {
        return service.getAktivneRezervacijeKnjige(knjigaId);
    }

    @PostMapping("/rezerviraj/korisnik/{korisnikId}/knjiga/{knjigaId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('KNJIZNICAR') or hasRole('STUDENT')")
    public ResponseEntity<String> rezervirajKnjigu(
            @PathVariable UUID korisnikId,
            @PathVariable UUID knjigaId,
            @AuthenticationPrincipal UserPrincipal user
    ) throws Exception {
        if (!canAccessUserData(user, korisnikId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Pristup nije dozvoljen.");
        }

        boolean rezervacijaUspjela = service.rezervirajKnjigu(korisnikId, knjigaId);

        if (rezervacijaUspjela) {
            return ResponseEntity.ok("Rezervacija je uspjesno izvrsena.");
        } else {
            return ResponseEntity.badRequest().body("Rezervacija nije uspjela.");
        }
    }

    @PostMapping("/otkaziRezervaciju/korisnik/{korisnikId}/knjiga/{knjigaId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('KNJIZNICAR') or hasRole('STUDENT')")
    public ResponseEntity<String> otkaziRezervaciju(
            @PathVariable UUID korisnikId,
            @PathVariable UUID knjigaId,
            @AuthenticationPrincipal UserPrincipal user
    ) throws Exception {
        if (!canAccessUserData(user, korisnikId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Pristup nije dozvoljen.");
        }

        boolean otkazano = service.otkaziRezervaciju(korisnikId, knjigaId);

        if (otkazano) {
            return ResponseEntity.ok("Rezervacija je uspjesno otkazana.");
        } else {
            return ResponseEntity.badRequest().body("Rezervacija nije pronadjena ili nije moguce otkazati.");
        }
    }

    @PostMapping("{rezervacijaId}/preuzmi")
    @PreAuthorize("hasRole('ADMIN') or hasRole('KNJIZNICAR')")
    public ResponseEntity potvrdiPreuzimanje(@PathVariable UUID rezervacijaId) {
        try {
            Posudba posudba = service.potvrdiPreuzimanje(rezervacijaId);
            return new ResponseEntity(posudba, HttpStatus.OK);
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
