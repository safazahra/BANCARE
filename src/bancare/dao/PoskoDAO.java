package bancare.dao;

import bancare.model.Posko;
import bancare.util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PoskoDAO implements bancare.controller.IPengelolaanPosko {
    
    public boolean insert(Posko posko) {
        String query = "INSERT INTO posko (nama_posko, alamat, koordinat_lat, koordinat_long, kapasitas, jumlah_penghuni, status, penanggung_jawab, no_telepon, status_verifikasi) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            
            ps.setString(1, posko.getNamaPosko());
            ps.setString(2, posko.getAlamat());
            ps.setDouble(3, posko.getKoordinatLat());
            ps.setDouble(4, posko.getKoordinatLong());
            ps.setInt(5, posko.getKapasitas());
            ps.setInt(6, posko.getJumlahPenghuni());
            ps.setString(7, posko.getStatus());
            ps.setString(8, posko.getPenanggungJawab());
            ps.setString(9, posko.getNoTelepon());
            ps.setString(10, posko.getStatusVerifikasi());
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean update(Posko posko) {
        String query = "UPDATE posko SET nama_posko = ?, alamat = ?, koordinat_lat = ?, koordinat_long = ?, kapasitas = ?, jumlah_penghuni = ?, status = ?, penanggung_jawab = ?, no_telepon = ?, status_verifikasi = ? WHERE id_posko = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            
            ps.setString(1, posko.getNamaPosko());
            ps.setString(2, posko.getAlamat());
            ps.setDouble(3, posko.getKoordinatLat());
            ps.setDouble(4, posko.getKoordinatLong());
            ps.setInt(5, posko.getKapasitas());
            ps.setInt(6, posko.getJumlahPenghuni());
            ps.setString(7, posko.getStatus());
            ps.setString(8, posko.getPenanggungJawab());
            ps.setString(9, posko.getNoTelepon());
            ps.setString(10, posko.getStatusVerifikasi());
            ps.setInt(11, posko.getIdPosko());
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean delete(int idPosko) {
        String query = "DELETE FROM posko WHERE id_posko = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            
            ps.setInt(1, idPosko);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public Posko getById(int idPosko) {
        String query = "SELECT * FROM posko WHERE id_posko = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            
            ps.setInt(1, idPosko);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapResultSetToPosko(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    public List<Posko> getAll() {
        List<Posko> list = new ArrayList<>();
        String query = "SELECT * FROM posko ORDER BY id_posko ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                list.add(mapResultSetToPosko(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
    
    public List<Posko> getAvailable() {
        List<Posko> list = new ArrayList<>();
        String query = "SELECT * FROM posko WHERE status = 'Aktif' AND jumlah_penghuni < kapasitas";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                list.add(mapResultSetToPosko(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
    
    private int countRealPenghuni(int idPosko) {
        String query = "SELECT COUNT(*) FROM korban WHERE id_posko = ? AND (nik IS NULL OR NIK NOT LIKE 'POSKO_%')";
        try {
            Connection conn = DatabaseConnection.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(query)) {
                ps.setInt(1, idPosko);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return rs.getInt(1);
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    private Posko mapResultSetToPosko(ResultSet rs) throws SQLException {
        Posko p = new Posko();
        p.setIdPosko(rs.getInt("id_posko"));
        p.setNamaPosko(rs.getString("nama_posko"));
        p.setAlamat(rs.getString("alamat"));
        p.setKoordinatLat(rs.getDouble("koordinat_lat"));
        p.setKoordinatLong(rs.getDouble("koordinat_long"));
        p.setKapasitas(rs.getInt("kapasitas"));
        
        // Dynamically compute real residents count based on real victims in the posko
        p.setJumlahPenghuni(countRealPenghuni(rs.getInt("id_posko")));
        
        p.setStatus(rs.getString("status"));
        p.setPenanggungJawab(rs.getString("penanggung_jawab"));
        p.setNoTelepon(rs.getString("no_telepon"));
        p.setStatusVerifikasi(rs.getString("status_verifikasi"));
        p.setCreatedAt(rs.getTimestamp("created_at"));
        p.setUpdatedAt(rs.getTimestamp("updated_at"));
        return p;
    }

    public boolean updateKapasitas(int idPosko, int kapasitas) {
        String query = "UPDATE posko SET kapasitas = ? WHERE id_posko = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, kapasitas);
            ps.setInt(2, idPosko);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // --- IPengelolaanPosko Implementation ---
    @Override
    public void tambahPosko(Posko posko) {
        insert(posko);
    }

    @Override
    public void ubahKapasitasPosko(int idPosko, int kapasitasBaru) {
        updateKapasitas(idPosko, kapasitasBaru);
    }

    @Override
    public boolean cekKetersediaanPosko(int idPosko) {
        Posko posko = getById(idPosko);
        if (posko != null) {
            return posko.getJumlahPenghuni() < posko.getKapasitas();
        }
        return false;
    }
}
