package com.example.app.tema1ps.Model.Repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Map;

@Repository
public class StocRepository {

    private final JdbcTemplate jdbcTemplate;

    public StocRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Map<String, Object>> filtreazaDupaDisponibilitate(int idMagazin, int minim) {
        String sql = "SELECT p.*, s.cantitate FROM ProdusCosmetic p " +
                "JOIN Stoc s ON p.idProdus = s.idProdus " +
                "WHERE s.idMagazin = ? AND s.cantitate >= ?";

        return jdbcTemplate.queryForList(sql, idMagazin, minim);
    }


    public List<Map<String, Object>> filtreazaDupaProducator(int idMagazin, String producator) {
        String sql = "SELECT p.*, s.cantitate FROM ProdusCosmetic p " +
                "JOIN Stoc s ON p.idProdus = s.idProdus " +
                "WHERE s.idMagazin = ? AND p.producator = ?";

        return jdbcTemplate.queryForList(sql, idMagazin, producator);
    }

    public void adaugaInStoc(int idMagazin, int idProdus, int cantitate, int pret) {
        String sql = "INSERT INTO Stoc (idMagazin, idProdus, cantitate, pret) VALUES (?, ?, ?, ?)";
        try {
            jdbcTemplate.update(sql, idMagazin, idProdus, cantitate, pret);
        } catch (Exception e) {
            throw new RuntimeException("Eroare la inserarea în stoc: " + e.getMessage());
        }
    }
    public void updateStoc(int idMagazin, int idProdus, int nouaCantitate) {
        String sql = "UPDATE Stoc SET cantitate = ? WHERE idMagazin = ? AND idProdus = ?";
        int randuriAfectate = jdbcTemplate.update(sql, nouaCantitate, idMagazin, idProdus);
        if (randuriAfectate == 0) {
            String insertSql = "INSERT INTO Stoc (idMagazin, idProdus, cantitate) VALUES (?, ?, ?)";
            jdbcTemplate.update(insertSql, idMagazin, idProdus, nouaCantitate);
        }
    }

    public List<Map<String, Object>> getProduseCuStocDinMagazin(int idMagazin) {
        String sql = "SELECT p.*, s.cantitate, s.pret FROM ProdusCosmetic p " +
                "JOIN Stoc s ON p.idProdus = s.idProdus " +
                "WHERE s.idMagazin = ?";
        return jdbcTemplate.queryForList(sql, idMagazin);
    }

    public void stergeProdusDinMagazin(int idMagazin, int idProdus) {
        String sql = "DELETE FROM Stoc WHERE idMagazin = ? AND idProdus = ?";
        jdbcTemplate.update(sql, idMagazin, idProdus);
    }



}