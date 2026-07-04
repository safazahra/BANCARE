CREATE DATABASE IF NOT EXISTS bancare_db;
USE bancare_db;

CREATE TABLE pengguna (
    id_pengguna INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    nama_lengkap VARCHAR(100) NOT NULL,
    role ENUM('admin', 'petugas') NOT NULL,
    email VARCHAR(100),
    no_telepon VARCHAR(20),
    status ENUM('aktif', 'nonaktif') DEFAULT 'aktif',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE korban (
    id_korban INT PRIMARY KEY AUTO_INCREMENT,
    nik VARCHAR(20) UNIQUE NOT NULL,
    nama_lengkap VARCHAR(100) NOT NULL,
    usia INT NOT NULL,
    jenis_kelamin ENUM('Laki-laki', 'Perempuan') NOT NULL,
    alamat TEXT NOT NULL,
    no_telepon VARCHAR(20),
    status_kesehatan ENUM('Sehat', 'Sakit Ringan', 'Sakit Berat', 'Kritis') DEFAULT 'Sehat',
    kebutuhan_mendesak TEXT,
    status_verifikasi ENUM('Menunggu', 'Diverifikasi', 'Ditolak') DEFAULT 'Menunggu',
    skor_prioritas DECIMAL(5,2) DEFAULT 0,
    id_posko INT,
    jumlah_anggota_keluarga INT DEFAULT 1,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE relawan (
    id_relawan INT PRIMARY KEY AUTO_INCREMENT,
    nik VARCHAR(20) UNIQUE NOT NULL,
    nama_lengkap VARCHAR(100) NOT NULL,
    jenis_kelamin ENUM('Laki-laki', 'Perempuan') NOT NULL,
    no_telepon VARCHAR(20) NOT NULL,
    email VARCHAR(100),
    keahlian VARCHAR(200),
    status ENUM('Tersedia', 'Bertugas', 'Istirahat') DEFAULT 'Tersedia',
    id_posko INT,
    status_verifikasi ENUM('Menunggu', 'Diverifikasi', 'Ditolak') DEFAULT 'Menunggu',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE posko (
    id_posko INT PRIMARY KEY AUTO_INCREMENT,
    nama_posko VARCHAR(100) NOT NULL,
    alamat TEXT NOT NULL,
    koordinat_lat DECIMAL(10, 8),
    koordinat_long DECIMAL(11, 8),
    kapasitas INT NOT NULL,
    jumlah_penghuni INT DEFAULT 0,
    status ENUM('Aktif', 'Penuh', 'Tidak Aktif') DEFAULT 'Aktif',
    penanggung_jawab VARCHAR(100),
    no_telepon VARCHAR(20),
    status_verifikasi ENUM('Menunggu', 'Diverifikasi', 'Ditolak') DEFAULT 'Menunggu',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE bantuan (
    id_bantuan INT PRIMARY KEY AUTO_INCREMENT,
    jenis_bantuan ENUM('Makanan', 'Pakaian', 'Obat-obatan', 'Uang', 'Lainnya') NOT NULL,
    deskripsi TEXT,
    jumlah DECIMAL(10,2) NOT NULL,
    satuan VARCHAR(50) NOT NULL,
    sumber_bantuan VARCHAR(100),
    tanggal_diterima DATE NOT NULL,
    status_distribusi ENUM('Tersedia', 'Sedang Distribusi', 'Terdistribusi') DEFAULT 'Tersedia',
    id_posko INT,
    status_verifikasi ENUM('Menunggu', 'Diverifikasi', 'Ditolak') DEFAULT 'Menunggu',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE distribusi_bantuan (
    id_distribusi INT PRIMARY KEY AUTO_INCREMENT,
    id_bantuan INT NOT NULL,
    id_korban INT NOT NULL,
    jumlah_diberikan DECIMAL(10,2) NOT NULL,
    tanggal_distribusi TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    id_relawan INT,
    catatan TEXT,
    FOREIGN KEY (id_bantuan) REFERENCES bantuan(id_bantuan) ON DELETE CASCADE,
    FOREIGN KEY (id_korban) REFERENCES korban(id_korban) ON DELETE CASCADE,
    FOREIGN KEY (id_relawan) REFERENCES relawan(id_relawan) ON DELETE SET NULL
);

ALTER TABLE korban ADD FOREIGN KEY (id_posko) REFERENCES posko(id_posko) ON DELETE SET NULL;
ALTER TABLE relawan ADD FOREIGN KEY (id_posko) REFERENCES posko(id_posko) ON DELETE SET NULL;
ALTER TABLE bantuan ADD FOREIGN KEY (id_posko) REFERENCES posko(id_posko) ON DELETE SET NULL;

INSERT INTO pengguna (username, password, nama_lengkap, role, email, no_telepon) VALUES
('admin', 'admin123', 'Administrator', 'admin', 'admin@bancare.id', '081234567890'),
('petugas1', 'petugas123', 'Petugas Satu', 'petugas', 'petugas1@bancare.id', '081234567891');

INSERT INTO posko (nama_posko, alamat, kapasitas, penanggung_jawab, no_telepon) VALUES
('Posko Utama', 'Jl. Veteran No. 1, Jakarta', 200, 'Budi Santoso', '081234567892'),
('Posko Kedua', 'Jl. Merdeka No. 10, Jakarta', 150, 'Siti Aminah', '081234567893');
