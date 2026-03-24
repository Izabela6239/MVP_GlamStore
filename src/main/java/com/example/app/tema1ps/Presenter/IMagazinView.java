package com.example.app.tema1ps.Presenter;

import com.example.app.tema1ps.Model.ProdusCosmetic;

import java.util.List;
import java.util.Map;

public interface IMagazinView {
    void afiseazaMagazine(List<String> magazine);
    void afiseazaProduse(List<Map<String, Object>> produse);

    String getMagazinSelectat();
    Map<String, Object> getProdusSelectatGenerat();
    Map<String, Object> preiaDateProdus();

    String preiaCriteriuFiltrare();
    String preiaTermenCautare();

    void afiseazaMesajSucces(String mesaj);
    void afiseazaMesajEroare(String eroare);
    boolean solicitaConfirmare(String mesaj);
    void reseteazaInterfata();
    Map<String, String> solicitaDateMagazinNou();
    Map<String, String> solicitaDateMagazin(Map<String, String> dateExistente);
    Map<String, Object> solicitaDateProdus(Map<String, Object> dateExistente);
    void setMagazinSelectat(String nume);
}