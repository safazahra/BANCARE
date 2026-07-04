package bancare.util;

import bancare.dao.DistribusiBantuanDAO;
import bancare.dao.KorbanDAO;
import bancare.dao.PoskoDAO;
import bancare.dao.RelawanDAO;
import bancare.model.DistribusiBantuan;
import bancare.model.Korban;
import bancare.model.Posko;
import bancare.model.Relawan;

import javafx.stage.FileChooser;
import javafx.stage.Window;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

import java.awt.Desktop;
import java.io.File;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ReportExporter {

    public static boolean exportReport(String docType, String format, Window ownerWindow) {
        // 1. Fetch data based on docType
        List<?> data = null;
        List<Posko> poskoList = new PoskoDAO().getAll();
        Map<Integer, String> poskoMap = new HashMap<>();
        for (Posko p : poskoList) {
            poskoMap.put(p.getIdPosko(), p.getNamaPosko());
        }

        if ("Laporan Prioritas Korban".equals(docType)) {
            data = new KorbanDAO().getByPrioritas();
        } else if ("Daftar Relawan Bertugas".equals(docType)) {
            data = new RelawanDAO().getByStatus("Bertugas");
        } else if ("Logistik & Penyaluran Bantuan".equals(docType)) {
            data = new DistribusiBantuanDAO().getAll();
        } else if ("Okupansi Kapasitas Posko".equals(docType)) {
            data = poskoList;
        }

        if (data == null) {
            showAlert(Alert.AlertType.ERROR, ownerWindow, "Ekspor Gagal", "Jenis laporan tidak valid.");
            return false;
        }

        // 2. Open FileChooser to select location
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Simpan Laporan");
        
        String ext = "";
        String desc = "";
        if (format.contains("PDF")) {
            ext = "*.html";
            desc = "HTML Document (*.html) - Print Ready for PDF";
            fileChooser.setInitialFileName(docType.replace(" & ", "_").replace(" ", "_") + "_" + new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date()) + ".html");
        } else if (format.contains("CSV")) {
            ext = "*.csv";
            desc = "CSV Spreadsheet (*.csv)";
            fileChooser.setInitialFileName(docType.replace(" & ", "_").replace(" ", "_") + "_" + new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date()) + ".csv");
        } else { // Excel (.xlsx)
            ext = "*.csv";
            desc = "Excel-compatible CSV Spreadsheet (*.csv)";
            fileChooser.setInitialFileName(docType.replace(" & ", "_").replace(" ", "_") + "_" + new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date()) + ".csv");
        }

        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(desc, ext));
        
        File file = fileChooser.showSaveDialog(ownerWindow);
        if (file == null) {
            return false; // User cancelled
        }

        // 3. Generate file content and write
        try {
            if (format.contains("PDF")) {
                // Generate HTML report
                String htmlContent = generateHTML(docType, data, poskoMap);
                try (PrintWriter writer = new PrintWriter(file, "UTF-8")) {
                    writer.write(htmlContent);
                }
            } else {
                // Generate CSV report
                String csvContent = generateCSV(docType, data, poskoMap);
                try (PrintWriter writer = new PrintWriter(file, "UTF-8")) {
                    writer.write(csvContent);
                }
            }

            // 4. Show success alert and ask to open file
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.initOwner(ownerWindow);
            alert.setTitle("Ekspor Sukses");
            alert.setHeaderText("Laporan berhasil diekspor!");
            alert.setContentText("Laporan disimpan di:\n" + file.getAbsolutePath() + "\n\nApakah Anda ingin membuka file ini sekarang?");
            
            ButtonType btnYes = new ButtonType("Ya");
            ButtonType btnNo = new ButtonType("Tidak");
            alert.getButtonTypes().setAll(btnYes, btnNo);

            if (alert.showAndWait().orElse(btnNo) == btnYes) {
                if (Desktop.isDesktopSupported()) {
                    if (file.getName().endsWith(".html")) {
                        Desktop.getDesktop().browse(file.toURI());
                    } else {
                        Desktop.getDesktop().open(file);
                    }
                }
            }
            return true;

        } catch (Exception ex) {
            ex.printStackTrace();
            showAlert(Alert.AlertType.ERROR, ownerWindow, "Ekspor Gagal", "Gagal menulis file: " + ex.getMessage());
            return false;
        }
    }

    private static void showAlert(Alert.AlertType type, Window owner, String title, String content) {
        Alert alert = new Alert(type);
        alert.initOwner(owner);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    private static String getNamaPosko(int idPosko, Map<Integer, String> poskoMap) {
        if (idPosko <= 0) return "Tidak Ada Posko";
        String name = poskoMap.get(idPosko);
        return name != null ? name : "Tidak Ada Posko";
    }

    private static String escapeCSV(String value) {
        if (value == null) return "";
        String res = value.replace("\"", "\"\"");
        if (res.contains(";") || res.contains("\n") || res.contains("\r") || res.contains("\"")) {
            return "\"" + res + "\"";
        }
        return res;
    }

    private static String formatAsExcelText(String value) {
        if (value == null) return "";
        return "=\"" + value.replace("\"", "\"\"") + "\"";
    }

    @SuppressWarnings("unchecked")
    private static String generateCSV(String docType, List<?> data, Map<Integer, String> poskoMap) {
        StringBuilder sb = new StringBuilder();
        // UTF-8 BOM
        sb.append("\uFEFF");
        sb.append("sep=;\n");
        
        sb.append(docType.toUpperCase()).append("\n");
        sb.append("Tanggal Ekspor: ").append(new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new Date())).append("\n\n");

        if ("Laporan Prioritas Korban".equals(docType)) {
            sb.append("No;NIK;Nama Lengkap;Usia;Jenis Kelamin;Alamat;Status Kesehatan;Kebutuhan Mendesak;Skor Prioritas;Posko\n");
            List<Korban> list = (List<Korban>) data;
            int no = 1;
            for (Korban k : list) {
                String namaPosko = getNamaPosko(k.getIdPosko(), poskoMap);
                sb.append(no++).append(";")
                  .append(formatAsExcelText(k.getNik())).append(";")
                  .append(k.getNamaLengkap()).append(";")
                  .append(k.getUsia()).append(";")
                  .append(k.getJenisKelamin()).append(";")
                  .append(escapeCSV(k.getAlamat())).append(";")
                  .append(k.getStatusKesehatan()).append(";")
                  .append(escapeCSV(k.getKebutuhanMendesak())).append(";")
                  .append(String.format("%.2f", k.getSkorPrioritas())).append(";")
                  .append(namaPosko).append("\n");
            }
        } else if ("Daftar Relawan Bertugas".equals(docType)) {
            sb.append("No;NIK;Nama Lengkap;Jenis Kelamin;No Telepon;Email;Keahlian;Posko\n");
            List<Relawan> list = (List<Relawan>) data;
            int no = 1;
            for (Relawan r : list) {
                String namaPosko = getNamaPosko(r.getIdPosko(), poskoMap);
                sb.append(no++).append(";")
                  .append(formatAsExcelText(r.getNik())).append(";")
                  .append(r.getNamaLengkap()).append(";")
                  .append(r.getJenisKelamin()).append(";")
                  .append(formatAsExcelText(r.getNoTelepon())).append(";")
                  .append(r.getEmail()).append(";")
                  .append(escapeCSV(r.getKeahlian())).append(";")
                  .append(namaPosko).append("\n");
            }
        } else if ("Logistik & Penyaluran Bantuan".equals(docType)) {
            sb.append("No;Tanggal Distribusi;Penerima;Jenis Bantuan;Jumlah;Satuan;Catatan\n");
            List<DistribusiBantuan> list = (List<DistribusiBantuan>) data;
            int no = 1;
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
            for (DistribusiBantuan d : list) {
                String dateStr = d.getTanggalDistribusi() != null ? sdf.format(d.getTanggalDistribusi()) : "-";
                sb.append(no++).append(";")
                  .append(formatAsExcelText(dateStr)).append(";")
                  .append(d.getNamaPenerima()).append(";")
                  .append(d.getJenisBantuan()).append(";")
                  .append(d.getJumlahDiberikan()).append(";")
                  .append(d.getSatuan()).append(";")
                  .append(escapeCSV(d.getCatatan())).append("\n");
            }
        } else if ("Okupansi Kapasitas Posko".equals(docType)) {
            sb.append("No;Nama Posko;Alamat;Penanggung Jawab;No Telepon;Kapasitas;Jumlah Penghuni;Tingkat Keterisian\n");
            List<Posko> list = (List<Posko>) data;
            int no = 1;
            for (Posko p : list) {
                double percent = p.getKapasitas() > 0 ? (p.getJumlahPenghuni() * 100.0) / p.getKapasitas() : 0.0;
                sb.append(no++).append(";")
                  .append(p.getNamaPosko()).append(";")
                  .append(escapeCSV(p.getAlamat())).append(";")
                  .append(p.getPenanggungJawab()).append(";")
                  .append(formatAsExcelText(p.getNoTelepon())).append(";")
                  .append(p.getKapasitas()).append(";")
                  .append(p.getJumlahPenghuni()).append(";")
                  .append(String.format("%.1f%%", percent)).append("\n");
            }
        }
        return sb.toString();
    }

    private static String getBadgeClass(String status) {
        if (status == null) return "badge-netral";
        switch (status) {
            case "Darurat":
            case "Kritis":
                return "badge-darurat";
            case "Tinggi":
            case "Sakit Berat":
            case "Proses":
                return "badge-tinggi";
            case "Sedang":
            case "Sakit Ringan":
                return "badge-sedang";
            case "Aman":
            case "Sehat":
            case "Aktif":
            case "Tersedia":
            case "Disalurkan":
            case "Terdistribusi":
            case "Diverifikasi":
                return "badge-aman";
            default:
                return "badge-netral";
        }
    }

    @SuppressWarnings("unchecked")
    private static String generateHTML(String docType, List<?> data, Map<Integer, String> poskoMap) {
        StringBuilder headers = new StringBuilder();
        StringBuilder rows = new StringBuilder();

        if ("Laporan Prioritas Korban".equals(docType)) {
            headers.append("<th>No</th><th>NIK</th><th>Nama Lengkap</th><th>Usia</th><th>JK</th><th>Alamat</th><th>Status Kesehatan</th><th>Kebutuhan Mendesak</th><th>Skor Prioritas</th><th>Posko</th>");
            List<Korban> list = (List<Korban>) data;
            int no = 1;
            for (Korban k : list) {
                String namaPosko = getNamaPosko(k.getIdPosko(), poskoMap);
                String badgeClass = getBadgeClass(k.getStatusKesehatan());
                rows.append("<tr>")
                    .append("<td>").append(no++).append("</td>")
                    .append("<td>").append(k.getNik()).append("</td>")
                    .append("<td><strong>").append(k.getNamaLengkap()).append("</strong></td>")
                    .append("<td>").append(k.getUsia()).append("</td>")
                    .append("<td>").append(k.getJenisKelamin()).append("</td>")
                    .append("<td>").append(k.getAlamat()).append("</td>")
                    .append("<td><span class=\"badge ").append(badgeClass).append("\">").append(k.getStatusKesehatan()).append("</span></td>")
                    .append("<td>").append(k.getKebutuhanMendesak() != null ? k.getKebutuhanMendesak() : "-").append("</td>")
                    .append("<td><strong style=\"color:#2563eb;\">").append(String.format("%.2f", k.getSkorPrioritas())).append("</strong></td>")
                    .append("<td>").append(namaPosko).append("</td>")
                    .append("</tr>");
            }
        } else if ("Daftar Relawan Bertugas".equals(docType)) {
            headers.append("<th>No</th><th>NIK</th><th>Nama Lengkap</th><th>Jenis Kelamin</th><th>No Telepon</th><th>Email</th><th>Keahlian</th><th>Posko Tugas</th>");
            List<Relawan> list = (List<Relawan>) data;
            int no = 1;
            for (Relawan r : list) {
                String namaPosko = getNamaPosko(r.getIdPosko(), poskoMap);
                rows.append("<tr>")
                    .append("<td>").append(no++).append("</td>")
                    .append("<td>").append(r.getNik()).append("</td>")
                    .append("<td><strong>").append(r.getNamaLengkap()).append("</strong></td>")
                    .append("<td>").append(r.getJenisKelamin()).append("</td>")
                    .append("<td>").append(r.getNoTelepon()).append("</td>")
                    .append("<td>").append(r.getEmail() != null ? r.getEmail() : "-").append("</td>")
                    .append("<td>").append(r.getKeahlian() != null ? r.getKeahlian() : "-").append("</td>")
                    .append("<td>").append(namaPosko).append("</td>")
                    .append("</tr>");
            }
        } else if ("Logistik & Penyaluran Bantuan".equals(docType)) {
            headers.append("<th>No</th><th>Tanggal Distribusi</th><th>Penerima</th><th>Jenis Bantuan</th><th>Jumlah</th><th>Satuan</th><th>Catatan</th>");
            List<DistribusiBantuan> list = (List<DistribusiBantuan>) data;
            int no = 1;
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
            for (DistribusiBantuan d : list) {
                String dateStr = d.getTanggalDistribusi() != null ? sdf.format(d.getTanggalDistribusi()) : "-";
                rows.append("<tr>")
                    .append("<td>").append(no++).append("</td>")
                    .append("<td>").append(dateStr).append("</td>")
                    .append("<td><strong>").append(d.getNamaPenerima()).append("</strong></td>")
                    .append("<td>").append(d.getJenisBantuan()).append("</td>")
                    .append("<td>").append(d.getJumlahDiberikan()).append("</td>")
                    .append("<td>").append(d.getSatuan()).append("</td>")
                    .append("<td>").append(d.getCatatan() != null ? d.getCatatan() : "-").append("</td>")
                    .append("</tr>");
            }
        } else if ("Okupansi Kapasitas Posko".equals(docType)) {
            headers.append("<th>No</th><th>Nama Posko</th><th>Alamat</th><th>Penanggung Jawab</th><th>No Telepon</th><th>Kapasitas</th><th>Jumlah Penghuni</th><th>Keterisian</th>");
            List<Posko> list = (List<Posko>) data;
            int no = 1;
            for (Posko p : list) {
                double percent = p.getKapasitas() > 0 ? (p.getJumlahPenghuni() * 100.0) / p.getKapasitas() : 0.0;
                String statusColor = "#16a34a"; // green
                if (percent >= 90.0) statusColor = "#ef4444"; // red
                else if (percent >= 70.0) statusColor = "#f97316"; // orange

                rows.append("<tr>")
                    .append("<td>").append(no++).append("</td>")
                    .append("<td><strong>").append(p.getNamaPosko()).append("</strong></td>")
                    .append("<td>").append(p.getAlamat()).append("</td>")
                    .append("<td>").append(p.getPenanggungJawab()).append("</td>")
                    .append("<td>").append(p.getNoTelepon()).append("</td>")
                    .append("<td>").append(p.getKapasitas()).append("</td>")
                    .append("<td>").append(p.getJumlahPenghuni()).append("</td>")
                    .append("<td><strong style=\"color:").append(statusColor).append(";\">").append(String.format("%.1f%%", percent)).append("</strong></td>")
                    .append("</tr>");
            }
        }

        String template = "<!DOCTYPE html>\n" +
                "<html>\n" +
                "<head>\n" +
                "    <meta charset=\"UTF-8\">\n" +
                "    <title>Laporan - " + docType + "</title>\n" +
                "    <style>\n" +
                "        body {\n" +
                "            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;\n" +
                "            color: #0f172a;\n" +
                "            background-color: #ffffff;\n" +
                "            margin: 40px;\n" +
                "            font-size: 13px;\n" +
                "        }\n" +
                "        .header {\n" +
                "            border-bottom: 3px solid #0fbdb2;\n" +
                "            padding-bottom: 20px;\n" +
                "            margin-bottom: 30px;\n" +
                "            display: flex;\n" +
                "            justify-content: space-between;\n" +
                "            align-items: flex-end;\n" +
                "        }\n" +
                "        .header-title {\n" +
                "            text-align: left;\n" +
                "        }\n" +
                "        .header-meta {\n" +
                "            text-align: right;\n" +
                "        }\n" +
                "        .header h1 {\n" +
                "            color: #0d1527;\n" +
                "            margin: 0;\n" +
                "            font-size: 24px;\n" +
                "            font-weight: 700;\n" +
                "        }\n" +
                "        table {\n" +
                "            width: 100%;\n" +
                "            border-collapse: collapse;\n" +
                "            margin-bottom: 30px;\n" +
                "        }\n" +
                "        th, td {\n" +
                "            padding: 10px 12px;\n" +
                "            text-align: left;\n" +
                "            border-bottom: 1px solid #e2e8f0;\n" +
                "        }\n" +
                "        th {\n" +
                "            background-color: #0d1527;\n" +
                "            color: #ffffff;\n" +
                "            font-weight: 600;\n" +
                "            font-size: 11px;\n" +
                "            text-transform: uppercase;\n" +
                "            letter-spacing: 0.5px;\n" +
                "        }\n" +
                "        tr:nth-child(even) td {\n" +
                "            background-color: #f8fafc;\n" +
                "        }\n" +
                "        .badge {\n" +
                "            display: inline-block;\n" +
                "            padding: 3px 10px;\n" +
                "            font-size: 10px;\n" +
                "            font-weight: bold;\n" +
                "            border-radius: 99px;\n" +
                "            text-align: center;\n" +
                "        }\n" +
                "        .badge-darurat {\n" +
                "            background-color: #fee2e2;\n" +
                "            color: #ef4444;\n" +
                "        }\n" +
                "        .badge-tinggi {\n" +
                "            background-color: #ffedd5;\n" +
                "            color: #f97316;\n" +
                "        }\n" +
                "        .badge-sedang {\n" +
                "            background-color: #dbeafe;\n" +
                "            color: #2563eb;\n" +
                "        }\n" +
                "        .badge-aman {\n" +
                "            background-color: #dcfce7;\n" +
                "            color: #16a34a;\n" +
                "        }\n" +
                "        .badge-netral {\n" +
                "            background-color: #f1f5f9;\n" +
                "            color: #64748b;\n" +
                "        }\n" +
                "        .footer {\n" +
                "            margin-top: 50px;\n" +
                "            text-align: center;\n" +
                "            color: #64748b;\n" +
                "            font-size: 11px;\n" +
                "            border-top: 1px solid #e2e8f0;\n" +
                "            padding-top: 20px;\n" +
                "        }\n" +
                "        .print-btn-container {\n" +
                "            margin-bottom: 20px;\n" +
                "            display: flex;\n" +
                "            justify-content: flex-end;\n" +
                "        }\n" +
                "        .btn-print {\n" +
                "            background-color: #2563eb;\n" +
                "            color: white;\n" +
                "            border: none;\n" +
                "            padding: 8px 16px;\n" +
                "            font-size: 13px;\n" +
                "            font-weight: bold;\n" +
                "            border-radius: 6px;\n" +
                "            cursor: pointer;\n" +
                "        }\n" +
                "        .btn-print:hover {\n" +
                "            background-color: #1d4ed8;\n" +
                "        }\n" +
                "        @media print {\n" +
                "            .print-btn-container {\n" +
                "                display: none;\n" +
                "            }\n" +
                "            body {\n" +
                "                margin: 20px;\n" +
                "            }\n" +
                "        }\n" +
                "    </style>\n" +
                "</head>\n" +
                "<body>\n" +
                "    <div class=\"print-btn-container\">\n" +
                "        <button class=\"btn-print\" onclick=\"window.print()\">Cetak Laporan</button>\n" +
                "    </div>\n" +
                "    <table style=\"width:100%; border:none; margin-bottom:20px;\">\n" +
                "        <tr>\n" +
                "            <td style=\"text-align:left; border:none; padding:0;\">\n" +
                "                <h1>BANCARE</h1>\n" +
                "                <div style=\"color:#0fbdb2; font-weight:bold; margin-top:5px; font-size:14px;\">Sistem Manajemen Kebencanaan & Penyaluran Bantuan</div>\n" +
                "            </td>\n" +
                "            <td style=\"text-align:right; border:none; padding:0; vertical-align:bottom;\">\n" +
                "                <div style=\"font-size:16px; font-weight:bold; color:#0d1527;\">" + docType + "</div>\n" +
                "                <div style=\"color:#64748b; font-size:11px; margin-top:5px;\">Tanggal Cetak: " + new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new Date()) + "</div>\n" +
                "            </td>\n" +
                "        </tr>\n" +
                "    </table>\n" +
                "    <div style=\"border-bottom: 3px solid #0fbdb2; margin-bottom: 30px;\"></div>\n" +
                "    \n" +
                "    <table>\n" +
                "        <thead>\n" +
                "            <tr>\n" +
                "                " + headers.toString() + "\n" +
                "            </tr>\n" +
                "        </thead>\n" +
                "        <tbody>\n" +
                "            " + rows.toString() + "\n" +
                "        </tbody>\n" +
                "    </table>\n" +
                "\n" +
                "    <div class=\"footer\">\n" +
                "        Laporan ini digenerate secara otomatis oleh Sistem BANCARE. &copy; " + new SimpleDateFormat("yyyy").format(new Date()) + " BANCARE. All Rights Reserved.\n" +
                "    </div>\n" +
                "</body>\n" +
                "</html>";

        return template;
    }
}
