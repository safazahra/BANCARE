package bancare.util;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.ResultSet;

public class DatabaseTest {
    
    public static void main(String[] args) {
        System.out.println("===========================================");
        System.out.println("BANCARE - Database Connection Test");
        System.out.println("===========================================\n");
        
        testDatabaseConnection();
        testDatabaseTables();
        testSampleData();
        
        System.out.println("\n===========================================");
        System.out.println("Test Selesai");
        System.out.println("===========================================");
    }
    
    private static void testDatabaseConnection() {
        System.out.println("1. Testing Database Connection...");
        try {
            Connection conn = DatabaseConnection.getConnection();
            if (conn != null && !conn.isClosed()) {
                System.out.println("   ✓ Koneksi database BERHASIL");
                System.out.println("   Database: " + conn.getCatalog());
            } else {
                System.out.println("   ✗ Koneksi database GAGAL");
            }
        } catch (SQLException e) {
            System.out.println("   ✗ Error: " + e.getMessage());
        }
        System.out.println();
    }
    
    private static void testDatabaseTables() {
        System.out.println("2. Testing Database Tables...");
        String[] tables = {"pengguna", "korban", "relawan", "posko", "bantuan", "distribusi_bantuan"};
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            
            for (String table : tables) {
                String query = "SELECT COUNT(*) as count FROM " + table;
                ResultSet rs = stmt.executeQuery(query);
                if (rs.next()) {
                    int count = rs.getInt("count");
                    System.out.println("   ✓ Tabel '" + table + "' exists - " + count + " records");
                }
            }
            
        } catch (SQLException e) {
            System.out.println("   ✗ Error: " + e.getMessage());
        }
        System.out.println();
    }
    
    private static void testSampleData() {
        System.out.println("3. Testing Sample Data...");
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            
            String query = "SELECT username, nama_lengkap, role FROM pengguna";
            ResultSet rs = stmt.executeQuery(query);
            
            System.out.println("   Default Users:");
            while (rs.next()) {
                System.out.println("   - Username: " + rs.getString("username") + 
                                 " | Nama: " + rs.getString("nama_lengkap") +
                                 " | Role: " + rs.getString("role"));
            }
            
            query = "SELECT COUNT(*) as count FROM posko";
            rs = stmt.executeQuery(query);
            if (rs.next()) {
                System.out.println("\n   Sample Posko: " + rs.getInt("count") + " records");
            }
            
        } catch (SQLException e) {
            System.out.println("   ✗ Error: " + e.getMessage());
        }
        System.out.println();
    }
}
