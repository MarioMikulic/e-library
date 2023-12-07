package com.example.controller;

import com.example.model.Rezervacija;
import com.example.service.RezervacijaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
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
    private ResponseEntity insert(@RequestBody Rezervacija entity) {
        try {
            Rezervacija rezervacija = service.insert(entity);
            return new ResponseEntity(rezervacija, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity(e, HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('KNJIZNICAR') or hasRole('STUDENT')")
    public Rezervacija findById(@PathVariable UUID id) throws Exception {
        Optional<Rezervacija> entityOpt = service.findById(id);
        return entityOpt.orElse(null);
    }

    @PutMapping("{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('KNJIZNICAR')")
    public Rezervacija update(@PathVariable UUID id, @RequestBody Rezervacija entity) throws Exception {
        Rezervacija updatedEntity = service.update(id, entity);
        return updatedEntity;
    }

    @DeleteMapping("{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('KNJIZNICAR')")
    public ResponseEntity<HttpStatus> delete(@PathVariable UUID id) throws Exception {
        service.delete(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping
    public List<Rezervacija> getAll() {
        return service.getAllRezervacije();
    }

    @PostMapping("/rezerviraj/korisnik/{korisnikId}/knjiga/{knjigaId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('KNJIZNICAR') or hasRole('STUDENT')")
    public ResponseEntity<String> rezervirajKnjigu(
            @PathVariable UUID korisnikId,
            @PathVariable UUID knjigaId
    ) throws Exception {
        boolean rezervacijaUspjela = service.rezervirajKnjigu(korisnikId, knjigaId);

        if (rezervacijaUspjela) {
            return ResponseEntity.ok("Rezervacija je uspješno izvršena.");
        } else {
            return ResponseEntity.badRequest().body("Rezervacija nije uspjela.");
        }
    }

    @PostMapping("/otkaziRezervaciju/korisnik/{korisnikId}/knjiga/{knjigaId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('KNJIZNICAR') or hasRole('STUDENT')")
    public ResponseEntity<String> otkaziRezervaciju(@PathVariable UUID korisnikId, @RequestParam UUID knjigaId) throws Exception {
        boolean otkazano = service.otkaziRezervaciju(korisnikId, knjigaId);

        if (otkazano) {
            return ResponseEntity.ok("Rezervacija je uspješno otkazana.");
        } else {
            return ResponseEntity.badRequest().body("Rezervacija nije pronađena ili nije moguće otkazati.");
        }
    }
}
