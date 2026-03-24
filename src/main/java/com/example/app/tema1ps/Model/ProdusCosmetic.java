package com.example.app.tema1ps.Model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;
import java.util.List;

@Table(name = "ProdusCosmetic")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProdusCosmetic {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idProdus")
    private int id;

    private String denumire;

    private String varianta;

    private Date valabilitate;

    private String producator;

    private String imagineUrl;

    @OneToMany(mappedBy = "idProdus", cascade = CascadeType.ALL)
    private List<Stoc> prezentaInMagazine;

    public String getImagineUrl() {
        return imagineUrl;
    }

    public String getVarianta() {
        return varianta;
    }
}