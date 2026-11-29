package com.museummate;

import com.museummate.model.KategoriKoleksi;
import com.museummate.model.KondisiKoleksi;
import com.museummate.service.DashboardService;
import com.museummate.util.DataSyncManager;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

public class DataSyncTest {

    @Test
    public void testDataSyncManagerNotification() {
        AtomicInteger counter = new AtomicInteger(0);
        DataSyncManager.DataChangeListener listener = counter::incrementAndGet;

        DataSyncManager.registerListener(listener);
        DataSyncManager.notifyDataChanged();

        assertEquals(1, counter.get(), "Listener harus menerima notifikasi saat notifyDataChanged dipanggil");

        DataSyncManager.notifyDataChanged();
        assertEquals(2, counter.get(), "Listener harus menerima notifikasi kedua");

        DataSyncManager.unregisterListener(listener);
        DataSyncManager.notifyDataChanged();
        assertEquals(2, counter.get(), "Listener yang sudah di-unregister tidak boleh dipanggil lagi");
    }

    @Test
    public void testDashboardStatsDynamicByRole() throws SQLException {
        DashboardService service = new DashboardService();

        // 1. Stat se-museum (Admin - tanpa filter spesialisasi)
        DashboardService.DashboardStats adminStats = service.getStats(null);
        assertNotNull(adminStats);
        assertTrue(adminStats.totalKoleksi() > 0, "Total koleksi admin harus mencakup seluruh kategori");
        assertTrue(adminStats.perKategori().containsKey(KategoriKoleksi.ARTEFAK));
        assertTrue(adminStats.perKategori().containsKey(KategoriKoleksi.NASKAH));

        // 2. Stat khusus kurator (contoh: ARTEFAK)
        DashboardService.DashboardStats artefakStats = service.getStats(KategoriKoleksi.ARTEFAK);
        assertNotNull(artefakStats);
        int artefakCount = adminStats.perKategori().getOrDefault(KategoriKoleksi.ARTEFAK, 0);
        assertEquals(artefakCount, artefakStats.totalKoleksi(), "Total koleksi konservator artefak harus persis sama dengan jumlah kategori artefak");

        // Proporsi kondisi fisik konservator harus berjumlah total koleksi bidangnya
        int sumKondisiArtefak = 0;
        for (KondisiKoleksi k : KondisiKoleksi.values()) {
            sumKondisiArtefak += artefakStats.perKondisi().getOrDefault(k, 0);
        }
        assertEquals(artefakCount, sumKondisiArtefak, "Jumlah seluruh proporsi kondisi fisik konservator harus sama dengan total koleksinya");
    }
}
