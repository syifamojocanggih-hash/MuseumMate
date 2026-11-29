package com.museummate.controller;

import com.museummate.model.JadwalPerawatan;
import com.museummate.model.StatusJadwal;
import com.museummate.service.JadwalService;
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
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/**
 * Controller untuk pengelolaan jadwal perawatan museum (PRD F5).
 */
public class JadwalController {

    @FXML private HBox boxAlertTerlambat;
    @FXML private Label lblAlertTerlambatText;

    @FXML private Button btnTambahJadwal;
    @FXML private Button btnUbah;
    @FXML private Button btnSelesai;
    @FXML private Button btnBatal;
    @FXML private Button btnHapus;

    @FXML private TableView<JadwalPerawatan> tableJadwal;
    @FXML private TableColumn<JadwalPerawatan, String> colTanggalRencana;
    @FXML private TableColumn<JadwalPerawatan, String> colStatusVisual;
    @FXML private TableColumn<JadwalPerawatan, String> colKode;
    @FXML private TableColumn<JadwalPerawatan, String> colNama;
    @FXML private TableColumn<JadwalPerawatan, String> colKegiatan;
    @FXML private TableColumn<JadwalPerawatan, String> colKeterangan;

    private final JadwalService jadwalService = new JadwalService();
    private final ObservableList<JadwalPerawatan> jadwalList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        setupRoleAccess();
        setupTableColumns();
        loadDataJadwal();
        com.museummate.util.DataSyncManager.registerListener(this::loadDataJadwal);
    }

    private void setupRoleAccess() {
        boolean isAdmin = SessionManager.getInstance().isAdmin();
        boolean isKonservator = !isAdmin && SessionManager.getInstance().isLoggedIn();
        btnTambahJadwal.setVisible(isAdmin);
        btnTambahJadwal.setManaged(isAdmin);
        btnUbah.setVisible(isAdmin);
        btnUbah.setManaged(isAdmin);
        btnSelesai.setVisible(isKonservator);
        btnSelesai.setManaged(isKonservator);
        btnBatal.setVisible(isAdmin);
        btnBatal.setManaged(isAdmin);
        btnHapus.setVisible(isAdmin);
        btnHapus.setManaged(isAdmin);
    }

    private void setupTableColumns() {
        colTanggalRencana.setCellValueFactory(c -> new SimpleStringProperty(DateUtil.formatIndonesian(c.getValue().getTanggalRencana())));
        colKode.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getKodeKoleksi()));
        colNama.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNamaKoleksi()));
        colKegiatan.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getKegiatan()));
        colKeterangan.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getKeterangan()));

        colStatusVisual.setCellValueFactory(c -> {
            JadwalPerawatan j = c.getValue();
            if (j.isTerlambat()) {
                return new SimpleStringProperty("TERLAMBAT");
            }
            return new SimpleStringProperty(j.getStatus().getLabel().toUpperCase());
        });

        // Visual highlight pill terlambat / status (PRD F5)
        colStatusVisual.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    Label badge = new Label(item.toUpperCase());
                    if ("TERLAMBAT".equalsIgnoreCase(item)) {
                        badge.getStyleClass().add("badge-terlambat");
                    } else if ("SELESAI".equalsIgnoreCase(item)) {
                        badge.getStyleClass().add("badge-selesai");
                    } else if ("DIBATALKAN".equalsIgnoreCase(item)) {
                        badge.getStyleClass().add("badge-batal");
                    } else {
                        badge.getStyleClass().add("badge-rencana");
                    }
                    setText(null);
                    setGraphic(badge);
                    setAlignment(Pos.CENTER);
                }
            }
        });

        tableJadwal.setRowFactory(tv -> {
            javafx.scene.control.TableRow<JadwalPerawatan> row = new javafx.scene.control.TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && (!row.isEmpty()) && SessionManager.getInstance().isAdmin()) {
                    handleUbahJadwal();
                }
            });
            return row;
        });

        tableJadwal.setItems(jadwalList);
    }

    public void loadDataJadwal() {
        try {
            List<JadwalPerawatan> list = jadwalService.getAllJadwal();
            if (SessionManager.getInstance().hasSpesialisasi()) {
                com.museummate.model.KategoriKoleksi spec = SessionManager.getInstance().getKategoriSpesialisasi();
                if (spec != null) {
                    list = list.stream().filter(j -> j.getKategoriKoleksi() == spec).toList();
                }
            }
            jadwalList.setAll(list);

            long terlambat = list.stream().filter(JadwalPerawatan::isTerlambat).count();
            if (terlambat > 0) {
                boxAlertTerlambat.setVisible(true);
                boxAlertTerlambat.setManaged(true);
                lblAlertTerlambatText.setText("Terdapat " + terlambat + " jadwal perawatan yang telah melewati batas waktu (TERLAMBAT).");
            } else {
                boxAlertTerlambat.setVisible(false);
                boxAlertTerlambat.setManaged(false);
            }
        } catch (SQLException e) {
            AlertHelper.showError("Kesalahan Data", "Gagal memuat jadwal: " + e.getMessage());
        }
    }

    @FXML
    public void handleTambahJadwal() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/museummate/view/tambah_jadwal_dialog.fxml"));
            Parent root = loader.load();

            TambahJadwalController controller = loader.getController();
            controller.setOnSuccessCallback(() -> {
                loadDataJadwal();
                com.museummate.util.DataSyncManager.notifyDataChanged();
            });

            Stage dialogStage = new Stage();
            dialogStage.setTitle("Susun Jadwal Perawatan Baru");
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(tableJadwal.getScene().getWindow());
            dialogStage.setScene(new Scene(root));
            dialogStage.showAndWait();
        } catch (IOException e) {
            AlertHelper.showError("Kesalahan Dialog", "Gagal membuka form jadwal: " + e.getMessage());
        }
    }

    @FXML
    public void handleUbahJadwal() {
        JadwalPerawatan selected = tableJadwal.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showWarning("Peringatan", "Pilih salah satu jadwal perawatan yang ingin diubah.");
            return;
        }

        if (selected.getStatus() == StatusJadwal.SELESAI) {
            AlertHelper.showWarning("Tidak Dapat Diubah", 
                    "Jadwal perawatan yang telah berstatus 'SELESAI' merupakan riwayat tindakan yang sudah tuntas dan tidak dapat diedit kembali.");
            return;
        }
        if (selected.getStatus() == StatusJadwal.DIBATALKAN) {
            AlertHelper.showWarning("Tidak Dapat Diubah", 
                    "Jadwal perawatan yang telah berstatus 'DIBATALKAN' tidak dapat diedit kembali. Silakan buat jadwal baru jika diperlukan.");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/museummate/view/tambah_jadwal_dialog.fxml"));
            Parent root = loader.load();

            TambahJadwalController controller = loader.getController();
            controller.setJadwalToEdit(selected);
            controller.setOnSuccessCallback(() -> {
                loadDataJadwal();
                com.museummate.util.DataSyncManager.notifyDataChanged();
            });

            Stage dialogStage = new Stage();
            dialogStage.setTitle("Ubah Jadwal Perawatan Koleksi");
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(tableJadwal.getScene().getWindow());
            dialogStage.setScene(new Scene(root));
            dialogStage.showAndWait();
        } catch (IOException e) {
            AlertHelper.showError("Kesalahan Dialog", "Gagal membuka form edit jadwal: " + e.getMessage());
        }
    }

    @FXML
    public void handleTandaiSelesai() {
        if (SessionManager.getInstance().isAdmin()) {
            AlertHelper.showWarning("Akses Ditolak", "Hanya Konservator yang dapat menyelesaikan perawatan dan mencatat bukti pemeriksaan.");
            return;
        }

        JadwalPerawatan selected = tableJadwal.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showWarning("Peringatan", "Pilih salah satu jadwal perawatan yang akan diselesaikan.");
            return;
        }

        if (selected.getStatus() == StatusJadwal.SELESAI) {
            AlertHelper.showWarning("Sudah Selesai", "Jadwal perawatan ini sudah berstatus SELESAI.");
            return;
        }
        if (selected.getStatus() == StatusJadwal.DIBATALKAN) {
            AlertHelper.showWarning("Sudah Dibatalkan", "Jadwal perawatan yang telah dibatalkan tidak dapat diselesaikan.");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/museummate/view/catat_pemeriksaan_dialog.fxml"));
            Parent root = loader.load();

            CatatPemeriksaanController controller = loader.getController();
            controller.setJadwalTarget(selected);
            controller.setOnSuccessCallback(() -> {
                loadDataJadwal();
                com.museummate.util.DataSyncManager.notifyDataChanged();
            });

            Stage dialogStage = new Stage();
            dialogStage.setTitle("Selesaikan Jadwal & Catat Bukti Pemeriksaan");
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(tableJadwal.getScene().getWindow());
            dialogStage.setScene(new Scene(root));
            dialogStage.showAndWait();
        } catch (IOException e) {
            AlertHelper.showError("Kesalahan Dialog", "Gagal membuka form pencatatan bukti pemeriksaan: " + e.getMessage());
        }
    }

    @FXML
    public void handleBatalkanJadwal() {
        JadwalPerawatan selected = tableJadwal.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showWarning("Peringatan", "Pilih salah satu jadwal perawatan.");
            return;
        }

        try {
            jadwalService.ubahStatus(selected.getIdJadwal(), StatusJadwal.DIBATALKAN);
            com.museummate.service.LogAktivitasService.catat("UBAH", "jadwal_perawatan", 
                    "Membatalkan jadwal perawatan ID #" + selected.getIdJadwal() + " (" + selected.getNamaKoleksi() + ")");
            AlertHelper.showInfo("Sukses", "Jadwal berhasil dibatalkan.");
            loadDataJadwal();
            com.museummate.util.DataSyncManager.notifyDataChanged();
        } catch (SQLException e) {
            AlertHelper.showError("Kesalahan", "Gagal memperbarui status: " + e.getMessage());
        }
    }

    @FXML
    public void handleHapusJadwal() {
        JadwalPerawatan selected = tableJadwal.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showWarning("Peringatan", "Pilih jadwal yang ingin dihapus.");
            return;
        }

        boolean konfirmasi = AlertHelper.showConfirmation("Konfirmasi Hapus", "Hapus Jadwal Perawatan",
                "Apakah Anda yakin ingin menghapus jadwal untuk '" + selected.getNamaKoleksi() + "'?");
        if (konfirmasi) {
            try {
                jadwalService.hapusJadwal(selected.getIdJadwal());
                com.museummate.service.LogAktivitasService.catat("HAPUS", "jadwal_perawatan", 
                        "Menghapus jadwal perawatan ID #" + selected.getIdJadwal() + " (" + selected.getNamaKoleksi() + ")");
                AlertHelper.showInfo("Sukses", "Jadwal perawatan berhasil dihapus.");
                loadDataJadwal();
                com.museummate.util.DataSyncManager.notifyDataChanged();
            } catch (SQLException e) {
                AlertHelper.showError("Kesalahan", "Gagal menghapus jadwal: " + e.getMessage());
            }
        }
    }
}
