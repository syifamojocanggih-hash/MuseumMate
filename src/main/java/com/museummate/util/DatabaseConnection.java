package com.museummate.util;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Manajer koneksi JDBC ke basis data MySQL (Laragon / Standalone).
 * Dilengkapi dengan auto-initialization skema tabel dan data seed jika belum ada.
 */
public class DatabaseConnection {
    private static final String HOST = "localhost";
    private static final int PORT = 3306;
    private static final String DB_NAME = "museummate_db";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    private static final String BASE_URL = "jdbc:mysql://" + HOST + ":" + PORT + "/?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta";
    private static final String DB_URL = "jdbc:mysql://" + HOST + ":" + PORT + "/" + DB_NAME + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta";

    private static boolean initialized = false;

    /**
     * Memperoleh koneksi aktif ke basis data museummate_db.
     */
    public static Connection getConnection() throws SQLException {
        if (!initialized) {
            initializeDatabase();
            initialized = true;
        }
        return DriverManager.getConnection(DB_URL, USER, PASSWORD);
    }

    /**
     * Menguji ketersediaan layanan basis data.
     */
    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }

    /**
     * Membuat basis data dan mengeksekusi skema tabel jika belum tersedia.
     */
    private static synchronized void initializeDatabase() {
        // 1. Buat database jika belum ada
        try (Connection conn = DriverManager.getConnection(BASE_URL, USER, PASSWORD);
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS " + DB_NAME + " CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");
        } catch (SQLException e) {
            System.err.println("Peringatan saat inisialisasi basis data: " + e.getMessage());
        }

        // 2. Periksa apakah tabel pengguna sudah ada
        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASSWORD);
             Statement stmt = conn.createStatement()) {
            ResultSet rs = stmt.executeQuery("SHOW TABLES LIKE 'koleksi'");
            boolean tablesExist = rs.next();

            if (!tablesExist) {
                System.out.println("Tabel belum ditemukan. Menjalankan skrip inisialisasi schema.sql & seed_data.sql...");
                executeSqlScript(conn, "/db/schema.sql");
                executeSqlScript(conn, "/db/seed_data.sql");
                System.out.println("Inisialisasi basis data berhasil diselesaikan.");
            } else {
                // Pastikan kolom spesialisasi dan is_aktif (PRD F1) ada di tabel pengguna
                try {
                    stmt.executeUpdate("ALTER TABLE pengguna ADD COLUMN spesialisasi VARCHAR(50) NOT NULL DEFAULT 'SEMUA' AFTER peran");
                } catch (SQLException ignored) {}
                try {
                    stmt.executeUpdate("ALTER TABLE pengguna ADD COLUMN is_aktif BOOLEAN NOT NULL DEFAULT TRUE AFTER spesialisasi");
                } catch (SQLException ignored) {}

                // Pastikan kolom foto_path ada di tabel koleksi
                try {
                    stmt.executeUpdate("ALTER TABLE koleksi ADD COLUMN foto_path VARCHAR(255) NULL AFTER lokasi_penyimpanan");
                } catch (SQLException ignored) {}

                // Pastikan kolom foto_kondisi ada di tabel pemeriksaan
                try {
                    stmt.executeUpdate("ALTER TABLE pemeriksaan ADD COLUMN foto_kondisi VARCHAR(255) NULL AFTER catatan");
                } catch (SQLException ignored) {}

                // Pastikan akun konservator spesialisasi riil tersedia
                try {
                    stmt.executeUpdate("INSERT IGNORE INTO pengguna (id_pengguna, username, password_hash, nama_lengkap, peran, spesialisasi, is_aktif) VALUES " +
                            "(3, 'konservator_artefak', '$2a$10$EpwndmY6IelLsj9hUCFR1e9v5j7CvB2Ao/LJm0v0kVNO/Jek9EIbe', 'Budi Santoso (Konservator Artefak & Logam)', 'KONSERVATOR', 'ARTEFAK', 1), " +
                            "(4, 'konservator_naskah', '$2a$10$EpwndmY6IelLsj9hUCFR1e9v5j7CvB2Ao/LJm0v0kVNO/Jek9EIbe', 'Siti Rahma (Konservator Naskah Kuno & Kertas)', 'KONSERVATOR', 'NASKAH', 1), " +
                            "(5, 'konservator_lukisan', '$2a$10$EpwndmY6IelLsj9hUCFR1e9v5j7CvB2Ao/LJm0v0kVNO/Jek9EIbe', 'Hendra Wijaya (Konservator Lukisan & Seni Rupa)', 'KONSERVATOR', 'LUKISAN', 1), " +
                            "(6, 'konservator_fosil', '$2a$10$EpwndmY6IelLsj9hUCFR1e9v5j7CvB2Ao/LJm0v0kVNO/Jek9EIbe', 'Dr. Bambang (Konservator Fosil & Geologi)', 'KONSERVATOR', 'FOSIL', 1)");
                } catch (SQLException ignored) {}

                // Hapus akun konservator umum jika ada (Amanda Eka / username 'konservator'), alihkan pemeriksaan ke kurator kategori
                try {
                    stmt.executeUpdate(
                            "UPDATE pemeriksaan p " +
                            "JOIN koleksi k ON p.id_koleksi = k.id_koleksi " +
                            "SET p.id_pengguna = CASE k.kategori " +
                            "    WHEN 'ARTEFAK' THEN 3 " +
                            "    WHEN 'NASKAH' THEN 4 " +
                            "    WHEN 'LUKISAN' THEN 5 " +
                            "    WHEN 'FOSIL' THEN 6 " +
                            "    ELSE 3 " +
                            "END " +
                            "WHERE p.id_pengguna = 2");

                    stmt.executeUpdate("UPDATE log_aktivitas SET id_pengguna = NULL WHERE id_pengguna = 2");
                    stmt.executeUpdate("DELETE FROM pengguna WHERE username = 'konservator' OR (peran = 'KONSERVATOR' AND spesialisasi = 'SEMUA')");
                } catch (SQLException ignored) {}

                // Tautkan foto fisik riil ke seluruh koleksi Siola (timpa placeholder/default lama, tetap jaga unggahan manual di uploads/)
                try {
                    String cond = " AND (foto_path IS NULL OR foto_path = '' OR foto_path LIKE '/com/museummate/images/%')";
                    String[] fotoMappings = {
                        // Reset default lama agar tertimpa pemetaan terbaru yang lebih spesifik
                        "UPDATE koleksi SET foto_path = NULL WHERE foto_path LIKE '/com/museummate/images/%'",

                        // Koleksi Ikonik Spesifik
                        "UPDATE koleksi SET foto_path = '/com/museummate/images/siola_exhibition.jpg' WHERE kode_registrasi = 'SIOLA-ART-001'" + cond,
                        "UPDATE koleksi SET foto_path = '/com/museummate/images/siola_slide1_ordelama.jpg' WHERE kode_registrasi = 'SIOLA-NSK-001'" + cond,

                        // Numismatik (Koin & Uang Kertas)
                        "UPDATE koleksi SET foto_path = '/com/museummate/images/koleksi/num_cent_ni.jpg' WHERE kode_registrasi LIKE 'SIOLA-NUM-%' AND (nama LIKE '%1 Cent%' OR nama LIKE '%Nederlandsch-Indie%')" + cond,
                        "UPDATE koleksi SET foto_path = '/com/museummate/images/koleksi/num_gulden_coin.jpg' WHERE kode_registrasi LIKE 'SIOLA-NUM-%' AND nama LIKE '%Koin Perak%'" + cond,
                        "UPDATE koleksi SET foto_path = '/com/museummate/images/koleksi/num_djb_gulden.jpg' WHERE kode_registrasi LIKE 'SIOLA-NUM-%' AND nama LIKE '%De Javasche Bank%'" + cond,
                        "UPDATE koleksi SET foto_path = '/com/museummate/images/koleksi/num_dai_nippon.jpg' WHERE kode_registrasi LIKE 'SIOLA-NUM-%' AND (nama LIKE '%Jepang%' OR nama LIKE '%Dai Nippon%' OR nama LIKE '%Ginsen%')" + cond,
                        "UPDATE koleksi SET foto_path = '/com/museummate/images/koleksi/num_ori.jpg' WHERE kode_registrasi LIKE 'SIOLA-NUM-%' AND nama LIKE '%ORI%'" + cond,
                        "UPDATE koleksi SET foto_path = '/com/museummate/images/koleksi/num_bi_1957.jpg' WHERE kode_registrasi LIKE 'SIOLA-NUM-%'" + cond,

                        // Transportasi & Lalu Lintas Kota
                        "UPDATE koleksi SET foto_path = '/com/museummate/images/koleksi/art_becak.jpg' WHERE nama LIKE '%Becak%'" + cond,
                        "UPDATE koleksi SET foto_path = '/com/museummate/images/koleksi/art_bemo.jpg' WHERE (nama LIKE '%Bemo%' OR nama LIKE '%Angguna%' OR nama LIKE '%Helicak%')" + cond,
                        "UPDATE koleksi SET foto_path = '/com/museummate/images/koleksi/art_ontel.jpg' WHERE (nama LIKE '%Sepeda%' OR nama LIKE '%Ontel%')" + cond,
                        "UPDATE koleksi SET foto_path = '/com/museummate/images/koleksi/art_lampu_lalin.jpg' WHERE (nama LIKE '%Lampu Pengatur%' OR nama LIKE '%Plang Nama%' OR nama LIKE '%Rambu%')" + cond,

                        // Pemadam Kebakaran (Brandweer)
                        "UPDATE koleksi SET foto_path = '/com/museummate/images/koleksi/art_helm_damkar.jpg' WHERE nama LIKE '%Helm%'" + cond,
                        "UPDATE koleksi SET foto_path = '/com/museummate/images/koleksi/art_damkar.jpg' WHERE (nama LIKE '%Pemadam%' OR nama LIKE '%Brandweer%' OR nama LIKE '%Nozzle%' OR nama LIKE '%Selang%')" + cond,

                        // Medis, Perkantoran & Musik
                        "UPDATE koleksi SET foto_path = '/com/museummate/images/koleksi/art_medis.jpg' WHERE (nama LIKE '%Sterilisator%' OR nama LIKE '%Infus%' OR nama LIKE '%Timbangan%' OR nama LIKE '%Farmasi%' OR nama LIKE '%Mortar%' OR nama LIKE '%Tensimeter%')" + cond,
                        "UPDATE koleksi SET foto_path = '/com/museummate/images/koleksi/art_ketik.jpg' WHERE nama LIKE '%Mesin Ketik%'" + cond,
                        "UPDATE koleksi SET foto_path = '/com/museummate/images/koleksi/art_telepon.jpg' WHERE nama LIKE '%Telepon%'" + cond,
                        "UPDATE koleksi SET foto_path = '/com/museummate/images/koleksi/art_piano.jpg' WHERE (nama LIKE '%Piano%' OR nama LIKE '%Biola%' OR nama LIKE '%Gitar%')" + cond,
                        "UPDATE koleksi SET foto_path = '/com/museummate/images/koleksi/art_radio.jpg' WHERE (nama LIKE '%Radio%' OR nama LIKE '%Mikrofon%')" + cond,
                        "UPDATE koleksi SET foto_path = '/com/museummate/images/koleksi/art_patung_perunggu.jpg' WHERE nama LIKE '%Patung%'" + cond,

                        // Seni Pertunjukan, Wayang, Keramik, Terakota, Perjuangan & Busana
                        "UPDATE koleksi SET foto_path = '/com/museummate/images/koleksi/art_wayang_potehi.jpg' WHERE nama LIKE '%Wayang Potehi%'" + cond,
                        "UPDATE koleksi SET foto_path = '/com/museummate/images/koleksi/art_wayang_kulit.jpg' WHERE nama LIKE '%Wayang Kulit%'" + cond,
                        "UPDATE koleksi SET foto_path = '/com/museummate/images/koleksi/art_batik.jpg' WHERE (nama LIKE '%Batik%' OR nama LIKE '%Kain%' OR nama LIKE '%Busana%' OR nama LIKE '%Udeng%')" + cond,
                        "UPDATE koleksi SET foto_path = '/com/museummate/images/koleksi/art_keramik_ming.jpg' WHERE (nama LIKE '%Keramik%' OR nama LIKE '%Porselen%')" + cond,
                        "UPDATE koleksi SET foto_path = '/com/museummate/images/koleksi/art_terakota.jpg' WHERE (nama LIKE '%Terakota%' OR nama LIKE '%Tempayan%' OR nama LIKE '%Kendi%' OR nama LIKE '%Anglo%')" + cond,
                        "UPDATE koleksi SET foto_path = '/com/museummate/images/koleksi/art_katana.jpg' WHERE (nama LIKE '%Katana%' OR nama LIKE '%Bayonet%' OR nama LIKE '%Pedang%')" + cond,
                        "UPDATE koleksi SET foto_path = '/com/museummate/images/koleksi/art_seragam_pejuang.jpg' WHERE (nama LIKE '%Bambu Runcing%' OR nama LIKE '%Seragam%' OR nama LIKE '%Bendera%' OR nama LIKE '%Koper%')" + cond,
                        "UPDATE koleksi SET foto_path = '/com/museummate/images/koleksi/art_trofi.jpg' WHERE (nama LIKE '%Trofi%' OR nama LIKE '%Piala%' OR nama LIKE '%Plakat%')" + cond,

                        // Naskah, Peta, Cetak Biru & Audio Arsip
                        "UPDATE koleksi SET foto_path = '/com/museummate/images/koleksi/nsk_peta_surabaya.jpg' WHERE nama LIKE '%Peta%'" + cond,
                        "UPDATE koleksi SET foto_path = '/com/museummate/images/koleksi/nsk_trem_surabaya.jpg' WHERE nama LIKE '%Trem%'" + cond,
                        "UPDATE koleksi SET foto_path = '/com/museummate/images/koleksi/nsk_piringan_hitam.jpg' WHERE (nama LIKE '%Piringan%' OR nama LIKE '%Kaset%')" + cond,

                        // Lukisan
                        "UPDATE koleksi SET foto_path = '/com/museummate/images/koleksi/luk_surabaya.jpg' WHERE kategori = 'LUKISAN' AND (nama LIKE '%Lanskap%' OR nama LIKE '%Barikade%' OR nama LIKE '%Kalimas%')" + cond,
                        "UPDATE koleksi SET foto_path = '/com/museummate/images/koleksi/luk_burgemeester.jpg' WHERE kategori = 'LUKISAN'" + cond,

                        // Fosil
                        "UPDATE koleksi SET foto_path = '/com/museummate/images/koleksi/fos_kayu.jpg' WHERE kategori = 'FOSIL' AND nama LIKE '%Kayu%'" + cond,
                        "UPDATE koleksi SET foto_path = '/com/museummate/images/koleksi/fos_kerang.jpg' WHERE kategori = 'FOSIL'" + cond,

                        // Fallback per kategori agar 100% koleksi memiliki foto
                        "UPDATE koleksi SET foto_path = '/com/museummate/images/koleksi/nsk_manuskrip.jpg' WHERE kategori = 'NASKAH'" + cond,
                        "UPDATE koleksi SET foto_path = '/com/museummate/images/koleksi/art_kerajinan.jpg' WHERE kategori = 'ARTEFAK'" + cond
                    };
                    for (String sql : fotoMappings) {
                        stmt.executeUpdate(sql);
                    }
                } catch (SQLException ignored) {}

                // Tautkan foto fisik autentik ke seluruh 335 koleksi Museum Siola
                try {
                    executeSqlScript(conn, "/db/update_koleksi_photos.sql");
                } catch (Exception e) {
                    System.err.println("Sinkronisasi foto koleksi: " + e.getMessage());
                }

                // Pastikan akun bawaan memiliki hash BCrypt yang valid
                stmt.executeUpdate("UPDATE pengguna SET password_hash = '$2a$10$X5n4R/yuL10Mh.BtxxXctOO05edLPDZ6ofQDEZyBTxkLud2ObNzRC' WHERE username = 'admin'");
                stmt.executeUpdate("UPDATE pengguna SET password_hash = '$2a$10$EpwndmY6IelLsj9hUCFR1e9v5j7CvB2Ao/LJm0v0kVNO/Jek9EIbe' WHERE username IN ('konservator_artefak', 'konservator_naskah', 'konservator_lukisan', 'konservator_fosil')");

                // Lengkapi jadwal perawatan rutin konservasi museum yang realistis jika baru ada data minimal (<= 3 baris)
                try {
                    ResultSet rsJadwalCount = stmt.executeQuery("SELECT COUNT(*) FROM jadwal_perawatan");
                    if (rsJadwalCount.next() && rsJadwalCount.getInt(1) <= 3) {
                        String[] jadwalRutin = {
                            "INSERT INTO jadwal_perawatan (id_koleksi, tanggal_rencana, kegiatan, keterangan, status) SELECT id_koleksi, DATE_ADD(CURDATE(), INTERVAL 1 DAY), 'Penggantian Silika Gel & Kontrol RH Vitrin Numismatik', 'Menjaga kelembaban relatif 45-50% pada lemari display uang kertas 1957.', 'DIRENCANAKAN' FROM koleksi WHERE kode_registrasi = 'SIOLA-NUM-191' LIMIT 1",
                            "INSERT INTO jadwal_perawatan (id_koleksi, tanggal_rencana, kegiatan, keterangan, status) SELECT id_koleksi, DATE_ADD(CURDATE(), INTERVAL 2 DAY), 'Pembersihan Debu Mikrofiber & Cek Pigura Kayu Jati', 'Pembersihan kering permukaan kanvas dan inspeksi rayap pada bingkai prada emas.', 'DIRENCANAKAN' FROM koleksi WHERE kode_registrasi = 'SIOLA-LUK-001' LIMIT 1",
                            "INSERT INTO jadwal_perawatan (id_koleksi, tanggal_rencana, kegiatan, keterangan, status) SELECT id_koleksi, DATE_ADD(CURDATE(), INTERVAL 3 DAY), 'Inspeksi Lapisan Pernis Damar & Retak Seribu (Craquelure)', 'Pemantauan stabilitas lapisan cat minyak dan kondisi kanvas di galeri utama.', 'DIRENCANAKAN' FROM koleksi WHERE kode_registrasi = 'SIOLA-LUK-003' LIMIT 1",
                            "INSERT INTO jadwal_perawatan (id_koleksi, tanggal_rencana, kegiatan, keterangan, status) SELECT id_koleksi, DATE_ADD(CURDATE(), INTERVAL 5 DAY), 'Pengecekan Vitrin UV Filter & Penyerap Asam (Acid-Free Folder)', 'Perawatan rutin mingguan manuskrip kertas asli untuk mencegah penguningan.', 'DIRENCANAKAN' FROM koleksi WHERE kode_registrasi = 'SIOLA-NSK-017' LIMIT 1",
                            "INSERT INTO jadwal_perawatan (id_koleksi, tanggal_rencana, kegiatan, keterangan, status) SELECT id_koleksi, DATE_ADD(CURDATE(), INTERVAL 6 DAY), 'Konsolidasi Tepi Peta & Pengukuran Kelembaban Ruang Arsip', 'Pengecekan rutin kertas kartografi kolonial berskala 1:10.000 pada suhu 20-22°C.', 'DIRENCANAKAN' FROM koleksi WHERE kode_registrasi = 'SIOLA-NSK-023' LIMIT 1",
                            "INSERT INTO jadwal_perawatan (id_koleksi, tanggal_rencana, kegiatan, keterangan, status) SELECT id_koleksi, DATE_ADD(CURDATE(), INTERVAL 10 DAY), 'Pelapisan Ulang Paraloid B-72 & Anti-Korosi Lempeng Tembaga', 'Perlindungan permukaan inskripsi huruf Kawi dari oksidasi udara lembab.', 'DIRENCANAKAN' FROM koleksi WHERE kode_registrasi = 'SIOLA-NSK-001' LIMIT 1",
                            "INSERT INTO jadwal_perawatan (id_koleksi, tanggal_rencana, kegiatan, keterangan, status) SELECT id_koleksi, DATE_ADD(CURDATE(), INTERVAL 12 DAY), 'Pengecekan Tekanan Ban, Rangka Besi & Cat Armada Damkar 1982', 'Perawatan mekanik bulanan koleksi transportasi berat di Hall Utama Siola.', 'DIRENCANAKAN' FROM koleksi WHERE kode_registrasi = 'SIOLA-ART-015' LIMIT 1",
                            "INSERT INTO jadwal_perawatan (id_koleksi, tanggal_rencana, kegiatan, keterangan, status) SELECT id_koleksi, DATE_ADD(CURDATE(), INTERVAL 14 DAY), 'Fumigasi Preventif & Aerasi Koleksi Tekstil Batik Tulis', 'Pencegahan ngengat dan jamur pada serat kain katun motif Kenthongan.', 'DIRENCANAKAN' FROM koleksi WHERE kode_registrasi = 'SIOLA-ART-060' LIMIT 1",
                            "INSERT INTO jadwal_perawatan (id_koleksi, tanggal_rencana, kegiatan, keterangan, status) SELECT id_koleksi, DATE_ADD(CURDATE(), INTERVAL 18 DAY), 'Pembersihan Kuas Halus & Pemeriksaan Struktur Kayu Wayang Potehi', 'Perawatan rutin boneka kayu dan kostum sulam koleksi klenteng Surabaya.', 'DIRENCANAKAN' FROM koleksi WHERE kode_registrasi = 'SIOLA-ART-049' LIMIT 1",
                            "INSERT INTO jadwal_perawatan (id_koleksi, tanggal_rencana, kegiatan, keterangan, status) SELECT id_koleksi, DATE_ADD(CURDATE(), INTERVAL 21 DAY), 'Inspeksi Penggaraman (Efflorescence) & Kelembaban Vitrin Fosil', 'Pemantauan mikro-iklim spesimen cangkang kerang purba Delta Kalimas.', 'DIRENCANAKAN' FROM koleksi WHERE kode_registrasi = 'SIOLA-FOS-001' LIMIT 1",
                            "INSERT INTO jadwal_perawatan (id_koleksi, tanggal_rencana, kegiatan, keterangan, status) SELECT id_koleksi, DATE_ADD(CURDATE(), INTERVAL 25 DAY), 'Kalibrasi Termohigrometer & Pembersihan Spesimen Kayu Membatu', 'Pengecekan kestabilan alas penyangga dan kebersihan debu fosil aluvial.', 'DIRENCANAKAN' FROM koleksi WHERE kode_registrasi = 'SIOLA-FOS-004' LIMIT 1",
                            "INSERT INTO jadwal_perawatan (id_koleksi, tanggal_rencana, kegiatan, keterangan, status) SELECT id_koleksi, DATE_SUB(CURDATE(), INTERVAL 14 DAY), 'Pembersihan Koin Perak Gulden dengan Etanol & Penyimpanan Kapsul Bebas PVC', 'Jadwal rutin bulanan numismatik selesai dilaksanakan oleh tim konservasi.', 'SELESAI' FROM koleksi WHERE kode_registrasi = 'SIOLA-NUM-053' LIMIT 1",
                            "INSERT INTO jadwal_perawatan (id_koleksi, tanggal_rencana, kegiatan, keterangan, status) SELECT id_koleksi, DATE_SUB(CURDATE(), INTERVAL 20 DAY), 'Pelumasan Engkol Kayu & Pembersihan Bakelit Telepon PTT 1920', 'Pembersihan karat ringan bagian logam dan pelapisan lilin mikrokristalin.', 'SELESAI' FROM koleksi WHERE kode_registrasi = 'SIOLA-ART-037' LIMIT 1",
                            "INSERT INTO jadwal_perawatan (id_koleksi, tanggal_rencana, kegiatan, keterangan, status) SELECT id_koleksi, DATE_SUB(CURDATE(), INTERVAL 28 DAY), 'Pembersihan Mekanik Tuts & Pelumasan Tuas Mesin Ketik Underwood No. 5', 'Perawatan berkala triwulanan perangkat administrasi Gemeente Soerabaia.', 'SELESAI' FROM koleksi WHERE kode_registrasi = 'SIOLA-ART-035' LIMIT 1"
                        };
                        for (String sql : jadwalRutin) {
                            stmt.executeUpdate(sql);
                        }
                    }
                } catch (SQLException ignored) {}
                
                // Pastikan tabel log_aktivitas (PRD F10) dibuat jika database sudah ada sebelumnya
                ResultSet rsLog = stmt.executeQuery("SHOW TABLES LIKE 'log_aktivitas'");
                if (!rsLog.next()) {
                    stmt.executeUpdate("CREATE TABLE IF NOT EXISTS log_aktivitas (" +
                            "id_log INT AUTO_INCREMENT PRIMARY KEY, " +
                            "id_pengguna INT, " +
                            "jenis_aksi VARCHAR(50) NOT NULL, " +
                            "tabel_terkait VARCHAR(50) NOT NULL, " +
                            "keterangan TEXT NOT NULL, " +
                            "waktu TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                            "FOREIGN KEY (id_pengguna) REFERENCES pengguna(id_pengguna) ON DELETE SET NULL, " +
                            "INDEX idx_log_waktu (waktu)" +
                            ") ENGINE=InnoDB;");
                    stmt.executeUpdate("INSERT INTO log_aktivitas (id_pengguna, jenis_aksi, tabel_terkait, keterangan, waktu) VALUES " +
                            "(1, 'LOGIN', 'pengguna', 'Administrator Ahmad Syifa berhasil masuk ke sistem MuseumMate.', DATE_SUB(NOW(), INTERVAL 5 DAY)), " +
                            "(1, 'TAMBAH', 'koleksi', 'Pendaftaran master koleksi SIOLA-ART-001 s.d SIOLA-FOS-145 dari dokumen kuratorial Siola.', DATE_SUB(NOW(), INTERVAL 5 DAY)), " +
                            "(1, 'TAMBAH', 'jadwal_perawatan', 'Menambahkan jadwal perawatan untuk SIOLA-ART-046 (Grand Piano 1895).', DATE_SUB(NOW(), INTERVAL 4 DAY)), " +
                            "(2, 'LOGIN', 'pengguna', 'Konservator Amanda Eka berhasil masuk ke sistem MuseumMate.', DATE_SUB(NOW(), INTERVAL 3 DAY)), " +
                            "(2, 'TAMBAH', 'pemeriksaan', 'Mencatat hasil inspeksi fisik berkala koleksi SIOLA-ART-001 (Kondisi Rusak Ringan).', DATE_SUB(NOW(), INTERVAL 2 DAY)), " +
                            "(1, 'UBAH', 'jadwal_perawatan', 'Memperbarui rincian kegiatan perawatan SIOLA-ART-087 ke status Terencana.', DATE_SUB(NOW(), INTERVAL 1 DAY));");
                }
            }
        } catch (SQLException e) {
            System.err.println("Gagal memverifikasi skema tabel: " + e.getMessage());
        }
    }

    /**
     * Menjalankan file skrip SQL dari classpath resources.
     */
    public static void executeSqlScript(Connection conn, String resourcePath) {
        try (InputStream is = DatabaseConnection.class.getResourceAsStream(resourcePath)) {
            if (is == null) {
                System.err.println("File resource SQL tidak ditemukan: " + resourcePath);
                return;
            }

            try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8));
                 Statement stmt = conn.createStatement()) {

                StringBuilder sqlBuilder = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null) {
                    String trimmed = line.trim();
                    if (trimmed.startsWith("--") || trimmed.startsWith("//") || trimmed.startsWith("/*") || trimmed.isEmpty()) {
                        continue;
                    }
                    sqlBuilder.append(line).append("\n");
                    if (trimmed.endsWith(";")) {
                        String query = sqlBuilder.toString().trim();
                        query = query.substring(0, query.length() - 1).trim();
                        if (!query.isEmpty() && !query.toUpperCase().startsWith("USE") && !query.toUpperCase().startsWith("CREATE DATABASE")) {
                            try {
                                stmt.execute(query);
                            } catch (SQLException ex) {
                                // Abaikan error duplikasi seed
                                if (!ex.getMessage().contains("Duplicate")) {
                                    System.err.println("Eksekusi query SQL: " + ex.getMessage());
                                }
                            }
                        }
                        sqlBuilder.setLength(0);
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Kesalahan saat menjalankan skrip SQL: " + e.getMessage());
        }
    }
}
