package com.example.controller;

import java.util.Arrays;
import java.util.Collection;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.model.Korisnik;
import com.example.model.PrijavaDto;
import com.example.model.PrijavljeniKorisnikDto;
import com.example.model.RegistracijaDto;
import com.example.model.Korisnik.RazinaOvlasti;
import com.example.service.KorisnikService;

@RestController
@RequestMapping("/korisnik")
public class PrijavaController {

    private final AuthenticationManager authenticationManager;
    private final KorisnikService korisnikService;

    @Autowired
    PrijavaController(AuthenticationManager authenticationManager, KorisnikService korisnikService) {
        this.authenticationManager = authenticationManager;
        this.korisnikService = korisnikService;
    }
    
    @PostMapping("/prijava")
    public ResponseEntity<PrijavljeniKorisnikDto> authenticateUser(@RequestBody PrijavaDto prijavaDto) {
        Authentication authentication = authenticationManager
                .authenticate(new UsernamePasswordAuthenticationToken(prijavaDto.getUsername(), prijavaDto.getPassword()));
        SecurityContextHolder.getContext().setAuthentication(authentication);
        Object[] authorities =  authentication.getAuthorities().toArray();
        PrijavljeniKorisnikDto response = new PrijavljeniKorisnikDto(prijavaDto.getUsername(), Arrays.stream(authorities).map(Object::toString).
        toArray(String[]::new));
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PostMapping("/registracija")
    public ResponseEntity<String> registerUser(@RequestBody RegistracijaDto signUpDto) throws Exception {
        // TODO: checking for username exists in a database
        Korisnik user = new Korisnik();
        user.setKorisnickoIme(signUpDto.getUsername());
        user.setLozinka(signUpDto.getPassword());
        user.setRazinaOvlasti(RazinaOvlasti.Student);
        korisnikService.insert(user);
        return new ResponseEntity<>("User is registered successfully!", HttpStatus.OK);
    }

    @GetMapping
    public ResponseEntity<PrijavljeniKorisnikDto> getUser(@AuthenticationPrincipal UserDetails userDetails) {
        if (userDetails == null) {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }
        Object[] authorities = userDetails.getAuthorities().toArray();
        String[] ovlasti = Arrays.stream(authorities).map(Object::toString).
        toArray(String[]::new);
        PrijavljeniKorisnikDto response = new PrijavljeniKorisnikDto(userDetails.getUsername(), ovlasti);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}