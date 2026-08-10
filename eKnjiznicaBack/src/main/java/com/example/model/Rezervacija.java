package com.example.model;


import com.sun.istack.NotNull;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.util.Date;
import java.util.UUID;

@Entity
@Table(name = "rezervacije")
public class Rezervacija {

    @Id
    @Type(type = "uuid-binary")
    @GeneratedValue(generator = "uuid2")
    @GenericGenerator(name = "uuid2", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(columnDefinition = "BINARY(16)")
    private UUID id;

    @Temporal(TemporalType.DATE)
    @NotNull
    @Column(name = "Datum_Rezervacije")
    private Date datumRezervacije;

    @Temporal(TemporalType.DATE)
    @Column(name = "Datum_Preuzimanja")
    private Date datumPreuzimanja;

    @ManyToOne
    @JoinColumn(name = "Knjiga_Id")
    private Knjiga knjigaId;

    @ManyToOne
    @JoinColumn(name = "Korisnik_Id")
    private Korisnik korisnikId;

    public Rezervacija() {
    }

    public Rezervacija(Korisnik korisnikId, Knjiga knjigaId, Date datumRezervacije) {
        this.datumRezervacije = datumRezervacije;
        this.knjigaId = knjigaId;
        this.korisnikId = korisnikId;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public Date getDatumRezervacije() {
        return datumRezervacije;
    }

    public void setDatumRezervacije(Date datumRezervacije) {
        this.datumRezervacije = datumRezervacije;
    }

    public Date getDatumPreuzimanja() {
        return datumPreuzimanja;
    }

    public void setDatumPreuzimanja(Date datumPreuzimanja) {
        this.datumPreuzimanja = datumPreuzimanja;
    }

    public Knjiga getKnjigaId() {
        return knjigaId;
    }

    public void setKnjigaId(Knjiga knjigaId) {
        this.knjigaId = knjigaId;
    }

    public Korisnik getKorisnikId() {
        return korisnikId;
    }

    public void setKorisnikId(Korisnik korisnikId) {
        this.korisnikId = korisnikId;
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
        if (!(object instanceof Rezervacija)) {
            return false;
        }
        Rezervacija other = (Rezervacija) object;
        if ((this.id == null && other.id != null) || (this.id != null && !this.id.equals(other.id))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "com.example.model.Rezervacija[ id=" + id + " ]";
    }
}
