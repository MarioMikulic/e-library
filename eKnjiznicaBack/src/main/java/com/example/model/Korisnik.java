package com.example.model;


import com.fasterxml.jackson.annotation.JsonProperty;
import com.sun.istack.NotNull;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "korisnici")
public class Korisnik {

    @Id
    @Type(type = "uuid-binary")
    @GeneratedValue(generator = "uuid2")
    @GenericGenerator(name = "uuid2", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(columnDefinition = "BINARY(16)")
    private UUID id;

    @NotNull
    @Column(name = "Korisnicko_Ime")
    private String korisnickoIme;

    @NotNull
    @Column(name = "Lozinka")
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String lozinka;

    @NotNull
    @Column(name = "Razina_Ovlasti")
    @Enumerated(EnumType.STRING)
    private RazinaOvlasti razinaOvlasti;


    public enum RazinaOvlasti {
        Student, Knjiznicar, Administrator
    }

    public Korisnik() {
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getKorisnickoIme() {
        return korisnickoIme;
    }

    public void setKorisnickoIme(String korisnickoIme) {
        this.korisnickoIme = korisnickoIme;
    }

    public String getLozinka() {
        return lozinka;
    }

    public void setLozinka(String lozinka) {
        this.lozinka = lozinka;
    }

    public RazinaOvlasti getRazinaOvlasti() {
        return razinaOvlasti;
    }

    public void setRazinaOvlasti(RazinaOvlasti razinaOvlasti) {
        this.razinaOvlasti = razinaOvlasti;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (id != null ? id.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof Korisnik)) {
            return false;
        }
        Korisnik other = (Korisnik) object;
        if ((this.id == null && other.id != null) || (this.id != null && !this.id.equals(other.id))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "com.example.model.Korisnik[ id=" + id + " ]";
    }
}
