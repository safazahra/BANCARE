package bancare.dao;

import bancare.model.Korban;
import bancare.util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class KorbanDAO implements bancare.controller.IPendataanKorban, bancare.controller.IVerifikasiData {
    
    public boolean insert(Korban korban) {
        String query = "INSERT INTO korban (nik, nama_lengkap, usia, jenis_kelamin, alamat, no_telepon, status_kesehatan, kebutuhan_mendesak, status_verifikasi, skor_prioritas, id_posko, jumlah_anggota_keluarga) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            
            ps.setString(1, korban.getNik());
            ps.setString(2, korban.getNamaLengkap());
            ps.setInt(3, korban.getUsia());
            ps.setString(4, korban.getJenisKelamin());
            ps.setString(5, korban.getAlamat());
            ps.setString(6, korban.getNoTelepon());
            ps.setString(7, korban.getStatusKesehatan());
            ps.setString(8, korban.getKebutuhanMendesak());
            ps.setString(9, korban.getStatusVerifikasi());
            ps.setDouble(10, korban.getSkorPrioritas());
            ps.setInt(11, korban.getIdPosko());
            ps.setInt(12, korban.getJumlahAnggotaKeluarga());
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean update(Korban korban) {
        String query = "UPDATE korban SET nik = ?, nama_lengkap = ?, usia = ?, jenis_kelamin = ?, alamat = ?, no_telepon = ?, status_kesehatan = ?, kebutuhan_mendesak = ?, status_verifikasi = ?, skor_prioritas = ?, id_posko = ?, jumlah_anggota_keluarga = ? WHERE id_korban = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            
            ps.setString(1, korban.getNik());
            ps.setString(2, korban.getNamaLengkap());
            ps.setInt(3, korban.getUsia());
            ps.setString(4, korban.getJenisKelamin());
            ps.setString(5, korban.getAlamat());
            ps.setString(6, korban.getNoTelepon());
            ps.setString(7, korban.getStatusKesehatan());
            ps.setString(8, korban.getKebutuhanMendesak());
            ps.setString(9, korban.getStatusVerifikasi());
            ps.setDouble(10, korban.getSkorPrioritas());
            ps.setInt(11, korban.getIdPosko());
            ps.setInt(12, korban.getJumlahAnggotaKeluarga());
            ps.setInt(13, korban.getIdKorbanAsInt());
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // --- IPendataanKorban Implementation ---
    @Override
    public void tambahKorban(Korban korban) {
        insert(korban);
    }

    @Override
    public void ubahDataKorban(Korban korban) {
        update(korban);
    }

    @Override
    public List<Korban> lihatDataKorban() {
        return getAll();
    }

    // --- IVerifikasiData Implementation ---
    @Override
    public boolean verifikasiData(String type, int id) {
        String query;
        if ("korban".equalsIgnoreCase(type)) {
            query = "UPDATE korban SET status_verifikasi = 'Diverifikasi' WHERE id_korban = ?";
        } else if ("relawan".equalsIgnoreCase(type)) {
            query = "UPDATE relawan SET status_verifikasi = 'Diverifikasi' WHERE id_relawan = ?";
        } else if ("posko".equalsIgnoreCase(type)) {
            query = "UPDATE posko SET status_verifikasi = 'Diverifikasi' WHERE id_posko = ?";
        } else if ("bantuan".equalsIgnoreCase(type)) {
            query = "UPDATE bantuan SET status_verifikasi = 'Diverifikasi' WHERE id_bantuan = ?";
        } else {
            return false;
        }
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public void tolakData(String type, int id) {
        String query;
        if ("korban".equalsIgnoreCase(type)) {
            query = "UPDATE korban SET status_verifikasi = 'Ditolak' WHERE id_korban = ?";
        } else if ("relawan".equalsIgnoreCase(type)) {
            query = "UPDATE relawan SET status_verifikasi = 'Ditolak' WHERE id_relawan = ?";
        } else if ("posko".equalsIgnoreCase(type)) {
            query = "UPDATE posko SET status_verifikasi = 'Ditolak' WHERE id_posko = ?";
        } else if ("bantuan".equalsIgnoreCase(type)) {
            query = "UPDATE bantuan SET status_verifikasi = 'Ditolak' WHERE id_bantuan = ?";
        } else {
            return;
        }
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    public boolean delete(int idKorban) {
        String query = "DELETE FROM korban WHERE id_korban = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            
            ps.setInt(1, idKorban);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public Korban getById(int idKorban) {
        String query = "SELECT * FROM korban WHERE id_korban = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            
            ps.setInt(1, idKorban);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapResultSetToKorban(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    public List<Korban> getAll() {
        List<Korban> list = new ArrayList<>();
        String query = "SELECT * FROM korban ORDER BY id_korban ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                list.add(mapResultSetToKorban(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
    public List<Korban> search(String queryText) {
        List<Korban> list = new ArrayList<>();
        String query = "SELECT * FROM korban WHERE (nama_lengkap LIKE ? OR NIK LIKE ?) AND NIK NOT LIKE 'POSKO_%' ORDER BY id_korban DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, "%" + queryText + "%");
            ps.setString(2, "%" + queryText + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapResultSetToKorban(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Korban> getByPrioritas() {
        List<Korban> list = new ArrayList<>();
        String query = "SELECT * FROM korban WHERE status_verifikasi = 'Diverifikasi' AND NIK NOT LIKE 'POSKO_%' ORDER BY skor_prioritas DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                list.add(mapResultSetToKorban(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
    
    public List<Korban> getByPosko(int idPosko) {
        List<Korban> list = new ArrayList<>();
        String query = "SELECT * FROM korban WHERE id_posko = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            
            ps.setInt(1, idPosko);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapResultSetToKorban(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
    
    public boolean updateSkorPrioritas(int idKorban, double skor) {
        String query = "UPDATE korban SET skor_prioritas = ? WHERE id_korban = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            
            ps.setDouble(1, skor);
            ps.setInt(2, idKorban);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    private Korban mapResultSetToKorban(ResultSet rs) throws SQLException {
        Korban k = new Korban();
        k.setIdKorban(rs.getInt("id_korban"));
        k.setNik(rs.getString("nik"));
        k.setNamaLengkap(rs.getString("nama_lengkap"));
        k.setUsia(rs.getInt("usia"));
        k.setJenisKelamin(rs.getString("jenis_kelamin"));
        k.setAlamat(rs.getString("alamat"));
        k.setNoTelepon(rs.getString("no_telepon"));
        k.setStatusKesehatan(rs.getString("status_kesehatan"));
        k.setKebutuhanMendesak(rs.getString("kebutuhan_mendesak"));
        k.setStatusVerifikasi(rs.getString("status_verifikasi"));
        k.setSkorPrioritas(rs.getDouble("skor_prioritas"));
        k.setIdPosko(rs.getInt("id_posko"));
        k.setJumlahAnggotaKeluarga(rs.getInt("jumlah_anggota_keluarga"));
        k.setCreatedAt(rs.getTimestamp("created_at"));
        k.setUpdatedAt(rs.getTimestamp("updated_at"));
        return k;
    }
}
