package com.example.model;


import com.sun.istack.NotNull;

import javax.persistence.*;
import java.math.BigInteger;
import java.util.UUID;

import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Type;

@Entity
@Table(name = "knjige")
public class Knjiga {

    @Id
    @Type(type = "uuid-binary")
    @GeneratedValue(generator = "uuid2")
    @GenericGenerator(name = "uuid2", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(columnDefinition = "BINARY(16)")
    private UUID id;

    @NotNull
    @Column(name = "Naslov")
    private String naslov;

    @NotNull
    @Column(name = "Autor")
    private String autor;

    @NotNull
    @Column(name = "Godina_Izdanja")
    private BigInteger godinaIzdanja;

    @ManyToOne
    @JoinColumn(name = "Zanr_Id")
    private Zanr zanrId;

    @NotNull
    @Column(name = "Dostupno_Kopija")
    private BigInteger dostupnoKopija;

    public Knjiga() {
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getNaslov() {
        return naslov;
    }

    public void setNaslov(String naslov) {
        this.naslov = naslov;
    }

    public String getAutor() {
        return autor;
    }

    public void setAutor(String autor) {
        this.autor = autor;
    }

    public BigInteger getGodinaIzdanja() {
        return godinaIzdanja;
    }

    public void setGodinaIzdanja(BigInteger godinaIzdanja) {
        this.godinaIzdanja = godinaIzdanja;
    }

    public Zanr getZanrId() {
        return zanrId;
    }

    public void setZanrId(Zanr zanrId) {
        this.zanrId = zanrId;
    }

    public BigInteger getDostupnoKopija() {
        return dostupnoKopija;
    }

    public void setDostupnoKopija(BigInteger dostupnoKopija) {
        this.dostupnoKopija = dostupnoKopija;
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
        if (!(object instanceof Knjiga)) {
            return false;
        }
        Knjiga other = (Knjiga) object;
        if ((this.id == null && other.id != null) || (this.id != null && !this.id.equals(other.id))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "com.example.model.Knjiga[ id=" + id + " ]";
    }
}
