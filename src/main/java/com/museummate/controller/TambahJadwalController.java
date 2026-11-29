package com.museummate.controller;

import com.museummate.model.JadwalPerawatan;
import com.museummate.model.Koleksi;
import com.museummate.service.JadwalService;
import com.museummate.service.KoleksiService;
import com.museummate.util.AlertHelper;
import com.museummate.util.DateUtil;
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
import javafx.stage.Stage;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Controller untuk form input jadwal perawatan baru (PRD F5).
 */
public class TambahJadwalController {

    @FXML private Label lblDialogTitle;
    @FXML private Label lblDialogSubtitle;
    @FXML private TextField txtCariKoleksi;
    @FXML private ComboBox<Koleksi> cmbKoleksi;
    @FXML private DatePicker dpTanggalRencana;
    @FXML private TextField txtKegiatan;
    @FXML private TextArea txtKeterangan;
    @FXML private Button btnSimpan;

    private JadwalPerawatan jadwalToEdit;
    private final JadwalService jadwalService = new JadwalService();
    private final KoleksiService koleksiService = new KoleksiService();
    private final ObservableList<Koleksi> masterKoleksiList = FXCollections.observableArrayList();
    private FilteredList<Koleksi> filteredKoleksiList;
    private Runnable onSuccessCallback;

    @FXML
    public void initialize() {
        dpTanggalRencana.setValue(LocalDate.now().plusDays(7));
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
            AlertHelper.showError("Kesalahan", "Gagal memuat daftar koleksi: " + e.getMessage());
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
        }
    }

    public void setJadwalToEdit(JadwalPerawatan j) {
        this.jadwalToEdit = j;
        if (j != null) {
            if (lblDialogTitle != null) {
                lblDialogTitle.setText("Ubah Jadwal Perawatan Koleksi");
            }
            if (lblDialogSubtitle != null) {
                lblDialogSubtitle.setText("Perbarui rencana tanggal, kegiatan, atau keterangan agenda perawatan.");
            }
            if (btnSimpan != null) {
                btnSimpan.setText("Perbarui Jadwal");
            }

            if (j.getTanggalRencana() != null) {
                dpTanggalRencana.setValue(j.getTanggalRencana());
            }
            if (j.getKegiatan() != null) {
                txtKegiatan.setText(j.getKegiatan());
            }
            if (j.getKeterangan() != null) {
                txtKeterangan.setText(j.getKeterangan());
            }

            if (txtCariKoleksi != null && j.getKodeKoleksi() != null) {
                txtCariKoleksi.setText(j.getKodeKoleksi());
            }

            for (Koleksi k : masterKoleksiList) {
                if (k.getIdKoleksi() == j.getIdKoleksi()) {
                    cmbKoleksi.setValue(k);
                    break;
                }
            }
        }
    }

    public void setOnSuccessCallback(Runnable callback) {
        this.onSuccessCallback = callback;
    }

    @FXML
    public void handleSimpan() {
        Koleksi selected = cmbKoleksi.getValue();
        if (selected == null) {
            AlertHelper.showWarning("Validasi", "Koleksi target wajib dipilih.");
            return;
        }

        LocalDate tgl = dpTanggalRencana.getValue();
        if (tgl == null) {
            AlertHelper.showWarning("Validasi", "Tanggal rencana wajib diisi.");
            return;
        }

        if (tgl.isBefore(LocalDate.now())) {
            boolean lanjut = AlertHelper.showConfirmation(
                    "Konfirmasi Tanggal Lampau",
                    "Tanggal Rencana di Masa Lalu",
                    "Tanggal rencana perawatan yang dipilih (" + DateUtil.formatIndonesian(tgl) + 
                    ") berada di masa lalu.\nJadwal ini akan langsung berstatus 'Terlambat' (Overdue).\nApakah Anda yakin ingin tetap menyimpannya?"
            );
            if (!lanjut) {
                return;
            }
        }

        String kegiatan = txtKegiatan.getText();
        if (kegiatan == null || kegiatan.trim().isEmpty()) {
            AlertHelper.showWarning("Validasi", "Nama kegiatan perawatan wajib diisi.");
            return;
        }

        try {
            if (jadwalToEdit != null) {
                jadwalToEdit.setIdKoleksi(selected.getIdKoleksi());
                jadwalToEdit.setTanggalRencana(tgl);
                jadwalToEdit.setKegiatan(kegiatan.trim());
                jadwalToEdit.setKeterangan(txtKeterangan.getText() != null ? txtKeterangan.getText().trim() : "");

                jadwalService.ubahJadwal(jadwalToEdit);
                com.museummate.service.LogAktivitasService.catat("UBAH", "jadwal_perawatan", 
                        "Memperbarui jadwal perawatan ID #" + jadwalToEdit.getIdJadwal() + " (" + selected.getKodeRegistrasi() + "): " + kegiatan.trim());
                AlertHelper.showInfo("Sukses", "Jadwal perawatan berhasil diperbarui.");
            } else {
                JadwalPerawatan j = new JadwalPerawatan(
                        selected.getIdKoleksi(),
                        tgl,
                        kegiatan.trim(),
                        txtKeterangan.getText() != null ? txtKeterangan.getText().trim() : ""
                );

                jadwalService.tambahJadwal(j);
                com.museummate.service.LogAktivitasService.catat("TAMBAH", "jadwal_perawatan", 
                        "Menambahkan jadwal perawatan untuk " + selected.getKodeRegistrasi() + " (" + selected.getNama() + "): " + kegiatan.trim());
                AlertHelper.showInfo("Sukses", "Jadwal perawatan berhasil disimpan.");
            }

            com.museummate.util.DataSyncManager.notifyDataChanged();

            if (onSuccessCallback != null) {
                onSuccessCallback.run();
            }

            tutupDialog();
        } catch (Exception e) {
            AlertHelper.showError("Kesalahan", "Gagal menyimpan jadwal: " + e.getMessage());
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
