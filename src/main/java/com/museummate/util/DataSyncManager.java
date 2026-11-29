package com.museummate.util;

import javafx.application.Platform;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Manajer sinkronisasi data global real-time (Inter-connected Data Sync).
 * Menghubungkan seluruh modul aplikasi: Dashboard, Data Koleksi, Prioritas Perawatan,
 * Pemeriksaan Fisik, Jadwal Perawatan, Notifikasi, dan Log Audit.
 * 
 * Setiap kali dilakukan aksi CRUD atau pembaruan status data di mana pun,
 * seluruh komponen dan controller yang terdaftar akan otomatis diperbarui sesuai data real terbaru.
 */
public class DataSyncManager {

    @FunctionalInterface
    public interface DataChangeListener {
        void onDataChanged();
    }

    private static final List<DataChangeListener> listeners = new CopyOnWriteArrayList<>();

    public static void registerListener(DataChangeListener listener) {
        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public static void unregisterListener(DataChangeListener listener) {
        if (listener != null) {
            listeners.remove(listener);
        }
    }

    public static void notifyDataChanged() {
        try {
            if (Platform.isFxApplicationThread()) {
                fireListeners();
            } else {
                Platform.runLater(DataSyncManager::fireListeners);
            }
        } catch (IllegalStateException | NoClassDefFoundError e) {
            // Jika JavaFX Toolkit belum diinisialisasi (misal dalam konteks unit test headless)
            fireListeners();
        }
    }

    private static void fireListeners() {
        for (DataChangeListener listener : listeners) {
            try {
                listener.onDataChanged();
            } catch (Exception e) {
                System.err.println("Peringatan saat sinkronisasi data listener: " + e.getMessage());
            }
        }
    }
}
