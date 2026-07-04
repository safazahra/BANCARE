package bancare.util;

import java.io.BufferedReader;
import java.io.FileReader;
import java.sql.Connection;
import java.sql.Statement;

public class PopulateDatabase {
    public static void main(String[] args) {
        String sqlFile = "database/populate_sample_data.sql";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             BufferedReader br = new BufferedReader(new FileReader(sqlFile))) {
            
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().startsWith("--") || line.trim().isEmpty()) {
                    continue;
                }
                sb.append(" ").append(line);
                if (line.trim().endsWith(";")) {
                    String query = sb.toString().trim();
                    stmt.execute(query);
                    sb = new StringBuilder();
                }
            }
            // Set auto_increment for korban to 9 explicitly just to be absolutely sure
            stmt.execute("ALTER TABLE korban AUTO_INCREMENT = 9;");
            System.out.println("Database successfully populated with clean sample data and auto-increment reset to 9!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
