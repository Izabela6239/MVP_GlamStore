package com.example.app.tema1ps.Presenter;

import com.example.app.tema1ps.Model.*;
import com.example.app.tema1ps.Model.Repository.MagazinRepository;
import com.example.app.tema1ps.Model.Repository.ProductRepository;
import com.example.app.tema1ps.Model.Repository.StocRepository;
import lombok.Setter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


@Component
public class MagazinPresenter {

    @Setter
    private IMagazinView view;

    private final ProductRepository productRepository;
    private final MagazinRepository magazinRepository;
    private final StocRepository stocRepository;

    public MagazinPresenter(JdbcTemplate jdbcTemplate) {
        this.productRepository = new ProductRepository(jdbcTemplate);
        this.magazinRepository = new MagazinRepository(jdbcTemplate);
        this.stocRepository = new StocRepository(jdbcTemplate);
    }

    public void initializeaza() {
        actionIncarcaMagazine();
        actionSorteazaProduse();
    }

    public void actionIncarcaMagazine() {
        List<MagazinCosmetic> magazine = magazinRepository.getToateMagazinele();
        List<String> numeMagazine = magazine.stream()
                .map(MagazinCosmetic::getNume)
                .collect(Collectors.toList());
        view.afiseazaMagazine(numeMagazine);
    }

    public void actionAdaugaMagazin() {
        Map<String, String> date = view.solicitaDateMagazinNou();
        if (date == null) {
            return;
        }

        try {
            MagazinCosmetic magazinNou = new MagazinCosmetic();
            magazinNou.setNume(date.get("nume"));
            magazinNou.setAdresa(date.get("adresa"));
            magazinRepository.adaugaMagazin(magazinNou);
            view.afiseazaMesajSucces("Magazinul " + magazinNou.getNume() + " a fost adăugat!");
            actionIncarcaMagazine();

        } catch (Exception e) {
            view.afiseazaMesajEroare("Eroare la salvarea în baza de date: " + e.getMessage());
        }
    }

    public void actionStergeMagazin() {
        String numeSelectat = view.getMagazinSelectat();
        if (numeSelectat != null) {
            magazinRepository.getToateMagazinele().stream()
                    .filter(m -> m.getNume().equals(numeSelectat))
                    .findFirst()
                    .ifPresent(m -> {
                        if (view.solicitaConfirmare("Ștergeți magazinul " + numeSelectat + "?")) {
                            magazinRepository.stergeMagazin(m.getId());
                            view.afiseazaMesajSucces("Magazin eliminat.");
                            actionIncarcaMagazine();
                        }
                    });
        }
    }

    public void actionSelecteazaMagazin(String numeMagazin) {
        System.out.println("1. Click pe magazinul: [" + numeMagazin + "]");

        magazinRepository.getToateMagazinele().stream()
                .filter(m -> m.getNume().trim().equalsIgnoreCase(numeMagazin.trim()))
                .findFirst()
                .ifPresentOrElse(m -> {
                    System.out.println("2. Magazin găsit în DB! ID: " + m.getId());
                    List<Map<String, Object>> date = stocRepository.getProduseCuStocDinMagazin(m.getId());
                    System.out.println("3. SQL a returnat " + date.size() + " produse.");
                    view.afiseazaProduse(date);
                }, () -> {
                    System.out.println("2. EROARE: Magazinul nu a fost găsit în listă!");
                });
    }

    public void actionStergeProdus() {
        Map<String, Object> produsSelectat = view.getProdusSelectatGenerat();
        String numeMagazin = view.getMagazinSelectat();

        if (produsSelectat == null) {
            view.afiseazaMesajEroare("Te rog selectează un produs din tabel!");
            return;
        }

        int idProdus = (int) produsSelectat.get("idProdus");
        if (numeMagazin != null) {
            if (view.solicitaConfirmare("Sigur dorești să scoți acest produs din magazinul curent?")) {
                int idMagazin = magazinRepository.getIdDupaNume(numeMagazin);
                stocRepository.stergeProdusDinMagazin(idMagazin, idProdus);

                view.afiseazaMesajSucces("Produsul a fost eliminat din acest magazin.");
                actionSelecteazaMagazin(numeMagazin);
            }
        }
        else {
            if (view.solicitaConfirmare("ATENȚIE! Această acțiune va șterge produsul definitiv din TOATE magazinele lanțului. Continui?")) {
                productRepository.stergeProdus(idProdus);
                view.afiseazaMesajSucces("Produsul a fost șters definitiv din catalog.");
                actionSorteazaProduse();
            }
        }
    }

    public void actionCautaProdus() {
        String nume = view.preiaTermenCautare();
        view.setMagazinSelectat(null);
        List<Map<String, Object>> rezultate = productRepository.cautaDupaDenumire(nume);
        view.afiseazaProduse(rezultate);
        System.out.println("Căutare globală pentru: " + nume + " | Rezultate: " + rezultate.size());
    }

    public void actionSorteazaProduse() {
        view.setMagazinSelectat(null);
        List<Map<String, Object>> sortate = productRepository.getProduseSortateDupaDenumire();
        view.afiseazaProduse(sortate);
        System.out.println("Context resetat: Vizualizare Catalog Global.");
    }

    public void actionFiltreazaProduse() {
        try {
            String criteriu = view.preiaCriteriuFiltrare();
            String magazinNume = view.getMagazinSelectat();

            MagazinCosmetic magazin = magazinRepository.getToateMagazinele().stream()
                    .filter(m -> m.getNume().equals(magazinNume))
                    .findFirst().orElse(null);

            if (magazin == null || criteriu == null || criteriu.isEmpty()) {
                view.afiseazaMesajEroare("Selectați un magazin pentru filtrare.");
                return;
            }

            List<Map<String, Object>> rezultate;
            if (criteriu.matches("\\d+")) {
                rezultate = stocRepository.filtreazaDupaDisponibilitate(magazin.getId(), Integer.parseInt(criteriu));
            } else {
                rezultate = stocRepository.filtreazaDupaProducator(magazin.getId(), criteriu);
            }
            view.afiseazaProduse(rezultate);
        } catch (Exception e) {
            view.afiseazaMesajEroare("Eroare filtrare: " + e.getMessage());
        }
    }


    public void actionAdaugaProdus() {
        Map<String, Object> dateProdus = view.preiaDateProdus();
        String numeMagazinCurent = view.getMagazinSelectat();

        if (dateProdus == null || dateProdus.isEmpty()) return;

        if (numeMagazinCurent == null || numeMagazinCurent.isEmpty()) {
            view.afiseazaMesajEroare("Vă rugăm selectați un magazin înainte de a adăuga produsul.");
            return;
        }

        try {
            int cantitateInitiala = (int) dateProdus.getOrDefault("cantitate", 0);
            int pretInitial = (int) dateProdus.getOrDefault("pret", 0);

            if (cantitateInitiala <= 0 || pretInitial <= 0) {
                view.afiseazaMesajEroare("Stocul și Prețul trebuie să fie mai mari decât 0!");
                return;
            }

            ProdusCosmetic p = new ProdusCosmetic();
            p.setDenumire((String) dateProdus.get("denumire"));
            p.setVarianta((String) dateProdus.get("varianta"));
            p.setProducator((String) dateProdus.get("producator"));
            p.setImagineUrl((String) dateProdus.get("imagineUrl"));
            p.setValabilitate((java.util.Date) dateProdus.get("valabilitate"));

            int idProdusNou = productRepository.adaugaProdus(p);

            int idMagazin = magazinRepository.getToateMagazinele().stream()
                    .filter(m -> m.getNume().equals(numeMagazinCurent))
                    .map(MagazinCosmetic::getId)
                    .findFirst().orElse(-1);

            stocRepository.adaugaInStoc(idMagazin, idProdusNou, cantitateInitiala, pretInitial);

            view.afiseazaMesajSucces("Produsul a fost adăugat cu succes!");
            actionSelecteazaMagazin(numeMagazinCurent);
            view.reseteazaInterfata();

        } catch (Exception e) {
            view.afiseazaMesajEroare("Eroare la procesare: " + e.getMessage());
        }
    }

    public void actionActualizeazaMagazin(String numeMagazin) {

        MagazinCosmetic vechi = magazinRepository.getToateMagazinele().stream()
                .filter(m -> m.getNume().equals(numeMagazin))
                .findFirst().orElse(null);

        if (vechi == null) return;
        Map<String, String> dateVechi = new HashMap<>();
        dateVechi.put("nume", vechi.getNume());
        dateVechi.put("adresa", vechi.getAdresa());
        Map<String, String> dateNoi = view.solicitaDateMagazin(dateVechi);

        if (dateNoi != null) {
            vechi.setNume(dateNoi.get("nume"));
            vechi.setAdresa(dateNoi.get("adresa"));

            magazinRepository.actualizeazaMagazin(vechi.getId(), vechi);
            view.afiseazaMesajSucces("Magazinul a fost actualizat!");
            actionIncarcaMagazine();
        }
    }

    public void actionActualizeazaProdus() {
        Map<String, Object> produsSelectat = view.getProdusSelectatGenerat();
        String numeMagazin = view.getMagazinSelectat();

        if (produsSelectat == null) return;

        if (numeMagazin == null || numeMagazin.isEmpty()) {
            view.afiseazaMesajEroare("Nu poți edita stocul din lista globală! \nTe rugăm să selectezi un magazin specific pentru a modifica cantitatea și prețul.");
            return;
        }

        Map<String, Object> dateNoi = view.solicitaDateProdus(produsSelectat);

        if (dateNoi != null) {
            try {
                int idProdus = (int) produsSelectat.get("idProdus");
                productRepository.actualizeazaProdus(idProdus, dateNoi);
                int idMagazin = magazinRepository.getIdDupaNume(numeMagazin);
                stocRepository.updateStoc(idMagazin, idProdus, (int) dateNoi.get("cantitate"));
                view.afiseazaMesajSucces("Produsul a fost actualizat cu succes în " + numeMagazin);
                actionSelecteazaMagazin(numeMagazin);

            } catch (Exception e) {
                view.afiseazaMesajEroare("Eroare la actualizare: " + e.getMessage());
            }
        }
    }
}