package com.example.app.tema1ps.View;

import com.example.app.tema1ps.Presenter.IMagazinView;
import com.example.app.tema1ps.Presenter.MagazinPresenter;
import com.example.app.tema1ps.Tema1PsApplication;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.MapValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.*;

public class MagazinView extends Application implements IMagazinView {

    private MagazinPresenter presenter;
    private TextField txtCautare, txtFiltrare;
    private FlowPane containerMagazine;
    private TableView<Map> tabelProduse;
    private String magazinSelectat;
    private Map<String, Object> dateProdusCurent;
    private final String urlDefault = "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQviPjN9W1XsMhNWYpimvF3HZz7oBtN716bcg&s";

    @Override
    public void start(Stage primaryStage) {
        JdbcTemplate jdbcTemplate = Tema1PsApplication.getBean(JdbcTemplate.class);
        this.presenter = new MagazinPresenter(jdbcTemplate);
        this.presenter.setView(this);

        VBox root = new VBox(20);
        root.setPadding(new Insets(25));
        root.setStyle("-fx-background-color: white;");

        Label lblHeader = new Label("✨ GlamStore Manager ✨");
        lblHeader.setStyle("-fx-text-fill: #7b1fa2; -fx-font-size: 30px; -fx-font-weight: bold;");

        containerMagazine = new FlowPane(10, 10);
        Button btnAddMagazin = new Button("+ Adaugă Magazin");
        btnAddMagazin.setOnAction(e -> presenter.actionAdaugaMagazin());

        HBox rowControls = new HBox(15);
        txtCautare = new TextField(); txtCautare.setPromptText("Cauta...");
        Button btnCauta = new Button("Cauta");
        btnCauta.setOnAction(e -> presenter.actionCautaProdus());

        txtFiltrare = new TextField(); txtFiltrare.setPromptText("Filtreaza...");
        Button btnFiltru = new Button("🔍");
        btnFiltru.setOnAction(e -> presenter.actionFiltreazaProduse());

        HBox toolbar = new HBox(8);
        toolbar.setStyle("-fx-background-color: #f3e5f5; -fx-padding: 5; -fx-background-radius: 10;");
        Button btnAddP = new Button("➕"); btnAddP.setOnAction(e -> presenter.actionAdaugaProdus());
        Button btnSort = new Button("🔤"); btnSort.setOnAction(e -> presenter.actionSorteazaProduse());
        Button btnReset = new Button("🔄"); btnReset.setOnAction(e -> presenter.initializeaza());
        toolbar.getChildren().addAll(btnAddP, btnSort, btnReset);

        rowControls.getChildren().addAll(txtCautare, btnCauta, txtFiltrare, btnFiltru, toolbar);

        tabelProduse = new TableView<>();
        configurareTabel();

        tabelProduse.getSelectionModel().selectedItemProperty().addListener((obs, old, newVal) -> dateProdusCurent = newVal);

        tabelProduse.setRowFactory(tv -> {
            TableRow<Map> row = new TableRow<>();
            row.setOnMouseClicked(event -> Optional.of(row)
                    .filter(r -> !r.isEmpty() && event.getClickCount() == 2)
                    .ifPresent(r -> {
                        dateProdusCurent = r.getItem();
                        presenter.actionActualizeazaProdus();
                    }));
            return row;
        });

        root.getChildren().addAll(lblHeader, new Label("📍 Magazine:"), containerMagazine, btnAddMagazin, rowControls, tabelProduse);
        primaryStage.setScene(new Scene(root, 1050, 750));
        primaryStage.setTitle("GlamStore Manager");
        primaryStage.show();
        presenter.initializeaza();
    }

    private void configurareTabel() {
        TableColumn<Map, String> colImg = new TableColumn<>("Imagine");
        colImg.setCellValueFactory(new MapValueFactory<>("imagineUrl"));
        colImg.setCellFactory(p -> new TableCell<>() {
            private final ImageView imageView = new ImageView();
            @Override
            protected void updateItem(String url, boolean empty) {
                super.updateItem(url, empty);

                setGraphic(Optional.ofNullable(empty ? null : url)
                        .map(u -> u.trim().isEmpty() ? urlDefault : u)
                        .map(finalUrl -> {
                            try {
                                Image img = new Image(finalUrl, 80, 80, true, true);
                                img.errorProperty().addListener((obs, old, error) -> {
                                    if (error) imageView.setImage(new Image(urlDefault, 80, 80, true, true));
                                });

                                imageView.setImage(img);
                            } catch (Exception e) {
                                imageView.setImage(new Image(urlDefault, 80, 80, true, true));
                            }
                            return imageView;
                        }).orElse(null));

                setAlignment(Pos.CENTER);
            }
        });

        TableColumn<Map, Object> colValab = new TableColumn<>("Valabilitate");
        colValab.setCellValueFactory(new MapValueFactory<>("valabilitate"));
        colValab.setCellFactory(column -> new TableCell<>() {
            private final java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd-MM-yyyy");
            @Override
            protected void updateItem(Object item, boolean empty) {
                super.updateItem(item, empty);
                setText(Optional.ofNullable(empty ? null : item)
                        .map(i -> (i instanceof java.util.Date d) ? sdf.format(d) : i.toString())
                        .orElse(null));
            }
        });

        TableColumn<Map, Void> colActiuni = new TableColumn<>("Acțiuni");
        colActiuni.setCellFactory(param -> new TableCell<>() {
            private final Button btn = new Button("🗑 Sterge");
            {
                btn.setStyle("-fx-background-color: #ffcdd2; -fx-cursor: hand; -fx-background-radius: 5;");
                btn.setOnAction(e -> { dateProdusCurent = (Map<String, Object>) getTableView().getItems().get(getIndex()); presenter.actionStergeProdus(); });
            }
            @Override protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : btn);
                setAlignment(Pos.CENTER);
            }
        });

        tabelProduse.getColumns().setAll(colImg, createCol("Denumire", "denumire"), createCol("Variantă", "varianta"),
                createCol("Producător", "producator"), colValab, createCol("Stoc", "cantitate"), colActiuni);
        tabelProduse.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
    }

    private TableColumn<Map, String> createCol(String title, String key) {
        TableColumn<Map, String> col = new TableColumn<>(title);
        col.setCellValueFactory(new MapValueFactory<>(key));
        return col;
    }

    @Override
    public void afiseazaMagazine(List<String> magazine) {
        containerMagazine.getChildren().clear();
        magazine.stream().map(this::createMagazinCard).forEach(containerMagazine.getChildren()::add);
    }

    private StackPane createMagazinCard(String m) {
        StackPane card = new StackPane();
        Button btn = new Button(m);
        btn.setStyle("-fx-background-color: #f3e5f5; -fx-background-radius: 15; -fx-min-width: 100; -fx-min-height: 40;");

        HBox overlay = new HBox(5);
        overlay.setAlignment(Pos.CENTER);
        overlay.setStyle("-fx-background-color: rgba(255, 255, 255, 0.8); -fx-background-radius: 15;");
        overlay.setVisible(false);

        Button edit = new Button("✏"); edit.setOnAction(e -> { magazinSelectat = m; presenter.actionActualizeazaMagazin(m); });
        Button del = new Button("🗑"); del.setStyle("-fx-text-fill: red;"); del.setOnAction(e -> { magazinSelectat = m; presenter.actionStergeMagazin(); });

        overlay.getChildren().addAll(edit, del);
        card.getChildren().addAll(btn, overlay);
        card.setOnMouseEntered(e -> { overlay.setVisible(true); btn.setOpacity(0.3); });
        card.setOnMouseExited(e -> { overlay.setVisible(false); btn.setOpacity(1.0); });
        card.setOnMouseClicked(e -> { magazinSelectat = m; presenter.actionSelecteazaMagazin(m); });
        card.setCursor(Cursor.HAND);
        return card;
    }

    @Override public void afiseazaProduse(List<Map<String, Object>> p) { tabelProduse.setItems(FXCollections.observableArrayList(p)); }
    @Override public String getMagazinSelectat() { return magazinSelectat; }
    @Override public Map<String, Object> getProdusSelectatGenerat() { return dateProdusCurent; }
    @Override public Map<String, Object> preiaDateProdus() { return solicitaDateProdus(null); }
    @Override public String preiaCriteriuFiltrare() { return txtFiltrare.getText(); }
    @Override public String preiaTermenCautare() { return txtCautare.getText(); }

    @Override public void afiseazaMesajSucces(String m) { new Alert(Alert.AlertType.INFORMATION, m).show(); }
    @Override public void afiseazaMesajEroare(String e) { new Alert(Alert.AlertType.ERROR, e).show(); }

    @Override public boolean solicitaConfirmare(String m) {
        return new Alert(Alert.AlertType.CONFIRMATION, m, ButtonType.YES, ButtonType.NO)
                .showAndWait().filter(r -> r == ButtonType.YES).isPresent();
    }

    @Override public void reseteazaInterfata() {
        txtCautare.clear(); txtFiltrare.clear();
        tabelProduse.getSelectionModel().clearSelection();
    }

    @Override public Map<String, String> solicitaDateMagazinNou() { return solicitaDateMagazin(null); }

    @Override
    public Map<String, String> solicitaDateMagazin(Map<String, String> dateEx) {
        Dialog<Map<String, String>> dialog = new Dialog<>();
        boolean isEdit = dateEx != null;
        dialog.setTitle(isEdit ? "Editare Magazin" : "Adăugare Magazin");

        ButtonType confirmBtn = new ButtonType(isEdit ? "Salvează" : "Adaugă", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(confirmBtn, ButtonType.CANCEL);

        TextField txtNume = new TextField();
        TextField txtAdr = new TextField();
        Optional.ofNullable(dateEx).ifPresent(d -> { txtNume.setText(d.get("nume")); txtAdr.setText(d.get("adresa")); });

        GridPane grid = createGrid();
        grid.add(new Label("Nume:"), 0, 0); grid.add(txtNume, 1, 0);
        grid.add(new Label("Adresă:"), 0, 1); grid.add(txtAdr, 1, 1);
        dialog.getDialogPane().setContent(grid);

        dialog.getDialogPane().lookupButton(confirmBtn).addEventFilter(ActionEvent.ACTION, e -> {
            if (txtNume.getText().trim().isEmpty() || txtAdr.getText().trim().isEmpty()) {
                afiseazaMesajEroare("Toate câmpurile sunt obligatorii!"); e.consume();
            }
        });

        dialog.setResultConverter(b -> b == confirmBtn ? Map.of("nume", txtNume.getText().trim(), "adresa", txtAdr.getText().trim()) : null);
        return dialog.showAndWait().orElse(null);
    }

    @Override
    public Map<String, Object> solicitaDateProdus(Map<String, Object> dateEx) {
        Dialog<Map<String, Object>> dialog = new Dialog<>();
        boolean isEdit = dateEx != null;
        ButtonType confirmBtn = new ButtonType(isEdit ? "Salvează" : "Adaugă", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(confirmBtn, ButtonType.CANCEL);

        TextField[] fields = {new TextField(), new TextField(), new TextField(), new TextField(), new TextField(), new TextField()};
        DatePicker dp = new DatePicker();

        Optional.ofNullable(dateEx).ifPresent(d -> {
            fields[0].setText(String.valueOf(d.get("denumire"))); fields[1].setText(String.valueOf(d.get("varianta")));
            fields[2].setText(String.valueOf(d.get("producator"))); fields[3].setText(String.valueOf(d.get("imagineUrl")));
            fields[4].setText(String.valueOf(d.get("cantitate"))); fields[5].setText(String.valueOf(d.getOrDefault("pret", "0")));
            Optional.ofNullable(d.get("valabilitate")).filter(v -> v instanceof java.sql.Date).map(v -> ((java.sql.Date)v).toLocalDate()).ifPresent(dp::setValue);
        });

        GridPane grid = createGrid();
        String[] labels = {"Denumire:", "Variantă:", "Producător:", "URL Imagine:", "Stoc:", "Preț:"};
        for(int i=0; i<labels.length; i++) { grid.add(new Label(labels[i]), 0, i); grid.add(fields[i], 1, i); }
        grid.add(new Label("Valabilitate:"), 0, 6); grid.add(dp, 1, 6);
        dialog.getDialogPane().setContent(grid);

        dialog.getDialogPane().lookupButton(confirmBtn).addEventFilter(ActionEvent.ACTION, e -> {
            try { Integer.parseInt(fields[4].getText()); if(fields[0].getText().isEmpty() || dp.getValue() == null) throw new Exception(); }
            catch (Exception ex) { afiseazaMesajEroare("Date invalide!"); e.consume(); }
        });

        dialog.setResultConverter(b -> {
            if (b != confirmBtn) return null;
            Map<String, Object> r = new HashMap<>(Map.of("denumire", fields[0].getText(), "varianta", fields[1].getText(),
                    "producator", fields[2].getText(), "imagineUrl", fields[3].getText(),
                    "cantitate", Integer.parseInt(fields[4].getText()), "pret", Integer.parseInt(fields[5].getText())));
            r.put("valabilitate", java.sql.Date.valueOf(dp.getValue()));
            return r;
        });
        return dialog.showAndWait().orElse(null);
    }

    private GridPane createGrid() {
        GridPane g = new GridPane(); g.setHgap(10); g.setVgap(10); g.setPadding(new Insets(20));
        g.setStyle("-fx-background-color: #fce4ec; -fx-background-radius: 10;");
        return g;
    }

    @Override public void setMagazinSelectat(String n) { this.magazinSelectat = n; }
}