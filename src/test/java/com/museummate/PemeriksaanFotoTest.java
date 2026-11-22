package com.museummate;

import com.museummate.dao.PemeriksaanDAO;
import com.museummate.model.KondisiKoleksi;
import com.museummate.model.Pemeriksaan;
import com.museummate.service.PemeriksaanService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class PemeriksaanFotoTest {

    @Test
    @DisplayName("Pemeriksaan tanpa foto bukti harus gagal disimpan (Exception dilempar)")
    void testPemeriksaanTanpaFotoHarusGagal() {
        PemeriksaanService service = new PemeriksaanService();

        Pemeriksaan pTanpaFoto = new Pemeriksaan(
                1, 1, LocalDate.now(), KondisiKoleksi.BAIK, "Pembersihan silika gel", "Kondisi stabil"
        );
        pTanpaFoto.setFotoKondisi(null);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {
            service.catatPemeriksaan(pTanpaFoto);
        });

        assertEquals("Foto bukti pembersihan/pemeriksaan wajib dilampirkan.", ex.getMessage());
    }

    @Test
    @DisplayName("Pemeriksaan dengan path foto kosong/whitespace harus gagal disimpan")
    void testPemeriksaanFotoKosongHarusGagal() {
        PemeriksaanService service = new PemeriksaanService();

        Pemeriksaan pFotoKosong = new Pemeriksaan(
                1, 1, LocalDate.now(), KondisiKoleksi.BAIK, "Pembersihan debu", "Catatan"
        );
        pFotoKosong.setFotoKondisi("   ");

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {
            service.catatPemeriksaan(pFotoKosong);
        });

        assertEquals("Foto bukti pembersihan/pemeriksaan wajib dilampirkan.", ex.getMessage());
    }
}
