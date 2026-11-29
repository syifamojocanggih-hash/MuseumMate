package com.museummate.dao;

import com.museummate.model.Pengguna;
import com.museummate.model.PeranPengguna;
import com.museummate.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object untuk operasi tabel pengguna.
 */
public class PenggunaDAO {

    public Pengguna findByUsername(String username) throws SQLException {
        String sql = "SELECT * FROM pengguna WHERE username = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToPengguna(rs);
                }
            }
        }
        return null;
    }

    public Pengguna findById(int id) throws SQLException {
        String sql = "SELECT * FROM pengguna WHERE id_pengguna = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToPengguna(rs);
                }
            }
        }
        return null;
    }

    public List<Pengguna> findAll() throws SQLException {
        List<Pengguna> list = new ArrayList<>();
        String sql = "SELECT * FROM pengguna ORDER BY nama_lengkap ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapResultSetToPengguna(rs));
            }
        }
        return list;
    }

    public boolean save(Pengguna user) throws SQLException {
        String sql = "INSERT INTO pengguna (username, password_hash, nama_lengkap, peran, spesialisasi, is_aktif) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPasswordHash());
            ps.setString(3, user.getNamaLengkap());
            ps.setString(4, user.getPeran().name());
            ps.setString(5, user.getSpesialisasi() != null ? user.getSpesialisasi() : "SEMUA");
            ps.setBoolean(6, user.isAktif());

            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        user.setIdPengguna(generatedKeys.getInt(1));
                    }
                }
                return true;
            }
        }
        return false;
    }

    public boolean update(Pengguna user, boolean updatePassword) throws SQLException {
        String sql;
        if (updatePassword) {
            sql = "UPDATE pengguna SET username = ?, password_hash = ?, nama_lengkap = ?, peran = ?, spesialisasi = ?, is_aktif = ? WHERE id_pengguna = ?";
        } else {
            sql = "UPDATE pengguna SET username = ?, nama_lengkap = ?, peran = ?, spesialisasi = ?, is_aktif = ? WHERE id_pengguna = ?";
        }

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            int idx = 1;
            ps.setString(idx++, user.getUsername());
            if (updatePassword) {
                ps.setString(idx++, user.getPasswordHash());
            }
            ps.setString(idx++, user.getNamaLengkap());
            ps.setString(idx++, user.getPeran().name());
            ps.setString(idx++, user.getSpesialisasi() != null ? user.getSpesialisasi() : "SEMUA");
            ps.setBoolean(idx++, user.isAktif());
            ps.setInt(idx, user.getIdPengguna());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateStatusAktif(int idPengguna, boolean aktif) throws SQLException {
        String sql = "UPDATE pengguna SET is_aktif = ? WHERE id_pengguna = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, aktif);
            ps.setInt(2, idPengguna);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        String updateLog = "UPDATE log_aktivitas SET id_pengguna = NULL WHERE id_pengguna = ?";
        String updatePem = "UPDATE pemeriksaan p " +
                           "JOIN koleksi k ON p.id_koleksi = k.id_koleksi " +
                           "SET p.id_pengguna = CASE k.kategori " +
                           "    WHEN 'ARTEFAK' THEN 3 " +
                           "    WHEN 'NASKAH' THEN 4 " +
                           "    WHEN 'LUKISAN' THEN 5 " +
                           "    WHEN 'FOSIL' THEN 6 " +
                           "    ELSE 1 " +
                           "END " +
                           "WHERE p.id_pengguna = ?";
        String sql = "DELETE FROM pengguna WHERE id_pengguna = ?";
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement psLog = conn.prepareStatement(updateLog)) {
                    psLog.setInt(1, id);
                    psLog.executeUpdate();
                }
                try (PreparedStatement psPem = conn.prepareStatement(updatePem)) {
                    psPem.setInt(1, id);
                    psPem.executeUpdate();
                }
                int affected;
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setInt(1, id);
                    affected = ps.executeUpdate();
                }
                conn.commit();
                return affected > 0;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    private Pengguna mapResultSetToPengguna(ResultSet rs) throws SQLException {
        Pengguna p = new Pengguna();
        p.setIdPengguna(rs.getInt("id_pengguna"));
        p.setUsername(rs.getString("username"));
        p.setPasswordHash(rs.getString("password_hash"));
        p.setNamaLengkap(rs.getString("nama_lengkap"));
        p.setPeran(PeranPengguna.fromString(rs.getString("peran")));
        try {
            p.setSpesialisasi(rs.getString("spesialisasi"));
        } catch (SQLException ignored) {
            p.setSpesialisasi("SEMUA");
        }
        try {
            p.setAktif(rs.getBoolean("is_aktif"));
        } catch (SQLException ignored) {
            p.setAktif(true);
        }
        Timestamp ts = rs.getTimestamp("dibuat_pada");
        if (ts != null) {
            p.setDibuatPada(ts.toLocalDateTime());
        }
        return p;
    }
}
