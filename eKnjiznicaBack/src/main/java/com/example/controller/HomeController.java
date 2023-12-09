package com.example.controller;


import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.model.Korisnik;
import com.example.model.LoginDto;
import com.example.model.SignUpDto;
import com.example.model.Korisnik.RazinaOvlasti;
import com.example.service.KorisnikService;

@RestController
@RequestMapping("/api")
public class HomeController {
    @Autowired
    private AuthenticationManager authenticationManager;
    @Autowired
    private KorisnikService userRepository;

    private final Logger LOG = LoggerFactory.getLogger(getClass());

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> authenticateUser(@RequestBody LoginDto loginDto) {
        Authentication authentication = authenticationManager
                .authenticate(new UsernamePasswordAuthenticationToken(loginDto.getUsername(), loginDto.getPassword()));
        SecurityContextHolder.getContext().setAuthentication(authentication);
        Map<String, Object> response = new HashMap<>();
        ArrayList<String> authorities = new ArrayList<>();
        for (GrantedAuthority a : authentication.getAuthorities()) {
            authorities.add(a.toString());
        };
        response.put("roles", authorities);
        response.put("username", loginDto.getUsername());
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PostMapping("/signup")
    public ResponseEntity<?> registerUser(@RequestBody SignUpDto signUpDto) throws Exception {
        // checking for username exists in a database
        // creating user object
        Korisnik user = new Korisnik();
        user.setKorisnickoIme(signUpDto.getUsername());
        user.setLozinka(signUpDto.getPassword());
        user.setRazinaOvlasti(RazinaOvlasti.Student);
        userRepository.insert(user);
        return new ResponseEntity<>("User is registered successfully!", HttpStatus.OK);
    }
}