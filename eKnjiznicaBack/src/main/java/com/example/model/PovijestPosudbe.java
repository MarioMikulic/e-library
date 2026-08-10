package com.example.model;


import com.sun.istack.NotNull;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.util.Date;
import java.util.UUID;

@Entity
@Table(name = "povijestposudbi")
public class PovijestPosudbe {

    @Id
    @Type(type = "uuid-binary")
    @GeneratedValue(generator = "uuid2")
    @GenericGenerator(name = "uuid2", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(columnDefinition = "BINARY(16)")
    private UUID id;

    @Temporal(TemporalType.DATE)
    @NotNull
    @Column(name = "Datum_Posudbe")
    private Date datumPosudbe;

    @Temporal(TemporalType.DATE)
    @Column(name = "Datum_Vracanja")
    private Date datumVracanja;

    @ManyToOne
    @JoinColumn(name = "Knjiga_Id")
    private Knjiga knjigaId;

    @ManyToOne
    @JoinColumn(name = "Korisnik_Id")
    private Korisnik korisnikId;

    public PovijestPosudbe() {
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public Date getDatumPosudbe() {
        return datumPosudbe;
    }

    public void setDatumPosudbe(Date datumPosudbe) {
        this.datumPosudbe = datumPosudbe;
    }

    public Date getDatumVracanja() {
        return datumVracanja;
    }

    public void setDatumVracanja(Date datumVracanja) {
        this.datumVracanja = datumVracanja;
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
        if (!(object instanceof PovijestPosudbe)) {
            return false;
        }
        PovijestPosudbe other = (PovijestPosudbe) object;
        if ((this.id == null && other.id != null) || (this.id != null && !this.id.equals(other.id))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "com.example.model.PovijestPosudbe[ id=" + id + " ]";
    }
}
