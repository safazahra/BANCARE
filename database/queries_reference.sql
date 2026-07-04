-- BANCARE Database Queries Reference
-- Kumpulan query SQL yang berguna untuk maintenance dan troubleshooting

-- ============================================
-- 1. QUERY STATISTIK DASHBOARD
-- ============================================

-- Total semua data
SELECT 
    (SELECT COUNT(*) FROM korban) as total_korban,
    (SELECT COUNT(*) FROM relawan) as total_relawan,
    (SELECT COUNT(*) FROM posko) as total_posko,
    (SELECT COUNT(*) FROM bantuan) as total_bantuan;

-- Statistik korban berdasarkan status kesehatan
SELECT status_kesehatan, COUNT(*) as jumlah
FROM korban
GROUP BY status_kesehatan
ORDER BY jumlah DESC;

-- Statistik korban berdasarkan status verifikasi
SELECT status_verifikasi, COUNT(*) as jumlah
FROM korban
GROUP BY status_verifikasi;

-- ============================================
-- 2. QUERY PRIORITAS AI
-- ============================================

-- Top 10 korban dengan prioritas tertinggi
SELECT 
    nik, 
    nama_lengkap, 
    usia, 
    status_kesehatan, 
    kebutuhan_mendesak, 
    skor_prioritas
FROM korban
WHERE status_verifikasi = 'Diverifikasi'
ORDER BY skor_prioritas DESC
LIMIT 10;

-- Korban dengan status kritis
SELECT nama_lengkap, usia, status_kesehatan, no_telepon
FROM korban
WHERE status_kesehatan = 'Kritis'
ORDER BY skor_prioritas DESC;

-- Update skor prioritas untuk semua korban (manual)
UPDATE korban 
SET skor_prioritas = 0 
WHERE skor_prioritas IS NULL;

-- ============================================
-- 3. QUERY MANAJEMEN POSKO
-- ============================================

-- Kapasitas posko real-time
SELECT 
    nama_posko,
    kapasitas,
    jumlah_penghuni,
    (kapasitas - jumlah_penghuni) as sisa_kapasitas,
    ROUND((jumlah_penghuni / kapasitas * 100), 2) as persentase_terisi,
    status
FROM posko
ORDER BY sisa_kapasitas ASC;

-- Posko yang hampir penuh (>80%)
SELECT nama_posko, kapasitas, jumlah_penghuni, 
       (kapasitas - jumlah_penghuni) as sisa
FROM posko
WHERE (jumlah_penghuni / kapasitas) > 0.8
ORDER BY sisa ASC;

-- Posko tersedia (masih ada kapasitas)
SELECT nama_posko, (kapasitas - jumlah_penghuni) as sisa_kapasitas
FROM posko
WHERE status = 'Aktif' AND jumlah_penghuni < kapasitas;

-- ============================================
-- 4. QUERY MANAJEMEN RELAWAN
-- ============================================

-- Relawan tersedia berdasarkan keahlian
SELECT keahlian, COUNT(*) as jumlah_tersedia
FROM relawan
WHERE status = 'Tersedia'
GROUP BY keahlian;

-- Relawan berdasarkan posko
SELECT 
    p.nama_posko,
    COUNT(r.id_relawan) as jumlah_relawan,
    SUM(CASE WHEN r.status = 'Tersedia' THEN 1 ELSE 0 END) as tersedia,
    SUM(CASE WHEN r.status = 'Bertugas' THEN 1 ELSE 0 END) as bertugas
FROM posko p
LEFT JOIN relawan r ON p.id_posko = r.id_posko
GROUP BY p.id_posko, p.nama_posko;

-- ============================================
-- 5. QUERY MANAJEMEN BANTUAN
-- ============================================

-- Bantuan tersedia berdasarkan jenis
SELECT 
    jenis_bantuan,
    COUNT(*) as jumlah_item,
    SUM(jumlah) as total_quantity
FROM bantuan
WHERE status_distribusi = 'Tersedia'
GROUP BY jenis_bantuan;

-- Bantuan yang sudah terdistribusi
SELECT 
    jenis_bantuan,
    deskripsi,
    jumlah,
    satuan,
    tanggal_diterima
FROM bantuan
WHERE status_distribusi = 'Terdistribusi'
ORDER BY tanggal_diterima DESC;

-- Stok bantuan per posko
SELECT 
    p.nama_posko,
    b.jenis_bantuan,
    COUNT(b.id_bantuan) as jumlah_item
FROM posko p
LEFT JOIN bantuan b ON p.id_posko = b.id_posko
WHERE b.status_distribusi = 'Tersedia'
GROUP BY p.id_posko, b.jenis_bantuan
ORDER BY p.nama_posko, b.jenis_bantuan;

-- ============================================
-- 6. QUERY REPORTING
-- ============================================

-- Laporan lengkap per posko
SELECT 
    p.nama_posko,
    p.alamat,
    p.kapasitas,
    p.jumlah_penghuni,
    (p.kapasitas - p.jumlah_penghuni) as sisa_kapasitas,
    COUNT(DISTINCT k.id_korban) as jumlah_korban,
    COUNT(DISTINCT r.id_relawan) as jumlah_relawan,
    COUNT(DISTINCT b.id_bantuan) as jumlah_bantuan
FROM posko p
LEFT JOIN korban k ON p.id_posko = k.id_posko
LEFT JOIN relawan r ON p.id_posko = r.id_posko
LEFT JOIN bantuan b ON p.id_posko = b.id_posko
GROUP BY p.id_posko;

-- Korban yang belum terverifikasi
SELECT nik, nama_lengkap, usia, status_kesehatan, created_at
FROM korban
WHERE status_verifikasi = 'Menunggu'
ORDER BY created_at ASC;

-- ============================================
-- 7. QUERY MAINTENANCE
-- ============================================

-- Reset password user (change 'username' dan 'newpassword')
UPDATE pengguna 
SET password = 'newpassword' 
WHERE username = 'admin';

-- Nonaktifkan user
UPDATE pengguna 
SET status = 'nonaktif' 
WHERE username = 'petugas1';

-- Aktivasi kembali user
UPDATE pengguna 
SET status = 'aktif' 
WHERE username = 'petugas1';

-- Hapus data lama (hati-hati!)
DELETE FROM korban 
WHERE created_at < DATE_SUB(NOW(), INTERVAL 6 MONTH);

-- ============================================
-- 8. QUERY BACKUP & RESTORE
-- ============================================

-- Export data ke CSV (via command line)
-- mysql -u root -p -e "SELECT * FROM bancare_db.korban" | sed 's/\t/,/g' > korban_backup.csv

-- Truncate all tables (DANGER! Hapus semua data)
-- SET FOREIGN_KEY_CHECKS = 0;
-- TRUNCATE TABLE distribusi_bantuan;
-- TRUNCATE TABLE bantuan;
-- TRUNCATE TABLE korban;
-- TRUNCATE TABLE relawan;
-- TRUNCATE TABLE posko;
-- TRUNCATE TABLE pengguna;
-- SET FOREIGN_KEY_CHECKS = 1;

-- ============================================
-- 9. QUERY ANALYTICS (ADVANCED)
-- ============================================

-- Tren penerimaan korban per bulan
SELECT 
    DATE_FORMAT(created_at, '%Y-%m') as bulan,
    COUNT(*) as jumlah_korban_baru
FROM korban
GROUP BY bulan
ORDER BY bulan DESC;

-- Distribusi usia korban
SELECT 
    CASE 
        WHEN usia < 5 THEN '0-4 tahun'
        WHEN usia BETWEEN 5 AND 17 THEN '5-17 tahun'
        WHEN usia BETWEEN 18 AND 49 THEN '18-49 tahun'
        WHEN usia BETWEEN 50 AND 59 THEN '50-59 tahun'
        ELSE '60+ tahun'
    END as kelompok_usia,
    COUNT(*) as jumlah
FROM korban
GROUP BY kelompok_usia
ORDER BY 
    CASE kelompok_usia
        WHEN '0-4 tahun' THEN 1
        WHEN '5-17 tahun' THEN 2
        WHEN '18-49 tahun' THEN 3
        WHEN '50-59 tahun' THEN 4
        ELSE 5
    END;

-- Efektivitas distribusi bantuan
SELECT 
    jenis_bantuan,
    COUNT(*) as total_bantuan,
    SUM(CASE WHEN status_distribusi = 'Terdistribusi' THEN 1 ELSE 0 END) as terdistribusi,
    ROUND(SUM(CASE WHEN status_distribusi = 'Terdistribusi' THEN 1 ELSE 0 END) / COUNT(*) * 100, 2) as persentase_distribusi
FROM bantuan
GROUP BY jenis_bantuan;
