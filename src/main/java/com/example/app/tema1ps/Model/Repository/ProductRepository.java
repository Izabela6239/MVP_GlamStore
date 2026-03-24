package com.example.app.tema1ps.Model.Repository;

import com.example.app.tema1ps.Model.ProdusCosmetic;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Repository
public class ProductRepository {

    private final JdbcTemplate jdbcTemplate;

    public ProductRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }


    public int adaugaProdus(ProdusCosmetic p) {
        String sql = "INSERT INTO ProdusCosmetic (denumire, varianta, valabilitate, producator, imagineUrl) VALUES (?, ?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, p.getDenumire());
            ps.setString(2, p.getVarianta());
            ps.setDate(3, new java.sql.Date(p.getValabilitate().getTime()));
            ps.setString(4, p.getProducator());
            ps.setString(5, p.getImagineUrl());
            return ps;
        }, keyHolder);

        if (keyHolder.getKey() != null) {
            return keyHolder.getKey().intValue();
        } else {
            throw new RuntimeException("Eroare la obținerea ID-ului pentru produsul nou.");
        }
    }

    public boolean stergeProdus(int id) {
        String sql = "DELETE FROM ProdusCosmetic WHERE idProdus = ?";
        return jdbcTemplate.update(sql, id) > 0;
    }

    public List<Map<String, Object>> getProduseSortateDupaDenumire() {
        String sql = "SELECT p.*, SUM(s.cantitate) as cantitate " +
                "FROM ProdusCosmetic p " +
                "JOIN Stoc s ON p.idProdus = s.idProdus " +
                "GROUP BY p.idProdus " +
                "ORDER BY p.denumire ASC";

        return jdbcTemplate.queryForList(sql);
    }

    public List<Map<String, Object>> cautaDupaDenumire(String termen) {
        String sql = "SELECT p.*, SUM(s.cantitate) as cantitate " +
                "FROM ProdusCosmetic p " +
                "JOIN Stoc s ON p.idProdus = s.idProdus " +
                "WHERE p.denumire LIKE ? " +
                "GROUP BY p.idProdus " +
                "ORDER BY p.denumire ASC";

        return jdbcTemplate.queryForList(sql, "%" + termen + "%");
    }

    public void actualizeazaProdus(int idProdus, Map<String, Object> dateNoi) {
        String sql = "UPDATE ProdusCosmetic SET denumire = ?, varianta = ?, valabilitate = ?, producator = ?, imagineUrl = ? WHERE idProdus = ?";

        jdbcTemplate.update(sql,
                dateNoi.get("denumire"),
                dateNoi.get("varianta"),
                dateNoi.get("valabilitate"),
                dateNoi.get("producator"),
                dateNoi.get("imagineUrl"),
                idProdus
        );
    }

}