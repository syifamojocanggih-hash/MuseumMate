-- ====================================================================
-- MuseumMate Seed Data: 51 Koleksi Terverifikasi Museum Surabaya (Gedung Siola)
-- Disusun berdasarkan sumber publik terverifikasi (zero duplikat foto & data)
-- Password Default:
--   admin / admin123
--   konservator_artefak, konservator_naskah, konservator_lukisan, konservator_fosil / konservator123
-- ====================================================================

USE museummate_db;

SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE jadwal_perawatan;
TRUNCATE TABLE pemeriksaan;
TRUNCATE TABLE koleksi_lukisan;
TRUNCATE TABLE koleksi_artefak;
TRUNCATE TABLE koleksi_naskah;
TRUNCATE TABLE koleksi_fosil;
TRUNCATE TABLE koleksi;
TRUNCATE TABLE pengguna;
TRUNCATE TABLE log_aktivitas;
SET FOREIGN_KEY_CHECKS = 1;

-- 1. Pengguna Bawaan (Admin & Konservator per Spesialisasi)
INSERT INTO pengguna (id_pengguna, username, password_hash, nama_lengkap, peran, spesialisasi) VALUES
(1, 'admin', '$2a$10$X5n4R/yuL10Mh.BtxxXctOO05edLPDZ6ofQDEZyBTxkLud2ObNzRC', 'Ahmad Syifa (Administrator Museum Siola)', 'ADMIN', 'SEMUA'),
(3, 'konservator_artefak', '$2a$10$EpwndmY6IelLsj9hUCFR1e9v5j7CvB2Ao/LJm0v0kVNO/Jek9EIbe', 'Budi Santoso (Konservator Artefak & Logam)', 'KONSERVATOR', 'ARTEFAK'),
(4, 'konservator_naskah', '$2a$10$EpwndmY6IelLsj9hUCFR1e9v5j7CvB2Ao/LJm0v0kVNO/Jek9EIbe', 'Siti Rahma (Konservator Naskah Kuno & Kertas)', 'KONSERVATOR', 'NASKAH'),
(5, 'konservator_lukisan', '$2a$10$EpwndmY6IelLsj9hUCFR1e9v5j7CvB2Ao/LJm0v0kVNO/Jek9EIbe', 'Hendra Wijaya (Konservator Lukisan & Seni Rupa)', 'KONSERVATOR', 'LUKISAN'),
(6, 'konservator_fosil', '$2a$10$EpwndmY6IelLsj9hUCFR1e9v5j7CvB2Ao/LJm0v0kVNO/Jek9EIbe', 'Dr. Bambang (Konservator Fosil & Geologi)', 'KONSERVATOR', 'FOSIL');

-- 2. Seed 51 Koleksi Terverifikasi Museum Surabaya (Gedung Siola)
-- Setiap foto_path unik 1-ke-1 (tidak ada gambar yang dipakai ulang di koleksi lain)
INSERT INTO koleksi (id_koleksi, kode_registrasi, nama, kategori, asal, tahun_perkiraan, bahan, lokasi_penyimpanan, foto_path, sumber_perolehan, kondisi, tanggal_diterima) VALUES
-- ARTEFAK (31 item)
(1,  'SIOLA-ART-001', 'Lokomotif Uap', 'ARTEFAK', 'Surabaya, Jawa Timur', '1930', 'Besi & baja tuang', 'Depan Gedung Siola', '/com/museummate/images/koleksi/lokomotif_uap_siola.jpg', 'Inventaris Museum Surabaya', 'CUKUP', '2015-05-03'),
(2,  'SIOLA-ART-002', 'Mobil Pemadam Kebakaran', 'ARTEFAK', 'Surabaya, Jawa Timur', '', 'Logam & rangka baja', 'Depan Gedung Siola (sebelah lokomotif uap)', '/com/museummate/images/koleksi/mobil_pemadam_brandweer.jpg', 'Dinas Pemadam Kebakaran Surabaya', 'BAIK', '2015-05-03'),
(3,  'SIOLA-ART-003', 'Baju Dinas dan Perlengkapan Pemadam Kebakaran', 'ARTEFAK', 'Surabaya, Jawa Timur', '', 'Tekstil, kuningan & kulit', 'Bagian Dinas Pemadam Kebakaran', '/com/museummate/images/koleksi/helm_kuningan_brandweer.jpg', 'Dinas Pemadam Kebakaran Surabaya', 'BAIK', '2015-05-03'),
(4,  'SIOLA-ART-004', 'Becak Surabaya (Sif Siang)', 'ARTEFAK', 'Surabaya, Jawa Timur', '', 'Pipa besi & kayu', 'Hall Transportasi Kota', '/com/museummate/images/koleksi/becak_surabaya.jpg', 'Dinas Perhubungan Surabaya', 'BAIK', '2015-05-03'),
(5,  'SIOLA-ART-005', 'Becak Surabaya (Sif Malam)', 'ARTEFAK', 'Surabaya, Jawa Timur', '', 'Pipa besi & kayu', 'Hall Transportasi Kota', '/com/museummate/images/koleksi/art_becak.jpg', 'Dinas Perhubungan Surabaya', 'BAIK', '2015-05-03'),
(6,  'SIOLA-ART-006', 'Angguna (Angkutan Serbaguna)', 'ARTEFAK', 'Surabaya, Jawa Timur', '', 'Rangka logam & kanopi', 'Zona 4 (Pasca Kemerdekaan)', NULL, 'Dinas Perhubungan Surabaya', 'BAIK', '2015-05-03'),
(7,  'SIOLA-ART-007', 'Bemo', 'ARTEFAK', 'Surabaya, Jawa Timur', '', 'Bodi logam roda tiga', 'Hall Transportasi Kota', '/com/museummate/images/koleksi/bemo_daihatsu_midget.jpg', 'Dinas Perhubungan Surabaya', 'CUKUP', '2015-05-03'),
(8,  'SIOLA-ART-008', 'Bajaj', 'ARTEFAK', 'Surabaya, Jawa Timur', '', 'Bodi logam roda tiga', 'Bagian Dinas Perhubungan', '/com/museummate/images/koleksi/bajaj_surabaya.jpg', 'Dibeli Pemkot Surabaya untuk melengkapi koleksi', 'BAIK', '2015-05-03'),
(9,  'SIOLA-ART-009', 'Lampu Lalu Lintas', 'ARTEFAK', 'Surabaya, Jawa Timur', '', 'Rumah besi & lensa kaca', 'Bagian Dinas Perhubungan', '/com/museummate/images/koleksi/art_lampu_lalin.jpg', 'Dinas Perhubungan Surabaya', 'RUSAK_RINGAN', '2015-05-03'),
(10, 'SIOLA-ART-010', 'Meriam', 'ARTEFAK', 'Surabaya, Jawa Timur', '', 'Logam cor', 'Hall Utama Museum Surabaya', NULL, 'Diminta kembali dari Museum Trowulan oleh Wali Kota Risma', 'CUKUP', '2015-05-03'),
(11, 'SIOLA-ART-011', 'Mesin Ketik', 'ARTEFAK', 'Surabaya, Jawa Timur', '', 'Logam & baja mekanik', 'Ruang Administrasi Pemerintahan', '/com/museummate/images/koleksi/mesin_tik_underwood.jpg', 'Pemerintah Kota Surabaya', 'BAIK', '2015-05-03'),
(12, 'SIOLA-ART-012', 'Telepon Kuno', 'ARTEFAK', 'Surabaya, Jawa Timur', '', 'Bakelit & logam', 'Ruang Komunikasi Tempo Doeloe', '/com/museummate/images/koleksi/telepon_putar_antik.jpg', 'Inventaris Museum Surabaya', 'BAIK', '2015-05-03'),
(13, 'SIOLA-ART-013', 'Radio Lawas', 'ARTEFAK', 'Surabaya, Jawa Timur', '', 'Kayu & komponen elektronik tabung', 'Ruang Komunikasi Tempo Doeloe', '/com/museummate/images/koleksi/radio_tabung_kayu.jpg', 'Inventaris Museum Surabaya', 'CUKUP', '2015-05-03'),
(14, 'SIOLA-ART-014', 'Televisi Lawas', 'ARTEFAK', 'Surabaya, Jawa Timur', '', 'Kayu, kaca CRT & komponen elektronik', 'Ruang Komunikasi Tempo Doeloe', '/com/museummate/images/koleksi/televisi_lawas.jpg', 'Inventaris Museum Surabaya', 'CUKUP', '2015-05-03'),
(15, 'SIOLA-ART-015', 'Piano Antik Gombloh', 'ARTEFAK', 'Surabaya', '', 'Kayu & senar logam', 'Galeri Musik & Budaya Pop', '/com/museummate/images/koleksi/grand_piano_1895.jpg', 'Memorabilia Musisi Gombloh', 'RUSAK_RINGAN', '2015-05-03'),
(16, 'SIOLA-ART-016', 'Replika Biola W.R. Supratman', 'ARTEFAK', 'Surabaya, Jawa Timur', '', 'Kayu & senar', 'Galeri Musik & Budaya Pop', '/com/museummate/images/koleksi/biola_bersejarah.jpg', 'Memorabilia W.R. Supratman (Replika)', 'BAIK', '2015-05-03'),
(17, 'SIOLA-ART-017', 'Wayang', 'ARTEFAK', 'Jawa Timur', '', 'Kulit / kayu tradisional', 'Zona Kesenian Tradisional', '/com/museummate/images/koleksi/art_wayang_kulit.jpg', 'Dinas Kebudayaan Surabaya', 'BAIK', '2015-05-03'),
(18, 'SIOLA-ART-018', 'Pakaian Adat', 'ARTEFAK', 'Jawa Timur', '', 'Tekstil tradisional', 'Zona Etnografi & Busana Adat', '/com/museummate/images/koleksi/busana_tari_remo.jpg', 'Dinas Kebudayaan Surabaya', 'BAIK', '2015-05-03'),
(19, 'SIOLA-ART-019', 'Replika Dapur Rumah Kuno', 'ARTEFAK', 'Jawa Timur', '', 'Kayu, gerabah & bambu', 'Zona Dapur Tradisional', NULL, 'Diorama Museum Surabaya', 'BAIK', '2015-05-03'),
(20, 'SIOLA-ART-020', 'Alat Kesehatan Kuno - Mesin Rontgen', 'ARTEFAK', 'Surabaya, Jawa Timur', '', 'Logam & tabung kaca medis', 'Zona Layanan Kesehatan', NULL, 'Dinas Kesehatan Surabaya', 'CUKUP', '2015-05-03'),
(21, 'SIOLA-ART-021', 'Alat Kesehatan Kuno - Meja Persalinan', 'ARTEFAK', 'Surabaya, Jawa Timur', '', 'Besi enamel medis', 'Zona Layanan Kesehatan', '/com/museummate/images/koleksi/art_medis.jpg', 'Dinas Kesehatan Surabaya', 'BAIK', '2015-05-03'),
(22, 'SIOLA-ART-022', 'Alat Kesehatan Kuno - Kursi Pemeriksaan Dokter Gigi', 'ARTEFAK', 'Surabaya, Jawa Timur', '', 'Besi cor & kulit sintetis', 'Zona Layanan Kesehatan', NULL, 'Dinas Kesehatan Surabaya', 'CUKUP', '2015-05-03'),
(23, 'SIOLA-ART-023', 'Alat Kesehatan Kuno - Kursi Roda Kayu', 'ARTEFAK', 'Surabaya, Jawa Timur', '', 'Kayu solid & roda logam', 'Zona Layanan Kesehatan', NULL, 'Dinas Kesehatan Surabaya', 'RUSAK_RINGAN', '2015-05-03'),
(24, 'SIOLA-ART-024', 'Piano Kuno', 'ARTEFAK', 'Surabaya, Jawa Timur', '', 'Kayu & tuts mekanik', 'Zona Era Kolonial', '/com/museummate/images/koleksi/art_piano.jpg', 'Inventaris Museum Surabaya', 'RUSAK_BERAT', '2015-05-03'),
(25, 'SIOLA-ART-025', 'Satu Set Alat Makan', 'ARTEFAK', 'Surabaya, Jawa Timur', '', 'Porselen & logam', 'Zona Era Kolonial', '/com/museummate/images/koleksi/art_keramik_ming.jpg', 'Inventaris Museum Surabaya', 'BAIK', '2015-05-03'),
(26, 'SIOLA-ART-026', 'Seragam Tentara Jepang', 'ARTEFAK', 'Surabaya, Jawa Timur', '', 'Kain katun militer', 'Zona Pendudukan Jepang', '/com/museummate/images/koleksi/art_seragam_pejuang.jpg', 'Inventaris Museum Surabaya', 'CUKUP', '2015-05-03'),
(27, 'SIOLA-ART-027', 'Piala dan Trofi Penghargaan Kota', 'ARTEFAK', 'Surabaya, Jawa Timur', '', 'Logam lapis emas & kayu', 'Hall Prestasi Kota', '/com/museummate/images/koleksi/piala_adipura_surabaya.jpg', 'Pemerintah Kota Surabaya dan perangkat daerah', 'BAIK', '2015-05-03'),
(28, 'SIOLA-ART-028', 'Furnitur Kuno', 'ARTEFAK', 'Surabaya, Jawa Timur', '', 'Kayu jati', 'Ruang Tata Pamer Interior', NULL, 'Inventaris Museum Surabaya', 'CUKUP', '2015-05-03'),
(29, 'SIOLA-ART-029', 'Koin Kuno', 'ARTEFAK', 'Surabaya, Jawa Timur', '', 'Logam tembaga & perak', 'Vitrin Numismatik', '/com/museummate/images/koleksi/koin_wilhelmina_perak.png', 'Inventaris Museum Surabaya', 'BAIK', '2015-05-03'),
(30, 'SIOLA-ART-030', 'Alat Batu Prasejarah', 'ARTEFAK', 'Jawa Timur', 'Prasejarah', 'Batu alam', 'Zona Linimasa Prasejarah (Revitalisasi 2024)', '/com/museummate/images/koleksi/alat_batu_prasejarah.jpg', 'Inventaris Museum Surabaya', 'BAIK', '2024-05-03'),
(31, 'SIOLA-ART-031', 'Replika Benda Kerajaan Majapahit dan Singasari', 'ARTEFAK', 'Jawa Timur', '', 'Terakota & resin replika', 'Zona Klasik Majapahit & Singasari', '/com/museummate/images/koleksi/art_terakota.jpg', 'Inventaris Museum Surabaya', 'BAIK', '2024-05-03'),

-- NASKAH (17 item: 4 dokumen umum + 13 buku register seri tahun 1837-1887)
(32, 'SIOLA-NSK-001', 'Arsip Kependudukan Hindia Belanda', 'NASKAH', 'Surabaya, Jawa Timur', 'Sejak 1837', 'Kertas arsip kuno', 'Ruang Arsip Kependudukan', '/com/museummate/images/koleksi/nsk_manuskrip.jpg', 'Dispendukcapil Kota Surabaya', 'RUSAK_RINGAN', '2015-05-03'),
(33, 'SIOLA-REG-K1837', 'Buku Register Pencatatan Kelahiran 1837', 'NASKAH', 'Surabaya, Jawa Timur', '1837', 'Kertas arsip kolonial', 'Ruang Arsip Kependudukan', '/com/museummate/images/koleksi/naskah_pegon_kuno.jpg', 'Dispendukcapil Kota Surabaya (Musea Surabaya)', 'RUSAK_RINGAN', '2015-05-03'),
(34, 'SIOLA-REG-K1851', 'Buku Register Pencatatan Kelahiran 1851', 'NASKAH', 'Surabaya, Jawa Timur', '1851', 'Kertas arsip kolonial', 'Ruang Arsip Kependudukan', NULL, 'Dispendukcapil Kota Surabaya (Musea Surabaya)', 'CUKUP', '2015-05-03'),
(35, 'SIOLA-REG-K1853', 'Buku Register Pencatatan Kelahiran 1853', 'NASKAH', 'Surabaya, Jawa Timur', '1853', 'Kertas arsip kolonial', 'Ruang Arsip Kependudukan', NULL, 'Dispendukcapil Kota Surabaya (Musea Surabaya)', 'CUKUP', '2015-05-03'),
(36, 'SIOLA-REG-K1861', 'Buku Register Pencatatan Kelahiran 1861', 'NASKAH', 'Surabaya, Jawa Timur', '1861', 'Kertas arsip kolonial', 'Ruang Arsip Kependudukan', NULL, 'Dispendukcapil Kota Surabaya (Musea Surabaya)', 'CUKUP', '2015-05-03'),
(37, 'SIOLA-REG-K1878', 'Buku Register Pencatatan Kelahiran 1878', 'NASKAH', 'Surabaya, Jawa Timur', '1878', 'Kertas arsip kolonial', 'Ruang Arsip Kependudukan', NULL, 'Dispendukcapil Kota Surabaya (Musea Surabaya)', 'BAIK', '2015-05-03'),
(38, 'SIOLA-REG-P1854', 'Buku Register Pencatatan Perkawinan 1854', 'NASKAH', 'Surabaya, Jawa Timur', '1854', 'Kertas arsip kolonial', 'Ruang Arsip Kependudukan', NULL, 'Dispendukcapil Kota Surabaya (Musea Surabaya)', 'CUKUP', '2015-05-03'),
(39, 'SIOLA-REG-P1856', 'Buku Register Pencatatan Perkawinan 1856', 'NASKAH', 'Surabaya, Jawa Timur', '1856', 'Kertas arsip kolonial', 'Ruang Arsip Kependudukan', NULL, 'Dispendukcapil Kota Surabaya (Musea Surabaya)', 'CUKUP', '2015-05-03'),
(40, 'SIOLA-REG-P1876', 'Buku Register Pencatatan Perkawinan 1876', 'NASKAH', 'Surabaya, Jawa Timur', '1876', 'Kertas arsip kolonial', 'Ruang Arsip Kependudukan', NULL, 'Dispendukcapil Kota Surabaya (Musea Surabaya)', 'BAIK', '2015-05-03'),
(41, 'SIOLA-REG-P1877', 'Buku Register Pencatatan Perkawinan 1877', 'NASKAH', 'Surabaya, Jawa Timur', '1877', 'Kertas arsip kolonial', 'Ruang Arsip Kependudukan', NULL, 'Dispendukcapil Kota Surabaya (Musea Surabaya)', 'BAIK', '2015-05-03'),
(42, 'SIOLA-REG-P1881', 'Buku Register Pencatatan Perkawinan 1881', 'NASKAH', 'Surabaya, Jawa Timur', '1881', 'Kertas arsip kolonial', 'Ruang Arsip Kependudukan', NULL, 'Dispendukcapil Kota Surabaya (Musea Surabaya)', 'BAIK', '2015-05-03'),
(43, 'SIOLA-REG-P1883', 'Buku Register Pencatatan Perkawinan 1883', 'NASKAH', 'Surabaya, Jawa Timur', '1883', 'Kertas arsip kolonial', 'Ruang Arsip Kependudukan', NULL, 'Dispendukcapil Kota Surabaya (Musea Surabaya)', 'BAIK', '2015-05-03'),
(44, 'SIOLA-REG-P1886', 'Buku Register Pencatatan Perkawinan 1886', 'NASKAH', 'Surabaya, Jawa Timur', '1886', 'Kertas arsip kolonial', 'Ruang Arsip Kependudukan', NULL, 'Dispendukcapil Kota Surabaya (Musea Surabaya)', 'BAIK', '2015-05-03'),
(45, 'SIOLA-REG-P1887', 'Buku Register Pencatatan Perkawinan 1887', 'NASKAH', 'Surabaya, Jawa Timur', '1887', 'Kertas arsip kolonial', 'Ruang Arsip Kependudukan', NULL, 'Dispendukcapil Kota Surabaya (Musea Surabaya)', 'BAIK', '2015-05-03'),
(46, 'SIOLA-NSK-002', 'Buku Administrasi Dinas Pendapatan', 'NASKAH', 'Surabaya, Jawa Timur', '1921-1970', 'Kertas buku besar', 'Ruang Arsip Pemerintahan', NULL, 'Dinas Pendapatan Kota Surabaya', 'CUKUP', '2015-05-03'),
(47, 'SIOLA-NSK-003', 'Dokumen Kuno Berbahasa Belanda', 'NASKAH', 'Surabaya, Jawa Timur', '', 'Kertas arsip kolonial', 'Ruang Arsip Kependudukan', '/com/museummate/images/koleksi/peta_kuno_surabaya.jpg', 'Inventaris Museum Surabaya', 'CUKUP', '2015-05-03'),
(48, 'SIOLA-NSK-004', 'Uang Kertas Kuno', 'NASKAH', 'Surabaya, Jawa Timur', '', 'Kertas uang serat kapas', 'Vitrin Numismatik', '/com/museummate/images/koleksi/uang_bi_kebudayaan_1952.jpg', 'Inventaris Museum Surabaya', 'BAIK', '2015-05-03'),

-- LUKISAN (2 item unik — tanpa duplikat)
(49, 'SIOLA-LUK-001', 'Lukisan Gedung Siola Tempo Dulu', 'LUKISAN', 'Surabaya, Jawa Timur', '', 'Kanvas & cat', 'Galeri Utama Museum Surabaya', '/com/museummate/images/koleksi/luk_surabaya.jpg', 'Inventaris Museum Surabaya', 'BAIK', '2015-05-03'),
(50, 'SIOLA-LUK-002', 'Foto Wali Kota Surabaya (Sejak 1916 - A. Meyroos)', 'LUKISAN', 'Surabaya, Jawa Timur', '1916-sekarang', 'Foto cetak berbingkai', 'Pintu Masuk Museum', '/com/museummate/images/koleksi/luk_burgemeester.jpg', 'Pemerintah Kota Surabaya', 'BAIK', '2015-05-03'),

-- FOSIL (1 item unik)
(51, 'SIOLA-FOS-001', 'Fosil Prasejarah', 'FOSIL', 'Jawa Timur', 'Prasejarah', 'Fosil termineralisasi', 'Zona Linimasa Prasejarah (Revitalisasi 2024)', '/com/museummate/images/koleksi/fosil_kerang_purba.jpg', 'Inventaris Museum Surabaya', 'BAIK', '2024-05-03');

-- 3A. Sub-Tabel Artefak (31 item)
INSERT INTO koleksi_artefak (id_koleksi, era_dinasti, fungsi_objek, inskripsi_ornamen) VALUES
(1,  'Kolonial (1930)', 'Transportasi rel bertenaga uap', 'Lokomotif uap bersejarah di depan Gedung Siola'),
(2,  'Modern / Historis', 'Armada pemadam kebakaran', 'Dipajang bersebelahan dengan lokomotif uap'),
(3,  'Kolonial Belanda', 'Pakaian dan peralatan pemadam kebakaran', 'Seragam dinas & perlengkapan pemadam era kolonial'),
(4,  'Pasca Kemerdekaan', 'Transportasi tradisional sif siang', 'Berwarna biru-putih (per sumber)'),
(5,  'Pasca Kemerdekaan', 'Transportasi tradisional sif malam', 'Becak khusus operasional malam Surabaya'),
(6,  'Pasca Kemerdekaan', 'Angkutan serbaguna', 'Angkutan serbaguna khas Surabaya'),
(7,  'Pasca Kemerdekaan', 'Angkutan kota tradisional', 'Kendaraan roda tiga angkutan warga'),
(8,  'Pasca Kemerdekaan', 'Angkutan kota roda tiga', 'Koleksi pelengkap Dinas Perhubungan Surabaya'),
(9,  'Historis Kota', 'Pengatur lalu lintas', 'Lampu lalu lintas lawas Kota Surabaya'),
(10, 'Kolonial / Historis', 'Persenjataan artileri historis', 'Sempat dibawa ke Museum Trowulan lalu dikembalikan ke Surabaya'),
(11, 'Historis Pemerintahan', 'Peralatan kantor pemerintahan lama', 'Mesin ketik mekanik administrasi kota'),
(12, 'Historis Komunikasi', 'Alat komunikasi', 'Telepon putar antik'),
(13, 'Historis Komunikasi', 'Perangkat siaran radio', 'Radio tabung lawas'),
(14, 'Historis Komunikasi', 'Perangkat siaran televisi', 'Televisi tabung lawas'),
(15, 'Era Musik Surabaya', 'Benda memorabilia musisi Gombloh', 'Piano antik milik musisi legendaris Surabaya Gombloh'),
(16, 'Era Pergerakan Nasional', 'Benda memorabilia pencipta lagu Indonesia Raya (replika)', 'Replika biola W.R. Supratman'),
(17, 'Tradisional Jawa Timur', 'Kesenian pertunjukan wayang', 'Koleksi wayang khas Jawa Timur'),
(18, 'Tradisional Jawa Timur', 'Busana adat daerah', 'Pakaian adat Jawa Timur'),
(19, 'Tradisional Jawa Timur', 'Diorama dapur tradisional', 'Replika dapur rumah kuno Jawa Timur'),
(20, 'Historis Medis', 'Alat diagnostik radiologi', 'Mesin rontgen kuno layanan medis Surabaya'),
(21, 'Historis Medis', 'Peralatan kebidanan dan persalinan', 'Meja persalinan kuno'),
(22, 'Historis Medis', 'Peralatan pemeriksaan gigi', 'Kursi pemeriksaan pasien dokter gigi kuno'),
(23, 'Historis Medis', 'Alat bantu mobilitas pasien', 'Kursi roda kayu kuno'),
(24, 'Kolonial', 'Alat musik akustik era kolonial', 'Piano kuno peninggalan era kolonial'),
(25, 'Kolonial', 'Perlengkapan jamuan makan', 'Satu set alat makan era kolonial'),
(26, 'Pendudukan Jepang', 'Seragam militer', 'Seragam tentara Jepang masa pendudukan'),
(27, 'Pemerintahan Kota Surabaya', 'Penghargaan prestasi kota', 'Piala dan trofi penghargaan Pemkot Surabaya'),
(28, 'Kolonial / Historis', 'Perabot interior', 'Meja konferensi, kursi, lemari kayu, dan papan tulis'),
(29, 'Historis Numismatik', 'Alat tukar koin masa lampau', 'Koleksi koin kuno Museum Surabaya'),
(30, 'Prasejarah', 'Perkakas batu manusia purba', 'Bagian awal tata pamer linimasa pasca revitalisasi 2024'),
(31, 'Majapahit; Singasari', 'Replika artefak kerajaan klasik', 'Replika benda peninggalan Kerajaan Majapahit dan Singasari');

-- 3B. Sub-Tabel Naskah (17 item)
INSERT INTO koleksi_naskah (id_koleksi, bahasa, aksara, alas_naskah, jumlah_halaman) VALUES
(32, 'Belanda', 'Latin', 'Kertas arsip', 120),
(33, 'Belanda', 'Latin', 'Kertas register', 100),
(34, 'Belanda', 'Latin', 'Kertas register', 100),
(35, 'Belanda', 'Latin', 'Kertas register', 100),
(36, 'Belanda', 'Latin', 'Kertas register', 100),
(37, 'Belanda', 'Latin', 'Kertas register', 100),
(38, 'Belanda', 'Latin', 'Kertas register', 100),
(39, 'Belanda', 'Latin', 'Kertas register', 100),
(40, 'Belanda', 'Latin', 'Kertas register', 100),
(41, 'Belanda', 'Latin', 'Kertas register', 100),
(42, 'Belanda', 'Latin', 'Kertas register', 100),
(43, 'Belanda', 'Latin', 'Kertas register', 100),
(44, 'Belanda', 'Latin', 'Kertas register', 100),
(45, 'Belanda', 'Latin', 'Kertas register', 100),
(46, 'Belanda / Indonesia', 'Latin', 'Kertas buku besar', 150),
(47, 'Belanda', 'Latin', 'Kertas arsip', 50),
(48, 'Indonesia / Belanda', 'Latin', 'Kertas uang', 1);

-- 3C. Sub-Tabel Lukisan (2 item unik)
INSERT INTO koleksi_lukisan (id_koleksi, seniman, teknik_media, dimensi, ada_bingkai) VALUES
(49, 'Tidak tercatat di sumber publik', 'Lukisan kanvas', 'Tidak tercatat di sumber', TRUE),
(50, 'Dokumentasi Pemkot Surabaya', 'Foto cetak berbingkai (sejak 1916, A. Meyroos)', 'Berbingkai standar galeri', TRUE);

-- 3D. Sub-Tabel Fosil (1 item unik)
INSERT INTO koleksi_fosil (id_koleksi, nama_ilmiah_taksa, bagian_anatomi, formasi_geologi) VALUES
(51, 'Belum dirinci (perlu survei langsung)', 'Spesimen fosil prasejarah', 'Tata pamer linimasa prasejarah');

-- 4. Seed Riwayat Pemeriksaan Fisik (mencakup riwayat historis, bulan ini, dan minggu ini + foto bukti)
INSERT INTO pemeriksaan (id_koleksi, id_pengguna, tanggal_pemeriksaan, kondisi_hasil, tindakan, catatan, foto_kondisi) VALUES
-- Historis (2-4 bulan lalu untuk grafik tren kondisi)
(32, 4, DATE_SUB(CURDATE(), INTERVAL 120 DAY), 'CUKUP', 'Inspeksi awal kelembaban ruang arsip Hindia Belanda', 'Kondisi kertas arsip stabil, perlu pemantauan RH berkala.', '/com/museummate/images/koleksi/nsk_manuskrip.jpg'),
(49, 5, DATE_SUB(CURDATE(), INTERVAL 110 DAY), 'CUKUP', 'Pembersihan debu awal permukaan lukisan Gedung Siola', 'Pigura aman, debu halus dibersihkan menggunakan kuas lembut.', '/com/museummate/images/koleksi/luk_surabaya.jpg'),
(1,  3, DATE_SUB(CURDATE(), INTERVAL 95 DAY),  'RUSAK_RINGAN', 'Pembersihan karat permukaan bodi lokomotif uap', 'Ditemukan oksidasi ringan di bagian roda besi, sudah dioles pelindung karat.', '/com/museummate/images/koleksi/lokomotif_uap_siola.jpg'),
(51, 6, DATE_SUB(CURDATE(), INTERVAL 90 DAY),  'BAIK', 'Pengukuran mikroklimat vitrin fosil prasejarah', 'Kelembaban vitrin stabil, spesimen bebas penggaraman.', '/com/museummate/images/koleksi/fosil_kerang_purba.jpg'),
(24, 3, DATE_SUB(CURDATE(), INTERVAL 60 DAY),  'RUSAK_BERAT', 'Pengeringan ruang humiditas & stabilisasi rangka kayu Piano Kuno', 'Kayu rangka akustik kolonial membutuhkan konservasi lanjutan.', '/com/museummate/images/koleksi/art_piano.jpg'),
(33, 4, DATE_SUB(CURDATE(), INTERVAL 45 DAY),  'RUSAK_RINGAN', 'Fumigasi preventif & penggantian amplop bebas asam Buku Register 1837', 'Lembar awal menunjukkan gejala foxing ringan, sudah distabilkan.', '/com/museummate/images/koleksi/naskah_pegon_kuno.jpg'),

-- Bulan ini (12-18 hari lalu)
(2,  3, DATE_SUB(CURDATE(), INTERVAL 18 DAY),  'BAIK', 'Pembersihan bodi, pengecekan ban & pelapisan wax Mobil Pemadam Kebakaran', 'Cat merah mengkilap bebas debu dan kondisi rangka kokoh.', '/com/museummate/images/koleksi/mobil_pemadam_brandweer.jpg'),
(51, 6, DATE_SUB(CURDATE(), INTERVAL 12 DAY),  'BAIK', 'Pembersihan kuas halus & kalibrasi termohigrometer vitrin Fosil Prasejarah', 'Spesimen utuh, bebas getaran dan kelembaban berlebih.', '/com/museummate/images/koleksi/fosil_kerang_purba.jpg'),

-- Minggu ini (1-5 hari lalu)
(15, 3, DATE_SUB(CURDATE(), INTERVAL 5 DAY),   'RUSAK_RINGAN', 'Pembersihan debu tuts & pemeriksaan kelembaban Piano Antik Gombloh', 'Permukaan kayu bersih, beberapa senar memerlukan penyetelan konservatif.', '/com/museummate/images/koleksi/grand_piano_1895.jpg'),
(48, 4, DATE_SUB(CURDATE(), INTERVAL 3 DAY),   'BAIK', 'Penggantian silika gel vitrin & kontrol RH koleksi Uang Kertas Kuno', 'Kelembaban relatif vitrin stabil di 47% RH, kertas aman tanpa jamur.', '/com/museummate/images/koleksi/uang_bi_kebudayaan_1952.jpg'),
(49, 5, DATE_SUB(CURDATE(), INTERVAL 1 DAY),   'BAIK', 'Pembersihan debu mikrofiber & inspeksi pigura Lukisan Gedung Siola Tempo Dulu', 'Permukaan cat bersih merata, bingkai kokoh bebas rayap.', '/com/museummate/images/koleksi/luk_surabaya.jpg');

-- 5. Seed Jadwal Perawatan Konservasi Rutin
INSERT INTO jadwal_perawatan (id_koleksi, tanggal_rencana, kegiatan, keterangan, status) VALUES
-- Terlambat (Overdue)
(24, DATE_SUB(CURDATE(), INTERVAL 6 DAY),  'Konservasi Rangka Kayu & Tuts Piano Kuno Kolonial', 'Jadwal prioritas tinggi untuk penanganan kayu getas era kolonial.', 'DIRENCANAKAN'),
(33, DATE_SUB(CURDATE(), INTERVAL 2 DAY),  'Laminasi Kertas Jepang Buku Register Pencatatan Kelahiran 1837', 'Sterilisasi dan konsolidasi lembar arsip kolonial abad ke-19.', 'DIRENCANAKAN'),
-- Mendatang (Jadwal Rutin)
(48, DATE_ADD(CURDATE(), INTERVAL 1 DAY),  'Penggantian Silika Gel & Kontrol RH Vitrin Uang Kertas Kuno', 'Menjaga kelembaban relatif 45-50% pada lemari display numismatik.', 'DIRENCANAKAN'),
(50, DATE_ADD(CURDATE(), INTERVAL 2 DAY),  'Pembersihan Kaca & Inspeksi Bingkai Foto Wali Kota Surabaya', 'Pengecekan rutin koleksi foto berbingkai di area pintu masuk museum.', 'DIRENCANAKAN'),
(1,  DATE_ADD(CURDATE(), INTERVAL 4 DAY),  'Aplikasi Anti-Karat & Pembersihan Bodi Lokomotif Uap 1930', 'Perawatan berkala area eksterior depan Gedung Siola.', 'DIRENCANAKAN'),
(15, DATE_ADD(CURDATE(), INTERVAL 6 DAY),  'Pembersihan & Kontrol Kelembaban Piano Antik Gombloh', 'Perawatan rutin memorabilia musik di Galeri Musik & Budaya Pop.', 'DIRENCANAKAN'),
(32, DATE_ADD(CURDATE(), INTERVAL 9 DAY),  'Inspeksi Kelembaban & Folder Bebas Asam Arsip Hindia Belanda', 'Pemantauan berkala arsip kependudukan sejak 1837.', 'DIRENCANAKAN'),
(51, DATE_ADD(CURDATE(), INTERVAL 14 DAY), 'Inspeksi Penggaraman & Kalibrasi Vitrin Fosil Prasejarah', 'Pemantauan mikro-iklim spesimen prasejarah.', 'DIRENCANAKAN'),
-- Riwayat Selesai
(2,  DATE_SUB(CURDATE(), INTERVAL 18 DAY), 'Pembersihan & Pelapisan Wax Mobil Pemadam Kebakaran', 'Perawatan bulanan selesai dilaksanakan oleh tim konservasi.', 'SELESAI'),
(12, DATE_SUB(CURDATE(), INTERVAL 22 DAY), 'Pembersihan Bakelit & Kontak Logam Telepon Kuno', 'Perawatan rutin koleksi komunikasi selesai dilaksanakan.', 'SELESAI');

-- 6. Seed Log Audit Aktivitas Pengguna
INSERT INTO log_aktivitas (id_pengguna, jenis_aksi, tabel_terkait, keterangan, waktu) VALUES
(1, 'LOGIN',  'pengguna', 'Administrator Ahmad Syifa berhasil masuk ke sistem MuseumMate.', DATE_SUB(NOW(), INTERVAL 3 DAY)),
(1, 'TAMBAH', 'koleksi', 'Sinkronisasi 51 data koleksi terverifikasi Museum Surabaya (Gedung Siola) tanpa duplikat.', DATE_SUB(NOW(), INTERVAL 3 DAY)),
(3, 'TAMBAH', 'pemeriksaan', 'Mencatat hasil perawatan Piano Antik Gombloh (SIOLA-ART-015).', DATE_SUB(NOW(), INTERVAL 2 DAY)),
(4, 'TAMBAH', 'pemeriksaan', 'Mencatat penggantian silika gel vitrin Uang Kertas Kuno (SIOLA-NSK-004).', DATE_SUB(NOW(), INTERVAL 1 DAY)),
(5, 'TAMBAH', 'pemeriksaan', 'Mencatat pembersihan mikrofiber Lukisan Gedung Siola Tempo Dulu (SIOLA-LUK-001).', DATE_SUB(NOW(), INTERVAL 1 DAY));
