package com.example.app.tema1ps.Model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Table(name = "MagazinCosmetice")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MagazinCosmetic {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idMagazin")
    private int id;

    private String adresa;

    private String nume;

    @OneToMany(mappedBy = "idMagazin", cascade = CascadeType.ALL)
    private List<Stoc> inventar;

    public int getId() {
        return id;
    }

    public String getAdresa() {
        return adresa;
    }

    public String getNume() {
        return nume;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setAdresa(String adresa) {
        this.adresa = adresa;
    }

    public void setNume(String nume) {
        this.nume = nume;
    }
}