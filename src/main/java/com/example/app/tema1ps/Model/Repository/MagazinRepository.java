package com.example.app.tema1ps.Model.Repository;

import com.example.app.tema1ps.Model.MagazinCosmetic;
import com.example.app.tema1ps.Model.Stoc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public class MagazinRepository {

    private final JdbcTemplate jdbcTemplate;

    public MagazinRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<MagazinCosmetic> getToateMagazinele() {
        String sqlMagazin = "SELECT * FROM MagazinCosmetice";

        List<MagazinCosmetic> magazine = jdbcTemplate.query(sqlMagazin, (rs, rowNum) -> {
            MagazinCosmetic m = new MagazinCosmetic();
            m.setId(rs.getInt("idMagazin"));
            m.setNume(rs.getString("nume"));
            m.setAdresa(rs.getString("adresa"));
            return m;
        });

        for (MagazinCosmetic magazin : magazine) {
            String sqlStoc = "SELECT * FROM Stoc WHERE idMagazin = ?";

            List<Stoc> inventar = jdbcTemplate.query(sqlStoc, (rs, rowNum) -> {
                Stoc s = new Stoc();
                s.setIdMagazin(rs.getInt("idMagazin"));
                s.setIdProdus(rs.getInt("idProdus"));
                s.setCantitate(rs.getInt("cantitate"));
                s.setPret(rs.getInt("pret"));
                return s;
            }, magazin.getId());

            magazin.setInventar(inventar);
        }

        return magazine;
    }

    public void adaugaMagazin(MagazinCosmetic m) {
        String sql = "INSERT INTO MagazinCosmetice (nume, adresa) VALUES (?, ?)";
        jdbcTemplate.update(sql, m.getNume(), m.getAdresa());
    }

    public void stergeMagazin(int id) {
        String sql = "DELETE FROM MagazinCosmetice WHERE idMagazin = ?";
        jdbcTemplate.update(sql, id);
    }

    public void actualizeazaMagazin(int id, MagazinCosmetic mNou) {
        String sql = "UPDATE MagazinCosmetice SET nume = ?, adresa = ? WHERE idMagazin = ?";
        jdbcTemplate.update(sql, mNou.getNume(), mNou.getAdresa(), id);
    }

    public int getIdDupaNume(String numeMagazin) {
        String sql = "SELECT idMagazin FROM MagazinCosmetice WHERE nume = ?";
        try {
            return jdbcTemplate.queryForObject(sql, Integer.class, numeMagazin);
        } catch (Exception e) {
            return -1;
        }
    }
}