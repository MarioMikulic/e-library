package com.example.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class PrijavljeniKorisnikDto {
    private String korisnickoIme;
    private ArrayList<String> razineOvlasti;

    public PrijavljeniKorisnikDto(String korisnickoIme, String... razineOvlasti) {
        this.korisnickoIme = korisnickoIme;
        this.razineOvlasti = Arrays.stream(razineOvlasti).collect(Collectors.toCollection(ArrayList::new));
    }

    public String getKorisnickoIme() {
        return korisnickoIme;
    }

    public List<String> getRazineOvlasti() {
        return razineOvlasti;
    }
}
