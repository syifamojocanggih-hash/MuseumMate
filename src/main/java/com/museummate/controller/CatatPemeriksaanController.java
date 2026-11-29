package com.museummate.controller;

import com.museummate.model.JadwalPerawatan;
import com.museummate.model.Koleksi;
import com.museummate.model.KondisiKoleksi;
import com.museummate.model.Pemeriksaan;
import com.museummate.model.StatusJadwal;
import com.museummate.service.JadwalService;
import com.museummate.service.KoleksiService;
import com.museummate.service.PemeriksaanService;
import com.museummate.util.AlertHelper;
import com.museummate.util.SessionManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Controller untuk dialog pencatatan pemeriksaan fisik koleksi (PRD F4).
 */
public class CatatPemeriksaanController {

    @FXML private TextField txtCariKoleksi;
    @FXML private ComboBox<Koleksi> cmbKoleksi;
    @FXML private DatePicker dpTanggal;
    @FXML private ComboBox<KondisiKoleksi> cmbKondisiHasil;
    @FXML private TextField txtTindakan;
    @FXML private TextArea txtCatatan;

    @FXML private ImageView imgPreviewFoto;
    @FXML private Label lblNoFotoPlaceholder;
    @FXML private Button btnPilihFoto;
    @FXML private Button btnHapusFoto;
    @FXML private Label lblNamaFileFoto;
    @FXML private Label lblFotoError;
    @FXML private Button btnSimpan;

    private File selectedFotoFile;

    private final PemeriksaanService pemeriksaanService = new PemeriksaanService();
    private final KoleksiService koleksiService = new KoleksiService();
    private final JadwalService jadwalService = new JadwalService();
    private JadwalPerawatan jadwalTarget;
    private final ObservableList<Koleksi> masterKoleksiList = FXCollections.observableArrayList();
    private FilteredList<Koleksi> filteredKoleksiList;
    private Runnable onSuccessCallback;

    @FXML
    public void initialize() {
        dpTanggal.setValue(LocalDate.now());
        cmbKondisiHasil.getItems().addAll(KondisiKoleksi.values());
        cmbKondisiHasil.setValue(KondisiKoleksi.BAIK);

        filteredKoleksiList = new FilteredList<>(masterKoleksiList, p -> true);
        cmbKoleksi.setItems(filteredKoleksiList);

        if (txtCariKoleksi != null) {
            txtCariKoleksi.textProperty().addListener((obs, oldVal, newVal) -> {
                filteredKoleksiList.setPredicate(k -> {
                    if (newVal == null || newVal.trim().isEmpty()) return true;
                    String q = newVal.toLowerCase().trim();
                    return (k.getKodeRegistrasi() != null && k.getKodeRegistrasi().toLowerCase().contains(q)) ||
                           (k.getNama() != null && k.getNama().toLowerCase().contains(q));
                });
                if (!filteredKoleksiList.isEmpty()) {
                    cmbKoleksi.setValue(filteredKoleksiList.get(0));
                }
            });
        }

        try {
            List<Koleksi> list = koleksiService.getAllKoleksi();
            if (SessionManager.getInstance().hasSpesialisasi()) {
                com.museummate.model.KategoriKoleksi spec = SessionManager.getInstance().getKategoriSpesialisasi();
                if (spec != null) {
                    list = list.stream().filter(k -> k.getKategori() == spec).toList();
                }
            }
            masterKoleksiList.setAll(list);
            if (!filteredKoleksiList.isEmpty()) {
                cmbKoleksi.setValue(filteredKoleksiList.get(0));
            }
        } catch (SQLException e) {
            AlertHelper.showError("Kesalahan", "Gagal memuat koleksi: " + e.getMessage());
        }
    }

    public void setKoleksiTarget(Koleksi target) {
        if (target != null) {
            if (txtCariKoleksi != null) {
                txtCariKoleksi.setText(target.getKodeRegistrasi());
                txtCariKoleksi.setDisable(true);
            }
            cmbKoleksi.setValue(target);
            cmbKoleksi.setDisable(true);
            cmbKondisiHasil.setValue(target.getKondisi());
        }
    }

    public void setJadwalTarget(JadwalPerawatan jadwal) {
        this.jadwalTarget = jadwal;
        if (jadwal != null) {
            for (Koleksi k : masterKoleksiList) {
                if (k.getIdKoleksi() == jadwal.getIdKoleksi()) {
                    setKoleksiTarget(k);
                    break;
                }
            }
            if (jadwal.getKegiatan() != null && !jadwal.getKegiatan().isBlank()) {
                txtTindakan.setText(jadwal.getKegiatan());
            }
            if (jadwal.getKeterangan() != null && !jadwal.getKeterangan().isBlank()) {
                txtCatatan.setText("Penyelesaian agenda jadwal: " + jadwal.getKeterangan());
            }
        }
    }

    public void setOnSuccessCallback(Runnable callback) {
        this.onSuccessCallback = callback;
    }

    @FXML
    public void handlePilihFoto() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Pilih Foto Bukti Pembersihan / Pemeriksaan");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Berkas Gambar (*.jpg, *.jpeg, *.png)", "*.jpg", "*.jpeg", "*.png"),
                new FileChooser.ExtensionFilter("Semua Berkas (*.*)", "*.*")
        );
        File file = fileChooser.showOpenDialog(btnPilihFoto.getScene().getWindow());
        if (file != null) {
            this.selectedFotoFile = file;
            updateFotoPreview();
        }
    }

    @FXML
    public void handleHapusFoto() {
        this.selectedFotoFile = null;
        updateFotoPreview();
    }

    private void updateFotoPreview() {
        if (selectedFotoFile != null && selectedFotoFile.exists()) {
            try {
                Image img = new Image(selectedFotoFile.toURI().toString(), 140, 140, true, true);
                if (imgPreviewFoto != null) imgPreviewFoto.setImage(img);
                if (lblNoFotoPlaceholder != null) lblNoFotoPlaceholder.setVisible(false);
                if (lblNamaFileFoto != null) {
                    lblNamaFileFoto.setText(selectedFotoFile.getName() + " (" + (selectedFotoFile.length() / 1024) + " KB)");
                    lblNamaFileFoto.setStyle("-fx-text-fill: #16a34a; -fx-font-weight: bold; -fx-font-size: 11px;");
                }
                if (lblFotoError != null) lblFotoError.setVisible(false);
                if (btnHapusFoto != null) btnHapusFoto.setVisible(true);
                if (btnSimpan != null) btnSimpan.setDisable(false);
            } catch (Exception e) {
                AlertHelper.showError("Gagal Membaca Gambar", "Berkas foto tidak dapat dimuat: " + e.getMessage());
            }
        } else {
            if (imgPreviewFoto != null) imgPreviewFoto.setImage(null);
            if (lblNoFotoPlaceholder != null) lblNoFotoPlaceholder.setVisible(true);
            if (lblNamaFileFoto != null) {
                lblNamaFileFoto.setText("Belum ada berkas foto dipilih (Format: JPG, JPEG, PNG)");
                lblNamaFileFoto.setStyle("-fx-text-fill: #64748b; -fx-font-size: 11px;");
            }
            if (lblFotoError != null) lblFotoError.setVisible(true);
            if (btnHapusFoto != null) btnHapusFoto.setVisible(false);
            if (btnSimpan != null) btnSimpan.setDisable(true);
        }
    }

    @FXML
    public void handleSimpan() {
        Koleksi selected = cmbKoleksi.getValue();
        if (selected == null) {
            AlertHelper.showWarning("Validasi", "Koleksi yang diperiksa wajib dipilih.");
            return;
        }

        LocalDate tgl = dpTanggal.getValue();
        if (tgl == null) {
            AlertHelper.showWarning("Validasi", "Tanggal pemeriksaan wajib diisi.");
            return;
        }

        if (tgl.isAfter(LocalDate.now())) {
            AlertHelper.showWarning("Validasi", "Tanggal pemeriksaan tidak boleh di masa depan.");
            return;
        }

        KondisiKoleksi kondisi = cmbKondisiHasil.getValue();
        if (kondisi == null) {
            AlertHelper.showWarning("Validasi", "Kondisi hasil pemeriksaan wajib ditentukan.");
            return;
        }

        String tindakan = txtTindakan.getText();
        if (tindakan == null || tindakan.trim().isEmpty()) {
            AlertHelper.showWarning("Validasi", "Tindakan pemeriksaan wajib diisi.");
            return;
        }

        if (selectedFotoFile == null || !selectedFotoFile.exists()) {
            AlertHelper.showWarning("Validasi Foto Bukti", "Foto bukti pembersihan/pemeriksaan fisik wajib dilampirkan.");
            if (btnSimpan != null) btnSimpan.setDisable(true);
            return;
        }

        if (!SessionManager.getInstance().isLoggedIn() || SessionManager.getInstance().getCurrentUser() == null) {
            AlertHelper.showError("Sesi Tidak Valid", "Sesi Anda tidak aktif atau telah berakhir. Silakan login kembali ke sistem.");
            throw new IllegalStateException("Pengguna tidak terautentikasi saat mencatat pemeriksaan.");
        }

        try {
            // Salin foto ke direktori terstruktur lokal: data/foto_pemeriksaan/{id_koleksi}/{timestamp}_{nama}
            String ext = "";
            String origName = selectedFotoFile.getName();
            int dotIdx = origName.lastIndexOf('.');
            if (dotIdx > 0) {
                ext = origName.substring(dotIdx);
            }
            long timestamp = System.currentTimeMillis();
            File targetDir = new File("data/foto_pemeriksaan/" + selected.getIdKoleksi());
            if (!targetDir.exists()) {
                targetDir.mkdirs();
            }
            String targetRelPath = "data/foto_pemeriksaan/" + selected.getIdKoleksi() + "/" + timestamp + (ext.isEmpty() ? ".jpg" : ext);
            File destFile = new File(targetRelPath);
            Files.copy(selectedFotoFile.toPath(), destFile.toPath(), StandardCopyOption.REPLACE_EXISTING);

            Pemeriksaan p = new Pemeriksaan(
                    selected.getIdKoleksi(),
                    SessionManager.getInstance().getCurrentUser().getIdPengguna(),
                    tgl,
                    kondisi,
                    tindakan.trim(),
                    txtCatatan.getText() != null ? txtCatatan.getText().trim() : ""
            );
            p.setFotoKondisi(targetRelPath);

            pemeriksaanService.catatPemeriksaan(p);
            com.museummate.service.LogAktivitasService.catat("TAMBAH", "pemeriksaan", 
                    "Mencatat pemeriksaan koleksi: " + selected.getKodeRegistrasi() + " - " + selected.getNama() + 
                    " (Kondisi baru: " + kondisi.getLabel() + ", Bukti foto: " + destFile.getName() + ")");

            if (jadwalTarget != null) {
                jadwalService.ubahStatus(jadwalTarget.getIdJadwal(), StatusJadwal.SELESAI);
                com.museummate.service.LogAktivitasService.catat("UBAH", "jadwal_perawatan",
                        "Menandai SELESAI jadwal perawatan ID #" + jadwalTarget.getIdJadwal() + " (" + selected.getKodeRegistrasi() + ") beserta bukti pemeriksaan.");
                AlertHelper.showInfo("Sukses", "Jadwal perawatan ditandai SELESAI, foto bukti & riwayat pemeriksaan berhasil dicatat.");
            } else {
                AlertHelper.showInfo("Sukses", "Pemeriksaan dan foto bukti berhasil dicatat dan kondisi koleksi telah diperbarui.");
            }
            com.museummate.util.DataSyncManager.notifyDataChanged();

            if (onSuccessCallback != null) {
                onSuccessCallback.run();
            }

            tutupDialog();
        } catch (Exception e) {
            AlertHelper.showError("Kesalahan", "Gagal menyimpan pemeriksaan: " + e.getMessage());
        }
    }

    @FXML
    public void handleBatal() {
        tutupDialog();
    }

    private void tutupDialog() {
        Stage stage = (Stage) cmbKoleksi.getScene().getWindow();
        stage.close();
    }
}
