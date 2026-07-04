package bancare.dao;

import bancare.model.Pengguna;
import bancare.util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PenggunaDAO {
    
    public Pengguna login(String username, String password) {
        String query = "SELECT * FROM pengguna WHERE username = ? AND password = ? AND status = 'aktif'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            
            ps.setString(1, username);
            ps.setString(2, password);
            
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapResultSetToPengguna(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    public boolean insert(Pengguna pengguna) {
        String query = "INSERT INTO pengguna (username, password, nama_lengkap, role, email, no_telepon, status) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            
            ps.setString(1, pengguna.getUsername());
            ps.setString(2, pengguna.getPassword());
            ps.setString(3, pengguna.getNamaLengkap());
            ps.setString(4, pengguna.getRole());
            ps.setString(5, pengguna.getEmail());
            ps.setString(6, pengguna.getNoTelepon());
            ps.setString(7, pengguna.getStatus());
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean update(Pengguna pengguna) {
        String query = "UPDATE pengguna SET password = ?, nama_lengkap = ?, role = ?, email = ?, no_telepon = ?, status = ? WHERE id_pengguna = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            
            ps.setString(1, pengguna.getPassword());
            ps.setString(2, pengguna.getNamaLengkap());
            ps.setString(3, pengguna.getRole());
            ps.setString(4, pengguna.getEmail());
            ps.setString(5, pengguna.getNoTelepon());
            ps.setString(6, pengguna.getStatus());
            ps.setInt(7, pengguna.getIdPenggunaAsInt());
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean delete(int idPengguna) {
        String query = "DELETE FROM pengguna WHERE id_pengguna = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            
            ps.setInt(1, idPengguna);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public Pengguna getById(int idPengguna) {
        String query = "SELECT * FROM pengguna WHERE id_pengguna = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            
            ps.setInt(1, idPengguna);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapResultSetToPengguna(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    public List<Pengguna> getAll() {
        List<Pengguna> list = new ArrayList<>();
        String query = "SELECT * FROM pengguna ORDER BY id_pengguna DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                list.add(mapResultSetToPengguna(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
    
    private Pengguna mapResultSetToPengguna(ResultSet rs) throws SQLException {
        Pengguna p = new Pengguna();
        p.setIdPengguna(rs.getInt("id_pengguna"));
        p.setUsername(rs.getString("username"));
        p.setPassword(rs.getString("password"));
        p.setNamaLengkap(rs.getString("nama_lengkap"));
        p.setRole(rs.getString("role"));
        p.setEmail(rs.getString("email"));
        p.setNoTelepon(rs.getString("no_telepon"));
        p.setStatus(rs.getString("status"));
        p.setCreatedAt(rs.getTimestamp("created_at"));
        p.setUpdatedAt(rs.getTimestamp("updated_at"));
        return p;
    }
}
