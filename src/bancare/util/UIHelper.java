package bancare.util;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;

/**
 * UIHelper - JavaFX version.
 * Provides color hex constants and utility methods for the BANCARE design system.
 * Swing-specific inner classes (RoundedPanel, RoundedButton, RoundedBorder) have been removed.
 */
public class UIHelper {
    // Design System Colors (hex strings for CSS & programmatic use)
    public static final String PRIMARY_DARK = "#0d1527";
    public static final String SIDEBAR_ACTIVE = "#1a365d";
    public static final String ACCENT_CYAN = "#0fbdb2";
    public static final String ACCENT_BLUE = "#2563eb";
    public static final String BG_LIGHT = "#f8fafc";
    public static final String TEXT_MAIN = "#0f172a";
    public static final String TEXT_MUTED = "#64748b";
    public static final String CARD_BORDER = "#e2e8f0";

    // Badge Colors
    public static final String BADGE_DARURAT_BG = "#fee2e2";
    public static final String BADGE_DARURAT_FG = "#ef4444";
    public static final String BADGE_TINGGI_BG = "#ffedd5";
    public static final String BADGE_TINGGI_FG = "#f97316";
    public static final String BADGE_SEDANG_BG = "#dbeafe";
    public static final String BADGE_SEDANG_FG = "#2563eb";
    public static final String BADGE_AMAN_BG = "#dcfce7";
    public static final String BADGE_AMAN_FG = "#16a34a";
    public static final String BADGE_NETRAL_BG = "#f1f5f9";
    public static final String BADGE_NETRAL_FG = "#64748b";

    /**
     * Creates a JavaFX badge HBox with appropriate background and text colors.
     */
    public static HBox createBadge(String text) {
        String bgColor = BADGE_NETRAL_BG;
        String fgColor = BADGE_NETRAL_FG;

        switch (text) {
            case "Darurat":
            case "Kritis":
                bgColor = BADGE_DARURAT_BG;
                fgColor = BADGE_DARURAT_FG;
                break;
            case "Tinggi":
            case "Sakit Berat":
            case "Proses":
                bgColor = BADGE_TINGGI_BG;
                fgColor = BADGE_TINGGI_FG;
                break;
            case "Sedang":
            case "Sakit Ringan":
                bgColor = BADGE_SEDANG_BG;
                fgColor = BADGE_SEDANG_FG;
                break;
            case "Aman":
            case "Sehat":
            case "Aktif":
            case "Tersedia":
            case "Disalurkan":
            case "Terdistribusi":
            case "Diverifikasi":
            case "Petugas":
                bgColor = BADGE_AMAN_BG;
                fgColor = BADGE_AMAN_FG;
                break;
            case "Admin":
                bgColor = BADGE_SEDANG_BG;
                fgColor = BADGE_SEDANG_FG;
                break;
            case "Nonaktif":
            case "Ditolak":
                bgColor = BADGE_DARURAT_BG;
                fgColor = BADGE_DARURAT_FG;
                break;
            case "Menunggu":
            case "Sedang Distribusi":
                bgColor = BADGE_TINGGI_BG;
                fgColor = BADGE_TINGGI_FG;
                break;
            case "Rendah":
                bgColor = BADGE_NETRAL_BG;
                fgColor = BADGE_NETRAL_FG;
                break;
        }

        Label label = new Label(text);
        label.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: " + fgColor + ";");

        HBox badge = new HBox(label);
        badge.setAlignment(Pos.CENTER);
        badge.setPadding(new Insets(4, 12, 4, 12));
        badge.setMaxWidth(HBox.USE_PREF_SIZE);
        badge.setMinWidth(HBox.USE_PREF_SIZE);
        badge.setStyle("-fx-background-color: " + bgColor + "; -fx-background-radius: 99;");

        return badge;
    }

    /**
     * Utility to get initials from a full name.
     */
    public static String getInitials(String name) {
        if (name == null || name.trim().isEmpty()) return "?";
        String[] parts = name.trim().split("\\s+");
        if (parts.length >= 2) {
            return (parts[0].substring(0, 1) + parts[1].substring(0, 1)).toUpperCase();
        }
        return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase();
    }
}
