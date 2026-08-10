package com.example.security;

import com.example.model.Korisnik;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;
import java.util.UUID;

public class UserPrincipal implements UserDetails {

    private final Korisnik korisnik;
    private final String role;

    public UserPrincipal(Korisnik korisnik) {
        this.korisnik = korisnik;
        this.role = normalizeRole(korisnik.getRazinaOvlasti());
    }

    public UUID getId() {
        return korisnik.getId();
    }

    public String getRole() {
        return role;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + role));
    }

    @Override
    public String getPassword() {
        return korisnik.getLozinka();
    }

    @Override
    public String getUsername() {
        return korisnik.getKorisnickoIme();
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }

    private String normalizeRole(Korisnik.RazinaOvlasti razinaOvlasti) {
        if (razinaOvlasti == null) {
            return "STUDENT";
        }

        switch (razinaOvlasti) {
            case Administrator:
                return "ADMIN";
            case Knjiznicar:
                return "KNJIZNICAR";
            case Student:
            default:
                return "STUDENT";
        }
    }
}
