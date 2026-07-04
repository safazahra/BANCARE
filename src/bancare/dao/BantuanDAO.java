package bancare.dao;

import bancare.model.Bantuan;
import bancare.util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BantuanDAO {
    
    public boolean insert(Bantuan bantuan) {
        String query = "INSERT INTO bantuan (jenis_bantuan, deskripsi, jumlah, satuan, sumber_bantuan, tanggal_diterima, status_distribusi, id_posko, status_verifikasi) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            
            ps.setString(1, bantuan.getJenisBantuan());
            ps.setString(2, bantuan.getDeskripsi());
            ps.setDouble(3, bantuan.getJumlah());
            ps.setString(4, bantuan.getSatuan());
            ps.setString(5, bantuan.getSumberBantuan());
            ps.setDate(6, bantuan.getTanggalDiterima());
            ps.setString(7, bantuan.getStatusDistribusi());
            ps.setInt(8, bantuan.getIdPosko());
            ps.setString(9, bantuan.getStatusVerifikasi());
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean update(Bantuan bantuan) {
        String query = "UPDATE bantuan SET jenis_bantuan = ?, deskripsi = ?, jumlah = ?, satuan = ?, sumber_bantuan = ?, tanggal_diterima = ?, status_distribusi = ?, id_posko = ?, status_verifikasi = ? WHERE id_bantuan = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            
            ps.setString(1, bantuan.getJenisBantuan());
            ps.setString(2, bantuan.getDeskripsi());
            ps.setDouble(3, bantuan.getJumlah());
            ps.setString(4, bantuan.getSatuan());
            ps.setString(5, bantuan.getSumberBantuan());
            ps.setDate(6, bantuan.getTanggalDiterima());
            ps.setString(7, bantuan.getStatusDistribusi());
            ps.setInt(8, bantuan.getIdPosko());
            ps.setString(9, bantuan.getStatusVerifikasi());
            ps.setInt(10, bantuan.getIdBantuanAsInt());
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean delete(int idBantuan) {
        String query = "DELETE FROM bantuan WHERE id_bantuan = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            
            ps.setInt(1, idBantuan);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public Bantuan getById(int idBantuan) {
        String query = "SELECT * FROM bantuan WHERE id_bantuan = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            
            ps.setInt(1, idBantuan);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapResultSetToBantuan(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    public List<Bantuan> getAll() {
        List<Bantuan> list = new ArrayList<>();
        String query = "SELECT * FROM bantuan ORDER BY id_bantuan DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                list.add(mapResultSetToBantuan(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
    
    public List<Bantuan> getByStatus(String status) {
        List<Bantuan> list = new ArrayList<>();
        String query = "SELECT * FROM bantuan WHERE status_distribusi = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            
            ps.setString(1, status);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapResultSetToBantuan(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
    
    private Bantuan mapResultSetToBantuan(ResultSet rs) throws SQLException {
        Bantuan b = new Bantuan();
        b.setIdBantuan(rs.getInt("id_bantuan"));
        b.setJenisBantuan(rs.getString("jenis_bantuan"));
        b.setDeskripsi(rs.getString("deskripsi"));
        b.setJumlah(rs.getDouble("jumlah"));
        b.setSatuan(rs.getString("satuan"));
        b.setSumberBantuan(rs.getString("sumber_bantuan"));
        b.setTanggalDiterima(rs.getDate("tanggal_diterima"));
        b.setStatusDistribusi(rs.getString("status_distribusi"));
        b.setIdPosko(rs.getInt("id_posko"));
        b.setStatusVerifikasi(rs.getString("status_verifikasi"));
        b.setCreatedAt(rs.getTimestamp("created_at"));
        b.setUpdatedAt(rs.getTimestamp("updated_at"));
        return b;
    }
}
