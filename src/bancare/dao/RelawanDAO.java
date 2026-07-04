package bancare.dao;

import bancare.model.Relawan;
import bancare.util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RelawanDAO implements bancare.controller.IPendataanRelawan {
    
    public boolean insert(Relawan relawan) {
        String query = "INSERT INTO relawan (nik, nama_lengkap, jenis_kelamin, no_telepon, email, keahlian, status, id_posko, status_verifikasi) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            
            ps.setString(1, relawan.getNik());
            ps.setString(2, relawan.getNamaLengkap());
            ps.setString(3, relawan.getJenisKelamin());
            ps.setString(4, relawan.getNoTelepon());
            ps.setString(5, relawan.getEmail());
            ps.setString(6, relawan.getKeahlian());
            ps.setString(7, relawan.getStatus());
            ps.setInt(8, relawan.getIdPosko());
            ps.setString(9, relawan.getStatusVerifikasi());
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean update(Relawan relawan) {
        String query = "UPDATE relawan SET nik = ?, nama_lengkap = ?, jenis_kelamin = ?, no_telepon = ?, email = ?, keahlian = ?, status = ?, id_posko = ?, status_verifikasi = ? WHERE id_relawan = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            
            ps.setString(1, relawan.getNik());
            ps.setString(2, relawan.getNamaLengkap());
            ps.setString(3, relawan.getJenisKelamin());
            ps.setString(4, relawan.getNoTelepon());
            ps.setString(5, relawan.getEmail());
            ps.setString(6, relawan.getKeahlian());
            ps.setString(7, relawan.getStatus());
            ps.setInt(8, relawan.getIdPosko());
            ps.setString(9, relawan.getStatusVerifikasi());
            ps.setInt(10, relawan.getIdRelawanAsInt());
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // --- IPendataanRelawan Implementation ---
    @Override
    public void tambahRelawan(Relawan relawan) {
        insert(relawan);
    }

    @Override
    public void ubahDataRelawan(Relawan relawan) {
        update(relawan);
    }

    @Override
    public List<Relawan> lihatDataRelawan() {
        return getAll();
    }
    
    public boolean delete(int idRelawan) {
        String query = "DELETE FROM relawan WHERE id_relawan = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            
            ps.setInt(1, idRelawan);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public Relawan getById(int idRelawan) {
        String query = "SELECT * FROM relawan WHERE id_relawan = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            
            ps.setInt(1, idRelawan);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapResultSetToRelawan(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    public List<Relawan> getAll() {
        List<Relawan> list = new ArrayList<>();
        String query = "SELECT * FROM relawan ORDER BY id_relawan ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                list.add(mapResultSetToRelawan(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
    
    public List<Relawan> getByStatus(String status) {
        List<Relawan> list = new ArrayList<>();
        String query = "SELECT * FROM relawan WHERE status = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            
            ps.setString(1, status);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapResultSetToRelawan(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
    
    private Relawan mapResultSetToRelawan(ResultSet rs) throws SQLException {
        Relawan r = new Relawan();
        r.setIdRelawan(rs.getInt("id_relawan"));
        r.setNik(rs.getString("nik"));
        r.setNamaLengkap(rs.getString("nama_lengkap"));
        r.setJenisKelamin(rs.getString("jenis_kelamin"));
        r.setNoTelepon(rs.getString("no_telepon"));
        r.setEmail(rs.getString("email"));
        r.setKeahlian(rs.getString("keahlian"));
        r.setStatus(rs.getString("status"));
        r.setIdPosko(rs.getInt("id_posko"));
        r.setStatusVerifikasi(rs.getString("status_verifikasi"));
        r.setCreatedAt(rs.getTimestamp("created_at"));
        r.setUpdatedAt(rs.getTimestamp("updated_at"));
        return r;
    }
}
