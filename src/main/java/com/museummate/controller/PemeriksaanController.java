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
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.kordamp.ikonli.javafx.FontIcon;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * Controller untuk penelusuran riwayat pemeriksaan fisik (PRD F4).
 */
public class PemeriksaanController {

    private static final String PERIODE_SEMUA = "Semua Periode";
    private static final String PERIODE_MINGGU = "Minggu Ini (7 Hari)";
    private static final String PERIODE_BULAN = "Bulan Ini (30 Hari)";
    private static final String PERIODE_3_BULAN = "3 Bulan Terakhir";

    @FXML private Label lblPageTitle;
    @FXML private Label lblPageSubtitle;
    @FXML private Button btnBukaCatat;
    @FXML private ComboBox<String> cmbPeriode;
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

    // Panel Detail & Bukti Perawatan (Kanan)
    @FXML private VBox panelDetail;
    @FXML private Label lblDetailKode;
    @FXML private Label lblDetailKondisiBadge;
    @FXML private Label lblDetailNama;
    @FXML private Label lblDetailTanggal;
    @FXML private Label lblDetailPeriode;
    @FXML private ImageView imgDetailBukti;
    @FXML private Label lblDetailNoFoto;
    @FXML private Button btnPerbesarBukti;
    @FXML private Label lblDetailPetugas;
    @FXML private Label lblDetailTindakan;
    @FXML private Label lblDetailCatatan;
    @FXML private Label lblRiwayatTerkaitTitle;
    @FXML private VBox boxRiwayatTerkait;

    private final PemeriksaanService pemeriksaanService = new PemeriksaanService();
    private final KoleksiService koleksiService = new KoleksiService();
    private final ObservableList<Pemeriksaan> pemeriksaanList = FXCollections.observableArrayList();
    private List<Pemeriksaan> masterPemeriksaanList = new ArrayList<>();
    private Pemeriksaan selectedPemeriksaan;

    @FXML
    public void initialize() {
        setupRoleAccess();
        setupPeriodeComboBox();
        setupTableColumns();
        setupRowSelection();
        loadKoleksiComboBox();
        loadAllRecentPemeriksaan();
        com.museummate.util.DataSyncManager.registerListener(this::loadAllRecentPemeriksaan);

        cmbPilihKoleksi.valueProperty().addListener((obs, oldV, newV) -> {
            if (newV != null) {
                loadPemeriksaanByKoleksi(newV.getIdKoleksi());
            } else {
                loadAllRecentPemeriksaan();
            }
        });

        if (cmbPeriode != null) {
            cmbPeriode.valueProperty().addListener((obs, oldV, newV) -> applyPeriodeFilter());
        }
    }

    private void setupPeriodeComboBox() {
        if (cmbPeriode != null) {
            cmbPeriode.setItems(FXCollections.observableArrayList(
                    PERIODE_SEMUA,
                    PERIODE_MINGGU,
                    PERIODE_BULAN,
                    PERIODE_3_BULAN
            ));
            cmbPeriode.setValue(PERIODE_SEMUA);
        }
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
                lblPageSubtitle.setText("Penelusuran riwayat pemeriksaan, kegiatan pembersihan, dan bukti foto pasca perawatan koleksi.");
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
                    badge.getStyleClass().add(resolveBadgeClass(item));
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

    private void setupRowSelection() {
        tablePemeriksaan.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            tampilkanDetailPemeriksaan(newSelection);
        });

        tablePemeriksaan.setRowFactory(tv -> {
            TableRow<Pemeriksaan> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (!row.isEmpty()) {
                    Pemeriksaan item = row.getItem();
                    tampilkanDetailPemeriksaan(item);
                    if (event.getClickCount() == 2) {
                        tampilkanDialogFotoBukti(item);
                    }
                }
            });
            return row;
        });
    }

    private String resolveBadgeClass(String kondisiLabel) {
        if (kondisiLabel == null) return "badge-rendah";
        return switch (kondisiLabel.toLowerCase()) {
            case "rusak berat" -> "badge-kritis";
            case "rusak ringan" -> "badge-tinggi";
            case "cukup" -> "badge-sedang";
            default -> "badge-rendah";
        };
    }

    private String formatPeriodeRelatif(LocalDate tanggal) {
        if (tanggal == null) return "-";
        long hari = ChronoUnit.DAYS.between(tanggal, LocalDate.now());
        if (hari <= 0) return "Hari Ini";
        if (hari <= 7) return "Minggu Ini (" + hari + " hr lalu)";
        if (hari <= 30) return "Bulan Ini (" + hari + " hr lalu)";
        long bulan = Math.max(1, hari / 30);
        return bulan + " bulan lalu";
    }

    private Image loadImageFromPath(String pathStr) {
        if (pathStr == null || pathStr.trim().isEmpty()) return null;
        String cleanPath = pathStr.trim();
        File f = new File(cleanPath);
        if (f.exists() && f.isFile()) {
            return new Image(f.toURI().toString());
        }
        String resPath = cleanPath.startsWith("/") ? cleanPath : "/" + cleanPath;
        InputStream is = getClass().getResourceAsStream(resPath);
        if (is != null) {
            return new Image(is);
        }
        return null;
    }

    private String resolvePhotoPath(Pemeriksaan p) {
        if (p == null) return "";
        if (p.getFotoKondisi() != null && !p.getFotoKondisi().trim().isEmpty()) {
            return p.getFotoKondisi().trim();
        }
        try {
            Koleksi k = koleksiService.getKoleksiById(p.getIdKoleksi());
            if (k != null && k.getFotoPath() != null && !k.getFotoPath().trim().isEmpty()) {
                return k.getFotoPath().trim();
            }
        } catch (SQLException ignored) {}
        return "";
    }

    private void tampilkanDetailPemeriksaan(Pemeriksaan p) {
        this.selectedPemeriksaan = p;
        if (lblDetailKode == null) return;

        if (p == null) {
            lblDetailKode.setText("-");
            lblDetailNama.setText("Pilih salah satu baris riwayat di tabel untuk melihat rincian perawatan.");
            lblDetailTanggal.setText("-");
            lblDetailPeriode.setText("-");
            lblDetailPetugas.setText("-");
            lblDetailTindakan.setText("-");
            lblDetailCatatan.setText("-");
            lblDetailKondisiBadge.setVisible(false);
            imgDetailBukti.setImage(null);
            imgDetailBukti.setVisible(false);
            lblDetailNoFoto.setVisible(true);
            if (btnPerbesarBukti != null) btnPerbesarBukti.setDisable(true);
            if (boxRiwayatTerkait != null) boxRiwayatTerkait.getChildren().clear();
            return;
        }

        lblDetailKode.setText(p.getKodeKoleksi());
        lblDetailNama.setText(p.getNamaKoleksi());
        lblDetailTanggal.setText(DateUtil.formatIndonesian(p.getTanggalPemeriksaan()));
        lblDetailPeriode.setText(formatPeriodeRelatif(p.getTanggalPemeriksaan()));

        String kondisiText = p.getKondisiHasil() != null ? p.getKondisiHasil().getLabel() : "Baik";
        lblDetailKondisiBadge.setVisible(true);
        lblDetailKondisiBadge.setText(kondisiText.toUpperCase());
        lblDetailKondisiBadge.getStyleClass().removeAll("badge-kritis", "badge-tinggi", "badge-sedang", "badge-rendah");
        lblDetailKondisiBadge.getStyleClass().add(resolveBadgeClass(kondisiText));

        lblDetailPetugas.setText(p.getNamaPetugas() != null && !p.getNamaPetugas().isEmpty() ? p.getNamaPetugas() : "-");
        lblDetailTindakan.setText(p.getTindakan() != null && !p.getTindakan().isEmpty() ? p.getTindakan() : "-");
        lblDetailCatatan.setText(p.getCatatan() != null && !p.getCatatan().isEmpty() ? p.getCatatan() : "Tidak ada catatan tambahan.");

        // Muat foto bukti setelah perawatan
        String resolvedPath = resolvePhotoPath(p);
        Image img = loadImageFromPath(resolvedPath);
        if (img != null) {
            imgDetailBukti.setImage(img);
            imgDetailBukti.setVisible(true);
            lblDetailNoFoto.setVisible(false);
            if (btnPerbesarBukti != null) btnPerbesarBukti.setDisable(false);
        } else {
            imgDetailBukti.setImage(null);
            imgDetailBukti.setVisible(false);
            lblDetailNoFoto.setVisible(true);
            if (btnPerbesarBukti != null) btnPerbesarBukti.setDisable(true);
        }

        // Muat kronologi riwayat perawatan lain untuk koleksi ini
        renderRiwayatTerkait(p);
    }

    private void renderRiwayatTerkait(Pemeriksaan current) {
        if (boxRiwayatTerkait == null || current == null) return;
        boxRiwayatTerkait.getChildren().clear();

        try {
            List<Pemeriksaan> history = pemeriksaanService.getRiwayatByKoleksi(current.getIdKoleksi());
            if (lblRiwayatTerkaitTitle != null) {
                lblRiwayatTerkaitTitle.setText("Riwayat Perawatan Koleksi Ini (" + history.size() + " catatan)");
            }
            if (history.isEmpty()) {
                Label empty = new Label("Belum ada riwayat lain untuk koleksi ini.");
                empty.setStyle("-fx-text-fill: #94a3b8; -fx-font-size: 11px;");
                boxRiwayatTerkait.getChildren().add(empty);
                return;
            }

            int maxShow = Math.min(history.size(), 5);
            for (int i = 0; i < maxShow; i++) {
                Pemeriksaan item = history.get(i);
                boolean isCurrent = item.getIdPemeriksaan() == current.getIdPemeriksaan();

                VBox card = new VBox(3);
                card.setStyle(isCurrent
                        ? "-fx-background-color: #eef2f7; -fx-border-color: #1a2744; -fx-border-width: 1px; -fx-border-radius: 8px; -fx-background-radius: 8px; -fx-padding: 7px 10px; -fx-cursor: hand;"
                        : "-fx-background-color: #ffffff; -fx-border-color: #e2e8f0; -fx-border-width: 1px; -fx-border-radius: 8px; -fx-background-radius: 8px; -fx-padding: 7px 10px; -fx-cursor: hand;");

                HBox top = new HBox(6);
                top.setAlignment(Pos.CENTER_LEFT);
                Label lblTgl = new Label(DateUtil.formatIndonesian(item.getTanggalPemeriksaan()));
                lblTgl.setStyle("-fx-font-size: 11px; -fx-font-weight: 700; -fx-text-fill: #1a2744;");

                Region sp = new Region();
                HBox.setHgrow(sp, Priority.ALWAYS);

                Label lblSts = new Label(item.getKondisiHasil().getLabel());
                lblSts.setStyle("-fx-font-size: 10px; -fx-font-weight: 700; -fx-text-fill: #475569;");
                top.getChildren().addAll(lblTgl, sp, lblSts);

                Label lblTind = new Label(item.getTindakan());
                lblTind.setWrapText(true);
                lblTind.setStyle("-fx-font-size: 11px; -fx-text-fill: #334155;");

                card.getChildren().addAll(top, lblTind);
                card.setOnMouseClicked(e -> tampilkanDetailPemeriksaan(item));
                boxRiwayatTerkait.getChildren().add(card);
            }
        } catch (SQLException ignored) {}
    }

    @FXML
    public void handlePerbesarBukti() {
        if (selectedPemeriksaan != null) {
            tampilkanDialogFotoBukti(selectedPemeriksaan);
        }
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
        imgView.setFitWidth(460);
        imgView.setFitHeight(320);
        imgView.setPreserveRatio(true);

        String pathStr = resolvePhotoPath(p);
        Image img = loadImageFromPath(pathStr);

        if (img == null) {
            Label lblNoImg = new Label("Berkas foto bukti fisik tidak ditemukan pada direktori penyimpanan.");
            lblNoImg.setStyle("-fx-text-fill: #dc2626; -fx-font-size: 11.5px;");
            content.getChildren().add(lblNoImg);
        } else {
            imgView.setImage(img);
            content.getChildren().add(imgView);
        }

        VBox metaBox = new VBox(4);
        metaBox.setStyle("-fx-background-color: #faf8f5; -fx-padding: 12px; -fx-border-color: #e7e2d8; -fx-border-radius: 8px; -fx-background-radius: 8px;");
        Label lblTindakanMeta = new Label("Tindakan Konservasi : " + p.getTindakan());
        lblTindakanMeta.setWrapText(true);
        Label lblCatatanMeta = new Label("Catatan Khusus      : " + (p.getCatatan() != null && !p.getCatatan().isEmpty() ? p.getCatatan() : "-"));
        lblCatatanMeta.setWrapText(true);
        metaBox.getChildren().addAll(
                new Label("Petugas Konservator : " + p.getNamaPetugas()),
                new Label("Tanggal Pemeriksaan : " + DateUtil.formatIndonesian(p.getTanggalPemeriksaan()) + " (" + formatPeriodeRelatif(p.getTanggalPemeriksaan()) + ")"),
                new Label("Kondisi Hasil       : " + p.getKondisiHasil().getLabel()),
                lblTindakanMeta,
                lblCatatanMeta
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
            List<Pemeriksaan> all = pemeriksaanService.getRecentPemeriksaan(100);
            if (SessionManager.getInstance().hasSpesialisasi()) {
                com.museummate.model.KategoriKoleksi spec = SessionManager.getInstance().getKategoriSpesialisasi();
                if (spec != null) {
                    all = all.stream().filter(p -> p.getKategoriKoleksi() == spec).toList();
                }
            }
            masterPemeriksaanList = all;
            applyPeriodeFilter();
        } catch (SQLException e) {
            AlertHelper.showError("Kesalahan", "Gagal memuat riwayat pemeriksaan: " + e.getMessage());
        }
    }

    private void loadPemeriksaanByKoleksi(int idKoleksi) {
        try {
            masterPemeriksaanList = pemeriksaanService.getRiwayatByKoleksi(idKoleksi);
            applyPeriodeFilter();
        } catch (SQLException e) {
            AlertHelper.showError("Kesalahan", "Gagal memuat riwayat pemeriksaan koleksi: " + e.getMessage());
        }
    }

    private void applyPeriodeFilter() {
        String periode = (cmbPeriode != null && cmbPeriode.getValue() != null) ? cmbPeriode.getValue() : PERIODE_SEMUA;
        LocalDate today = LocalDate.now();

        List<Pemeriksaan> filtered = masterPemeriksaanList.stream().filter(p -> {
            if (p.getTanggalPemeriksaan() == null) return PERIODE_SEMUA.equals(periode);
            long days = ChronoUnit.DAYS.between(p.getTanggalPemeriksaan(), today);
            return switch (periode) {
                case PERIODE_MINGGU -> days >= 0 && days <= 7;
                case PERIODE_BULAN -> days >= 0 && days <= 30;
                case PERIODE_3_BULAN -> days >= 0 && days <= 90;
                default -> true;
            };
        }).toList();

        pemeriksaanList.setAll(filtered);
        lblTotalCatatan.setText("Total: " + filtered.size() + " catatan");

        if (!filtered.isEmpty()) {
            tablePemeriksaan.getSelectionModel().selectFirst();
            tampilkanDetailPemeriksaan(filtered.get(0));
        } else {
            tampilkanDetailPemeriksaan(null);
        }
    }

    @FXML
    public void handleTampilkanSemua() {
        if (cmbPeriode != null) {
            cmbPeriode.setValue(PERIODE_SEMUA);
        }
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
