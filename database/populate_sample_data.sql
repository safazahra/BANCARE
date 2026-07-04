USE bancare_db;

SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE distribusi_bantuan;
TRUNCATE TABLE bantuan;
TRUNCATE TABLE korban;
TRUNCATE TABLE relawan;
TRUNCATE TABLE posko;
SET FOREIGN_KEY_CHECKS = 1;

-- 1. Insert Posko (8 Posko)
INSERT INTO posko (id_posko, nama_posko, alamat, koordinat_lat, koordinat_long, kapasitas, jumlah_penghuni, status, penanggung_jawab, no_telepon) VALUES
(1, 'Posko Tlogosari', 'Jl. Tlogosari Raya No 10, Semarang', -6.9856, 110.4612, 500, 450, 'Aktif', 'Budi Santoso', '081234567801'),
(2, 'Posko Genuk', 'Jl. Kaligawe Raya Km 5, Semarang', -6.9632, 110.4578, 300, 120, 'Aktif', 'Dewi Anggraeni', '081234567802'),
(3, 'Posko Pedurungan', 'Jl. Majapahit No 120, Semarang', -7.0012, 110.4721, 400, 380, 'Aktif', 'Rama Putra', '081234567803'),
(4, 'Posko Gayamsari', 'Jl. Gajah Raya No 50, Semarang', -6.9923, 110.4432, 250, 200, 'Aktif', 'Lina Marlina', '081234567804'),
(5, 'Posko Kaligawe', 'Jl. Kaligawe No 12, Semarang', -6.9610, 110.4501, 600, 150, 'Aktif', 'Agus Wibowo', '081234567805'),
(6, 'Posko Genuk 2', 'Kecamatan Genuk, Semarang', -6.9645, 110.4590, 200, 50, 'Aktif', 'Fina Safitri', '081234567806'),
(7, 'Posko Mangkang', 'Kecamatan Mangkang, Semarang', -6.9721, 110.3120, 300, 10, 'Aktif', 'Hendra Wijaya', '081234567807'),
(8, 'Posko Tembalang', 'Jl. Prof. Soedarto, Semarang', -7.0521, 110.4391, 100, 5, 'Aktif', 'Siti Rahma', '081234567808');

-- 2. Insert Volunteers (12 Relawan)
INSERT INTO relawan (id_relawan, nik, nama_lengkap, jenis_kelamin, no_telepon, email, keahlian, status, id_posko) VALUES
(1, '3374020101900001', 'Budi Santoso', 'Laki-laki', '081234567901', 'budi@bancare.id', 'Medis, SAR', 'Tersedia', 1),
(2, '3374020101900002', 'Dewi Anggraeni', 'Perempuan', '081234567902', 'dewi@bancare.id', 'Dapur Umum', 'Tersedia', 2),
(3, '3374020101900003', 'Rama Putra', 'Laki-laki', '081234567903', 'rama@bancare.id', 'Logistik', 'Tersedia', 3),
(4, '3374020101900004', 'Lina Marlina', 'Perempuan', '081234567904', 'lina@bancare.id', 'Psikososial', 'Tersedia', 4),
(5, '3374020101900005', 'Agus Wibowo', 'Laki-laki', '081234567905', 'agus@bancare.id', 'SAR, Evakuasi', 'Tersedia', 5),
(6, '3374020101900006', 'Fina Safitri', 'Perempuan', '081234567906', 'fina@bancare.id', 'Medis', 'Tersedia', 1),
(7, '3374020101900007', 'Hendra Wijaya', 'Laki-laki', '081234567907', 'hendra@bancare.id', 'SAR, Evakuasi', 'Bertugas', 7),
(8, '3374020101900008', 'Siti Rahma', 'Perempuan', '081234567908', 'sitirahma@bancare.id', 'Medis', 'Istirahat', 8),
(9, '3374020101900009', 'Ahmad Helmi', 'Laki-laki', '081234567909', 'helmi@bancare.id', 'Logistik', 'Tersedia', 3),
(10, '3374020101900010', 'Lona Amelia', 'Perempuan', '081234567910', 'lona@bancare.id', 'Dapur Umum', 'Bertugas', 2),
(11, '3374020101900011', 'Rian Hidayat', 'Laki-laki', '081234567911', 'rian@bancare.id', 'SAR, Evakuasi', 'Bertugas', 1),
(12, '3374020101900012', 'Dian Lestari', 'Perempuan', '081234567912', 'dian@bancare.id', 'Medis', 'Istirahat', 5);

-- 3. Insert Victims (8 Real Victims + 3 Dummy Poskos)
INSERT INTO korban (id_korban, nik, nama_lengkap, usia, jenis_kelamin, alamat, no_telepon, status_kesehatan, kebutuhan_mendesak, status_verifikasi, skor_prioritas, id_posko) VALUES
(1, '3374012345670001', 'Siti Aminah', 65, 'Perempuan', 'Jl. Tlogosari Raya No 12', '081234567890', 'Sakit Ringan', 'Evakuasi perahu, Makanan, Obat-obatan', 'Diverifikasi', 92.00, 1),
(2, '3374012345670002', 'Rudi Hartono', 40, 'Laki-laki', 'Perum. Genuk Indah Blok B', '081234567891', 'Sakit Berat', 'Makanan, Pakaian', 'Menunggu', 84.00, 2),
(3, '3374012345670003', 'Ani Lestari', 28, 'Perempuan', 'Jl. Pedurungan Tengah', '081234567892', 'Sehat', 'Air Bersih', 'Menunggu', 50.00, 3),
(4, '3374012345670004', 'Nina Safira', 4, 'Perempuan', 'Jl. Genuk Raya No 5', '081234567893', 'Kritis', 'Evakuasi, Obat-obatan', 'Diverifikasi', 89.00, 2),
(5, '3374012345670005', 'Mira Wati', 62, 'Perempuan', 'Jl. Tlogosari No 88', '081234567894', 'Sakit Ringan', 'Makanan', 'Menunggu', 78.00, 1),
(6, '3374012345670006', 'Ahmad Fauzi', 45, 'Laki-laki', 'Kecamatan Genuk, Semarang', '081234567895', 'Sehat', 'Selimut, Air Bersih', 'Menunggu', 55.00, 2),
(7, '3374012345670007', 'Sarah Wijaya', 32, 'Perempuan', 'Jl. Gajah Raya No 25', '081234567896', 'Sakit Ringan', 'Susu Balita, Makanan', 'Diverifikasi', 68.00, 4),
(8, '3374012345670008', 'Bambang Utomo', 70, 'Laki-laki', 'Kecamatan Mangkang, Semarang', '081234567897', 'Sakit Berat', 'Obat-obatan Medis', 'Menunggu', 88.00, 7),
-- Dummy Victims representing Poskos for distributions
(-1, 'POSKO_P-01', 'Posko Tlogosari', 0, 'Laki-laki', 'Posko Tlogosari', '', 'Sehat', 'Penerima Bantuan Posko', 'Diverifikasi', 0.00, 1),
(-2, 'POSKO_P-02', 'Posko Genuk', 0, 'Laki-laki', 'Posko Genuk', '', 'Sehat', 'Penerima Bantuan Posko', 'Diverifikasi', 0.00, 2),
(-3, 'POSKO_P-03', 'Posko Pedurungan', 0, 'Laki-laki', 'Posko Pedurungan', '', 'Sehat', 'Penerima Bantuan Posko', 'Diverifikasi', 0.00, 3);

-- 4. Insert Bantuan (Aid Items)
-- Sum must be exactly 1250 (Makanan: 480, Obat-obatan: 160, Selimut: 240, Air Bersih: 370)
INSERT INTO bantuan (id_bantuan, jenis_bantuan, deskripsi, jumlah, satuan, sumber_bantuan, tanggal_diterima, status_distribusi, id_posko) VALUES
(1, 'Makanan', 'Paket makanan instan dan beras', 480.00, 'paket', 'BPBD Kota Semarang', '2026-07-01', 'Tersedia', 1),
(2, 'Obat-obatan', 'P3K dan obat flu/diare', 160.00, 'paket', 'Dinas Kesehatan', '2026-07-01', 'Tersedia', 1),
(3, 'Lainnya', 'Selimut hangat tebal', 240.00, 'pcs', 'Lions Club', '2026-07-01', 'Tersedia', 3),
(4, 'Lainnya', 'Air mineral botol 600ml', 370.00, 'dus', 'Donatur Warga', '2026-07-01', 'Tersedia', 1);

