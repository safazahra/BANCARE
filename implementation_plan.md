# Rencana Migrasi: Java Swing → JavaFX

## Latar Belakang
Migrasi seluruh tampilan GUI dari Java Swing/AWT ke JavaFX. Layer **model**, **DAO**, dan **controller** (interface) akan **tetap dipertahankan tanpa perubahan apapun**. Hanya layer **view** dan **entry point** yang ditulis ulang.

> [!IMPORTANT]
> JDK 23 terdeteksi, JavaFX SDK 24.0.1 sudah tersedia di `D:\javafx-sdk-24.0.1`. Karena JavaFX sudah dipisahkan dari JDK sejak JDK 11, kita perlu mengkonfigurasi classpath dan module-path secara manual.

## Proposed Changes

### Fase 0: Konfigurasi Build (Ant/NetBeans)

#### [MODIFY] [project.properties](file:///d:/BANCARE/nbproject/project.properties)
- Menambahkan referensi file JavaFX SDK jar ke `javac.classpath`
- Menambahkan `javafx.base`, `javafx.controls`, `javafx.fxml`, `javafx.graphics` ke `javac.modulepath` dan `run.modulepath`
- Mengubah `javac.source` dan `javac.target` dari `1.8` ke `11` (minimum untuk JavaFX modular)
- Menambahkan `run.jvmargs` dengan `--module-path` dan `--add-modules`

---

### Fase 1: Entry Point & Utilitas CSS

#### [MODIFY] [Main.java](file:///d:/BANCARE/src/bancare/Main.java)
- Mengubah dari `Swing → UIManager.setLookAndFeel → SwingUtilities.invokeLater → new LoginForm()` menjadi `Application.launch(FXLoginForm.class)` JavaFX lifecycle.

#### [NEW] `src/bancare/view/styles.css`
- Memindahkan seluruh *design token* warna dan font dari `UIHelper.java` ke CSS JavaFX (contoh: `-fx-background-color`, `-fx-font-family`).
- Mendefinisikan class CSS untuk `.sidebar`, `.card`, `.stat-card`, `.badge-darurat`, `.badge-tinggi`, dll.

#### [MODIFY] [UIHelper.java](file:///d:/BANCARE/src/bancare/util/UIHelper.java)
- Menghapus semua kelas inner Swing (`RoundedPanel`, `RoundedButton`, `RoundedBorder`).
- Mempertahankan **konstanta warna** sebagai `String` hex (untuk digunakan di CSS dan kode Java).
- Menambahkan metode utilitas JavaFX seperti `createBadge()` yang mengembalikan `javafx.scene.layout.HBox` alih-alih `javax.swing.JPanel`.

---

### Fase 2: Login Form (JavaFX)

#### [DELETE] [LoginForm.java](file:///d:/BANCARE/src/bancare/view/LoginForm.java) *(Swing version)*
#### [NEW] `src/bancare/view/FXLoginForm.java`
- Memanfaatkan `javafx.application.Application` sebagai *entry point*.
- Mendesain tampilan login menggunakan `VBox`, `TextField`, `PasswordField`, `Button` JavaFX.
- Menyertakan file CSS untuk styling.
- Logo droplet digambar menggunakan `javafx.scene.canvas.Canvas` atau `SVGPath`.
- Logika login tetap memanggil `PenggunaDAO.login()` dari layer DAO yang tidak berubah.

---

### Fase 3: Main Dashboard (JavaFX)

#### [DELETE] [MainDashboard.java](file:///d:/BANCARE/src/bancare/view/MainDashboard.java) *(Swing version)*
#### [NEW] `src/bancare/view/FXMainDashboard.java`
- Menggunakan `javafx.stage.Stage` sebagai window utama.
- Sidebar: `VBox` dengan tombol-tombol `Button` yang memiliki style class CSS aktif/inaktif.
- Content area: Ditangani menggunakan satu `StackPane` yang menampung node aktif (menggantikan `CardLayout`).
- Header bar: `HBox` dengan `Label` judul halaman dan avatar pengguna.
- Kartu statistik: `HBox` dengan 4 `VBox` yang dibungkus CSS class `.stat-card` (shadow dan border-radius melalui `-fx-effect: dropshadow()`).
- Peta ilustrasi: `Canvas` JavaFX untuk rendering koordinat teks wilayah.
- Panel prioritas AI: `VBox` berisi daftar `HBox` rows.

---

### Fase 4: Panel-Panel Konten (JavaFX)

#### [DELETE] [PanelKorban.java](file:///d:/BANCARE/src/bancare/view/PanelKorban.java) *(Swing version)*
#### [NEW] `src/bancare/view/FXPanelKorban.java`
- Menggunakan `javafx.scene.control.TableView<Korban>` untuk tabel data korban.
- Search field: `TextField` JavaFX dengan prompt text bawaan (tanpa hack placeholder manual).
- Tombol: `Button` JavaFX dengan CSS styling.
- Detail panel kanan: `VBox` JavaFX.

#### [DELETE] [PanelRelawan.java](file:///d:/BANCARE/src/bancare/view/PanelRelawan.java) *(Swing version)*
#### [NEW] `src/bancare/view/FXPanelRelawan.java`
- Grid kartu relawan menggunakan `javafx.scene.layout.FlowPane` atau `GridPane`.
- Kartu relawan menggunakan `VBox` dengan CSS class `.volunteer-card`.

#### [DELETE] [PanelPosko.java](file:///d:/BANCARE/src/bancare/view/PanelPosko.java) *(Swing version)*
#### [NEW] `src/bancare/view/FXPanelPosko.java`
- `TableView<Posko>` dengan kolom progress bar menggunakan `javafx.scene.control.ProgressBar`.

#### [DELETE] [PanelBantuan.java](file:///d:/BANCARE/src/bancare/view/PanelBantuan.java) *(Swing version)*
#### [NEW] `src/bancare/view/FXPanelBantuan.java`
- Stat cards + form distribusi + tabel riwayat.

#### [DELETE] [PanelPrioritas.java](file:///d:/BANCARE/src/bancare/view/PanelPrioritas.java) *(Swing version)*
#### [NEW] `src/bancare/view/FXPanelPrioritas.java`
- `TableView<Korban>` dengan custom cell factory untuk kolom badge kesehatan.

#### [DELETE] Dialog files: `KorbanDialog.java`, `RelawanDialog.java`, `PoskoDialog.java`, `BantuanDialog.java`
#### [NEW] `FXKorbanDialog.java`, `FXRelawanDialog.java`, `FXPoskoDialog.java`, `FXBantuanDialog.java`
- Menggunakan `javafx.scene.control.Dialog` atau `Stage` modular.

---

### File yang TIDAK DIUBAH
| Package | File | Alasan |
|---------|------|--------|
| `bancare.model` | Semua file model | Tidak ada dependency Swing |
| `bancare.dao` | Semua file DAO | Tidak ada dependency Swing |
| `bancare.controller` | Semua interface | Tidak ada dependency Swing |
| `bancare.util` | `DatabaseConnection.java` | Murni JDBC |
| `bancare.util` | `SessionManager.java` | Murni data, tanpa UI |

---

## Open Questions

> [!IMPORTANT]
> **Strategi Eksekusi**: Saya akan mengerjakan secara **bertahap per fase** (Fase 0 → 1 → 2 → 3 → 4), dan melakukan kompilasi + uji coba di setiap akhir fase untuk memastikan tidak ada error sebelum melanjutkan ke fase berikutnya. Apakah Anda setuju dengan urutan ini?

## Verification Plan

### Automated Tests
Di setiap akhir fase, kompilasi dengan:
```bash
javac --module-path "D:\javafx-sdk-24.0.1\lib" --add-modules javafx.controls,javafx.fxml -cp "src;dist/lib/*" src/bancare/Main.java
```

### Manual Verification
- Fase 2: Login form JavaFX harus bisa login dan membuka dashboard.
- Fase 3: Dashboard harus menampilkan sidebar, statistik, peta, dan prioritas.
- Fase 4: Setiap panel harus bisa menampilkan data dari database dan melakukan CRUD.
