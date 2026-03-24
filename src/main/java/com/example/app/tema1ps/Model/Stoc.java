package com.example.app.tema1ps.Model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Table(name = "Stoc")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Stoc {

    @Id
    private int idMagazin;

    @Id
    @Column(name = "idProdus")
    private int idProdus;

    private int cantitate;

    private int pret;
}