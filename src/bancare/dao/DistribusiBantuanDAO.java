package bancare.dao;

import bancare.model.DistribusiBantuan;
import bancare.util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DistribusiBantuanDAO implements bancare.controller.IDistribusiBantuan {

    public boolean insert(DistribusiBantuan dist) {
        String query = "INSERT INTO distribusi_bantuan (id_bantuan, id_korban, jumlah_diberikan, id_relawan, catatan) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            
            ps.setInt(1, dist.getIdBantuan());
            ps.setInt(2, dist.getIdKorban());
            ps.setDouble(3, dist.getJumlahDiberikan());
            if (dist.getIdRelawan() != null) {
                ps.setInt(4, dist.getIdRelawan());
            } else {
                ps.setNull(4, java.sql.Types.INTEGER);
            }
            ps.setString(5, dist.getCatatan());
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<DistribusiBantuan> getAll() {
        List<DistribusiBantuan> list = new ArrayList<>();
        String query = "SELECT d.*, k.nama_lengkap AS nama_penerima, b.jenis_bantuan, b.satuan, b.status_distribusi " +
                       "FROM distribusi_bantuan d " +
                       "JOIN korban k ON d.id_korban = k.id_korban " +
                       "JOIN bantuan b ON d.id_bantuan = b.id_bantuan " +
                       "ORDER BY d.id_distribusi DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                DistribusiBantuan d = new DistribusiBantuan();
                d.setIdDistribusi(rs.getInt("id_distribusi"));
                d.setIdBantuan(rs.getInt("id_bantuan"));
                d.setIdKorban(rs.getInt("id_korban"));
                d.setJumlahDiberikan(rs.getDouble("jumlah_diberikan"));
                d.setTanggalDistribusi(rs.getTimestamp("tanggal_distribusi"));
                
                int relawanId = rs.getInt("id_relawan");
                if (!rs.wasNull()) {
                    d.setIdRelawan(relawanId);
                }
                
                d.setCatatan(rs.getString("catatan"));
                d.setNamaPenerima(rs.getString("nama_penerima"));
                d.setJenisBantuan(rs.getString("jenis_bantuan"));
                d.setSatuan(rs.getString("satuan"));
                
                String statusDist = rs.getString("status_distribusi");
                if ("Terdistribusi".equalsIgnoreCase(statusDist)) {
                    d.setStatus("Disalurkan");
                } else if ("Sedang Distribusi".equalsIgnoreCase(statusDist)) {
                    d.setStatus("Proses");
                } else {
                    d.setStatus("Proses");
                }
                
                list.add(d);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // --- IDistribusiBantuan Implementation ---
    @Override
    public void salurkanBantuan(DistribusiBantuan distribusi) {
        insert(distribusi);
    }

    @Override
    public int cekStokBantuan(int idBantuan) {
        String query = "SELECT jumlah FROM Bantuan WHERE id_bantuan = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, idBantuan);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("jumlah");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public void buatLaporanDistribusi() {
        System.out.println("Laporan Distribusi Bantuan:");
        for (DistribusiBantuan d : getAll()) {
            System.out.println("Penerima: " + d.getNamaPenerima() + 
                               ", Bantuan: " + d.getJenisBantuan() + 
                               ", Jumlah: " + d.getJumlahDiberikan());
        }
    }
}
