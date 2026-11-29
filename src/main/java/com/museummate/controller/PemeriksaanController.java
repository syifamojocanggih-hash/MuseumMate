package com.museummate.controller;

import com.museummate.model.Koleksi;
import com.museummate.model.Pemeriksaan;
import com.museummate.service.KoleksiService;
import com.museummate.service.PemeriksaanService;
import com.museummate.util.AlertHelper;
import com.museummate.util.DateUtil;
import com.museummate.util.SessionManager;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.kordamp.ikonli.javafx.FontIcon;

import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/**
 * Controller untuk penelusuran riwayat pemeriksaan fisik (PRD F4).
 */
public class PemeriksaanController {

    @FXML private Label lblPageTitle;
    @FXML private Label lblPageSubtitle;
    @FXML private Button btnBukaCatat;
    @FXML private ComboBox<Koleksi> cmbPilihKoleksi;
    @FXML private Label lblTotalCatatan;

    @FXML private TableView<Pemeriksaan> tablePemeriksaan;
    @FXML private TableColumn<Pemeriksaan, String> colTanggal;
    @FXML private TableColumn<Pemeriksaan, String> colKode;
    @FXML private TableColumn<Pemeriksaan, String> colNama;
    @FXML private TableColumn<Pemeriksaan, String> colKondisiHasil;
    @FXML private TableColumn<Pemeriksaan, String> colTindakan;
    @FXML private TableColumn<Pemeriksaan, String> colCatatan;
    @FXML private TableColumn<Pemeriksaan, String> colFotoBukti;
    @FXML private TableColumn<Pemeriksaan, String> colPetugas;

    private final PemeriksaanService pemeriksaanService = new PemeriksaanService();
    private final KoleksiService koleksiService = new KoleksiService();
    private final ObservableList<Pemeriksaan> pemeriksaanList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        setupRoleAccess();
        setupTableColumns();
        loadKoleksiComboBox();
        loadAllRecentPemeriksaan();
        com.museummate.util.DataSyncManager.registerListener(this::loadAllRecentPemeriksaan);

        cmbPilihKoleksi.valueProperty().addListener((obs, oldV, newV) -> {
            if (newV != null) {
                loadPemeriksaanByKoleksi(newV.getIdKoleksi());
            }
        });
    }

    private void setupRoleAccess() {
        boolean isAdmin = SessionManager.getInstance().isAdmin();
        if (btnBukaCatat != null) {
            btnBukaCatat.setVisible(!isAdmin);
            btnBukaCatat.setManaged(!isAdmin);
        }
        if (isAdmin) {
            if (lblPageTitle != null) {
                lblPageTitle.setText("Riwayat Pemeriksaan Fisik Koleksi");
            }
            if (lblPageSubtitle != null) {
                lblPageSubtitle.setText("Penelusuran seluruh riwayat hasil pemeriksaan dan tindakan konservasi fisik koleksi museum.");
            }
        }
    }

    private void setupTableColumns() {
        colTanggal.setCellValueFactory(c -> new SimpleStringProperty(DateUtil.formatIndonesian(c.getValue().getTanggalPemeriksaan())));
        colKode.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getKodeKoleksi()));
        colNama.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNamaKoleksi()));
        colKondisiHasil.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getKondisiHasil().getLabel()));

        // Badge kapsul modern untuk kondisi hasil
        colKondisiHasil.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    Label badge = new Label(item.toUpperCase());
                    badge.getStyleClass().add(switch (item.toLowerCase()) {
                        case "rusak berat" -> "badge-kritis";
                        case "rusak ringan" -> "badge-tinggi";
                        case "cukup" -> "badge-sedang";
                        default -> "badge-rendah";
                    });
                    setText(null);
                    setGraphic(badge);
                    setAlignment(Pos.CENTER);
                }
            }
        });

        colTindakan.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTindakan()));
        colCatatan.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCatatan()));

        colFotoBukti.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFotoKondisi()));
        colFotoBukti.setCellFactory(col -> new TableCell<>() {
            private final Button btnLihat = new Button("Bukti");
            {
                FontIcon camIcon = new FontIcon("fth-camera");
                camIcon.setIconSize(12);
                btnLihat.setGraphic(camIcon);
                btnLihat.getStyleClass().add("btn-secondary");
                btnLihat.setStyle("-fx-font-size: 11px; -fx-padding: 3px 8px; -fx-cursor: hand;");
            }
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null || item.trim().isEmpty()) {
                    setText("-");
                    setGraphic(null);
                    setAlignment(Pos.CENTER);
                } else {
                    setText(null);
                    btnLihat.setOnAction(e -> {
                        Pemeriksaan p = getTableView().getItems().get(getIndex());
                        tampilkanDialogFotoBukti(p);
                    });
                    setGraphic(btnLihat);
                    setAlignment(Pos.CENTER);
                }
            }
        });

        colPetugas.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNamaPetugas()));

        tablePemeriksaan.setItems(pemeriksaanList);
    }

    private void tampilkanDialogFotoBukti(Pemeriksaan p) {
        if (p == null) return;

        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Foto Bukti Pemeriksaan / Pembersihan");
        dialog.setHeaderText("Benda Koleksi: " + p.getKodeKoleksi() + " - " + p.getNamaKoleksi());
        dialog.initModality(Modality.APPLICATION_MODAL);

        VBox content = new VBox(12);
        content.setPadding(new javafx.geometry.Insets(16));
        content.setAlignment(Pos.CENTER);

        ImageView imgView = new ImageView();
        imgView.setFitWidth(420);
        imgView.setFitHeight(300);
        imgView.setPreserveRatio(true);

        String pathStr = p.getFotoKondisi();
        boolean loaded = false;
        if (pathStr != null && !pathStr.trim().isEmpty()) {
            File f = new File(pathStr);
            if (f.exists()) {
                imgView.setImage(new Image(f.toURI().toString()));
                loaded = true;
            } else {
                java.io.InputStream is = getClass().getResourceAsStream("/" + pathStr);
                if (is != null) {
                    imgView.setImage(new Image(is));
                    loaded = true;
                }
            }
        }

        if (!loaded) {
            Label lblNoImg = new Label("⚠️ Berkas foto fisik tidak ditemukan pada direktori penyimpanan.");
            lblNoImg.setStyle("-fx-text-fill: #dc2626; -fx-font-size: 11px;");
            content.getChildren().add(lblNoImg);
        } else {
            content.getChildren().add(imgView);
        }

        VBox metaBox = new VBox(4);
        metaBox.setStyle("-fx-background-color: #f8fafc; -fx-padding: 10px; -fx-border-color: #e2e8f0; -fx-border-radius: 6px;");
        metaBox.getChildren().addAll(
                new Label("Petugas Konservator : " + p.getNamaPetugas()),
                new Label("Tanggal Pemeriksaan : " + DateUtil.formatIndonesian(p.getTanggalPemeriksaan())),
                new Label("Kondisi Hasil       : " + p.getKondisiHasil().getLabel()),
                new Label("Tindakan Konservasi : " + p.getTindakan()),
                new Label("Catatan Khusus      : " + (p.getCatatan() != null && !p.getCatatan().isEmpty() ? p.getCatatan() : "-")),
                new Label("Lokasi Berkas       : " + (p.getFotoKondisi() != null ? p.getFotoKondisi() : "-"))
        );

        content.getChildren().add(metaBox);
        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        dialog.showAndWait();
    }

    private void loadKoleksiComboBox() {
        try {
            List<Koleksi> all = koleksiService.getAllKoleksi();
            if (SessionManager.getInstance().hasSpesialisasi()) {
                com.museummate.model.KategoriKoleksi spec = SessionManager.getInstance().getKategoriSpesialisasi();
                if (spec != null) {
                    all = all.stream().filter(k -> k.getKategori() == spec).toList();
                }
            }
            cmbPilihKoleksi.setItems(FXCollections.observableArrayList(all));
        } catch (SQLException e) {
            AlertHelper.showError("Kesalahan", "Gagal memuat daftar koleksi: " + e.getMessage());
        }
    }

    public void loadAllRecentPemeriksaan() {
        try {
            List<Pemeriksaan> list = pemeriksaanService.getRecentPemeriksaan(100);
            pemeriksaanList.setAll(list);
            lblTotalCatatan.setText("Total: " + list.size() + " catatan riwayat pemeriksaan");
        } catch (SQLException e) {
            AlertHelper.showError("Kesalahan", "Gagal memuat riwayat pemeriksaan: " + e.getMessage());
        }
    }

    private void loadPemeriksaanByKoleksi(int idKoleksi) {
        try {
            List<Pemeriksaan> list = pemeriksaanService.getRiwayatByKoleksi(idKoleksi);
            pemeriksaanList.setAll(list);
            lblTotalCatatan.setText("Total: " + list.size() + " catatan untuk koleksi terpilih");
        } catch (SQLException e) {
            AlertHelper.showError("Kesalahan", "Gagal memuat riwayat pemeriksaan koleksi: " + e.getMessage());
        }
    }

    @FXML
    public void handleTampilkanSemua() {
        cmbPilihKoleksi.setValue(null);
        loadAllRecentPemeriksaan();
    }

    @FXML
    public void handleBukaFormCatat() {
        if (SessionManager.getInstance().isAdmin()) {
            AlertHelper.showWarning("Akses Ditolak", "Hanya Konservator yang berwenang mencatat hasil pemeriksaan fisik (UC-06).");
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/museummate/view/catat_pemeriksaan_dialog.fxml"));
            Parent root = loader.load();

            CatatPemeriksaanController controller = loader.getController();
            controller.setOnSuccessCallback(() -> {
                loadAllRecentPemeriksaan();
                loadKoleksiComboBox();
                com.museummate.util.DataSyncManager.notifyDataChanged();
            });

            Stage dialogStage = new Stage();
            dialogStage.setTitle("Catat Pemeriksaan Fisik Baru");
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(tablePemeriksaan.getScene().getWindow());
            dialogStage.setScene(new Scene(root));
            dialogStage.showAndWait();
        } catch (IOException e) {
            AlertHelper.showError("Kesalahan Dialog", "Gagal membuka form pencatatan: " + e.getMessage());
        }
    }
}
