-- Database: db_pegadaian
-- Aplikasi Data Entri Pegadaian Barang

CREATE DATABASE IF NOT EXISTS `db_pegadaian`;
USE `db_pegadaian`;

-- Tabel akun pengguna
CREATE TABLE IF NOT EXISTS `tb_user` (
  `id` INT NOT NULL AUTO_INCREMENT,
  `username` VARCHAR(50) NOT NULL,
  `password` VARCHAR(50) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uq_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT IGNORE INTO `tb_user` (`username`, `password`) VALUES
('admin', 'admin'),
('petugas', '12345');

-- Tabel data pegadaian barang
CREATE TABLE IF NOT EXISTS `tb_gadai` (
  `no_gadai` VARCHAR(20) NOT NULL,
  `nama_nasabah` VARCHAR(100) NOT NULL,
  `nama_barang` VARCHAR(100) NOT NULL,
  `kategori` VARCHAR(50) NOT NULL,
  `nilai_pinjaman` BIGINT NOT NULL,
  `tgl_gadai` DATE NOT NULL,
  `status` VARCHAR(20) NOT NULL,
  `keterangan` TEXT,
  PRIMARY KEY (`no_gadai`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT IGNORE INTO `tb_gadai` (`no_gadai`, `nama_nasabah`, `nama_barang`, `kategori`, `nilai_pinjaman`, `tgl_gadai`, `status`, `keterangan`) VALUES
('GD-001', 'Budi Santoso', 'Laptop Asus VivoBook 14', 'Elektronik', 3500000, '2026-12-01', 'Aktif', 'Lengkap charger dan tas'),
('GD-002', 'Siti Aminah', 'Cincin Emas 5 Gram', 'Emas / Perhiasan', 4800000, '2026-12-02', 'Aktif', 'Ada surat pembelian toko'),
('GD-003', 'Andi Wijaya', 'Kamera Canon EOS M50', 'Elektronik', 4000000, '2026-11-25', 'Lunas', 'Sudah ditebus lunas');
