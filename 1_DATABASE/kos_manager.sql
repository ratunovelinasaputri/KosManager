-- Database Aplikasi Manajemen Kos dan Pembayaran Sewa (MySQL / MariaDB XAMPP)
-- Cara pakai: phpMyAdmin > Import > pilih file ini > Go
SET NAMES utf8mb4;
CREATE DATABASE IF NOT EXISTS kos_manager CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE kos_manager;
SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS pengingat, pengumuman, pengaduan, pengeluaran, pembayaran, tagihan, sewa, kamar, kos, pengguna;
SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE pengguna (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nama VARCHAR(100) NOT NULL,
  email VARCHAR(120) NOT NULL UNIQUE,
  no_hp VARCHAR(20) DEFAULT NULL,
  password_hash VARCHAR(255) NOT NULL,
  peran ENUM('pemilik','penyewa') NOT NULL,
  dibuat_pada TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE kos (
  id INT AUTO_INCREMENT PRIMARY KEY,
  pemilik_id INT NOT NULL,
  nama VARCHAR(100) NOT NULL,
  alamat VARCHAR(255) NOT NULL,
  FOREIGN KEY (pemilik_id) REFERENCES pengguna(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE kamar (
  id INT AUTO_INCREMENT PRIMARY KEY,
  kos_id INT NOT NULL,
  nomor VARCHAR(10) NOT NULL,
  tipe VARCHAR(20) NOT NULL,
  harga_bulanan INT NOT NULL,
  fasilitas VARCHAR(255) DEFAULT NULL,
  status ENUM('terisi','kosong','perbaikan') NOT NULL DEFAULT 'kosong',
  UNIQUE KEY uq_kamar (kos_id, nomor),
  FOREIGN KEY (kos_id) REFERENCES kos(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE sewa (
  id INT AUTO_INCREMENT PRIMARY KEY,
  kamar_id INT NOT NULL,
  penyewa_id INT NOT NULL,
  tanggal_masuk DATE NOT NULL,
  tanggal_keluar DATE DEFAULT NULL,
  deposit INT NOT NULL DEFAULT 0,
  status ENUM('aktif','selesai') NOT NULL DEFAULT 'aktif',
  FOREIGN KEY (kamar_id) REFERENCES kamar(id),
  FOREIGN KEY (penyewa_id) REFERENCES pengguna(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE tagihan (
  id INT AUTO_INCREMENT PRIMARY KEY,
  sewa_id INT NOT NULL,
  periode DATE NOT NULL,
  biaya_sewa INT NOT NULL,
  biaya_listrik_air INT NOT NULL DEFAULT 0,
  total INT NOT NULL,
  jatuh_tempo DATE NOT NULL,
  status ENUM('belum_bayar','lunas','terlambat') NOT NULL DEFAULT 'belum_bayar',
  UNIQUE KEY uq_tagihan (sewa_id, periode),
  FOREIGN KEY (sewa_id) REFERENCES sewa(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE pembayaran (
  id INT AUTO_INCREMENT PRIMARY KEY,
  tagihan_id INT NOT NULL,
  jumlah INT NOT NULL,
  metode ENUM('transfer','qris','dompet_digital') NOT NULL,
  referensi VARCHAR(50) DEFAULT NULL,
  status ENUM('menunggu','berhasil','gagal') NOT NULL DEFAULT 'berhasil',
  dibayar_pada DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (tagihan_id) REFERENCES tagihan(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE pengeluaran (
  id INT AUTO_INCREMENT PRIMARY KEY,
  kos_id INT NOT NULL,
  kategori VARCHAR(50) NOT NULL,
  deskripsi VARCHAR(255) DEFAULT NULL,
  jumlah INT NOT NULL,
  tanggal DATE NOT NULL,
  FOREIGN KEY (kos_id) REFERENCES kos(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE pengaduan (
  id INT AUTO_INCREMENT PRIMARY KEY,
  sewa_id INT NOT NULL,
  kategori VARCHAR(30) NOT NULL DEFAULT 'Lainnya',
  judul VARCHAR(150) NOT NULL,
  deskripsi TEXT,
  status ENUM('diajukan','diproses','selesai') NOT NULL DEFAULT 'diajukan',
  dibuat_pada DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  selesai_pada DATETIME DEFAULT NULL,
  FOREIGN KEY (sewa_id) REFERENCES sewa(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE pengumuman (
  id INT AUTO_INCREMENT PRIMARY KEY,
  kos_id INT NOT NULL,
  judul VARCHAR(150) NOT NULL,
  isi TEXT NOT NULL,
  dibuat_pada DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (kos_id) REFERENCES kos(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE pengingat (
  id INT AUTO_INCREMENT PRIMARY KEY,
  tagihan_id INT NOT NULL,
  dikirim_pada DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (tagihan_id) REFERENCES tagihan(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ===== DATA CONTOH =====
-- Semua akun memakai kata sandi: password123 (disimpan sebagai SHA-256)

INSERT INTO pengguna (id,nama,email,no_hp,password_hash,peran) VALUES
(1,'Hendra Wijaya','hendra@kos.com','081200000001',SHA2('password123',256),'pemilik'),
(2,'Andi Wijaya','andi@kos.com','081234506780',SHA2('password123',256),'penyewa'),
(3,'Dewi Lestari','dewi@kos.com','081234506781',SHA2('password123',256),'penyewa'),
(4,'Budi Santoso','budi@kos.com','081234506782',SHA2('password123',256),'penyewa'),
(5,'Sari Anggraini','sari@kos.com','081234506783',SHA2('password123',256),'penyewa'),
(6,'Fajar Nugroho','fajar@kos.com','081234506784',SHA2('password123',256),'penyewa'),
(7,'Rina Marlina','rina@kos.com','081234506785',SHA2('password123',256),'penyewa'),
(8,'Agus Setiawan','agus@kos.com','081234506786',SHA2('password123',256),'penyewa'),
(9,'Rian Pratama','rian@kos.com','081234506787',SHA2('password123',256),'penyewa'),
(10,'Lina Kartika','lina@kos.com','081234506788',SHA2('password123',256),'penyewa'),
(11,'Hadi Gunawan','hadi@kos.com','081234506789',SHA2('password123',256),'penyewa'),
(12,'Maya Putri','maya@kos.com','081234506790',SHA2('password123',256),'penyewa'),
(13,'Doni Saputra','doni@kos.com','081234506791',SHA2('password123',256),'penyewa'),
(14,'Tia Rahayu','tia@kos.com','081234506792',SHA2('password123',256),'penyewa');

INSERT INTO kos (id,pemilik_id,nama,alamat) VALUES (1,1,'Kos Melati Indah','Jl. Melati No. 12, Yogyakarta');

INSERT INTO kamar (id,kos_id,nomor,tipe,harga_bulanan,fasilitas,status) VALUES
(1,1,'01','AC',1500000,'Kasur, lemari, kamar mandi dalam, AC','terisi'),
(2,1,'02','AC',1500000,'Kasur, lemari, kamar mandi dalam, AC','terisi'),
(3,1,'03','Non-AC',1200000,'Kasur, lemari, kamar mandi dalam','terisi'),
(4,1,'04','Non-AC',1200000,'Kasur, lemari, kamar mandi dalam','kosong'),
(5,1,'05','AC',1500000,'Kasur, lemari, kamar mandi dalam, AC','perbaikan'),
(6,1,'06','AC',1500000,'Kasur, lemari, kamar mandi dalam, AC','kosong'),
(7,1,'07','AC',1500000,'Kasur, lemari, kamar mandi dalam, AC','terisi'),
(8,1,'08','Non-AC',1200000,'Kasur, lemari, kamar mandi dalam','terisi'),
(9,1,'09','AC',1500000,'Kasur, lemari, kamar mandi dalam, AC','terisi'),
(10,1,'10','Non-AC',1200000,'Kasur, lemari, kamar mandi dalam','terisi'),
(11,1,'11','AC',1500000,'Kasur, lemari, kamar mandi dalam, AC','terisi'),
(12,1,'12','Non-AC',1200000,'Kasur, lemari, kamar mandi dalam','terisi'),
(13,1,'13','AC',1500000,'Kasur, lemari, kamar mandi dalam, AC','terisi'),
(14,1,'14','Non-AC',1200000,'Kasur, lemari, kamar mandi dalam','terisi'),
(15,1,'15','AC',1500000,'Kasur, lemari, kamar mandi dalam, AC','terisi'),
(16,1,'16','Non-AC',1200000,'Kasur, lemari, kamar mandi dalam','terisi');

INSERT INTO sewa (id,kamar_id,penyewa_id,tanggal_masuk,deposit,status) VALUES
(1,1,2,'2026-01-05',1500000,'aktif'),
(2,2,3,'2026-02-01',1500000,'aktif'),
(3,3,4,'2026-03-01',1200000,'aktif'),
(4,7,5,'2026-02-15',1500000,'aktif'),
(5,8,6,'2026-04-01',1200000,'aktif'),
(6,9,7,'2026-04-10',1500000,'aktif'),
(7,10,8,'2026-05-01',1200000,'aktif'),
(8,11,9,'2026-05-20',1500000,'aktif'),
(9,12,10,'2026-06-01',1200000,'aktif'),
(10,13,11,'2026-06-15',1500000,'aktif'),
(11,14,12,'2026-01-20',1200000,'aktif'),
(12,15,13,'2026-03-15',1500000,'aktif'),
(13,16,14,'2026-06-01',1200000,'aktif');

INSERT INTO tagihan (id,sewa_id,periode,biaya_sewa,biaya_listrik_air,total,jatuh_tempo,status) VALUES
(1,1,'2026-07-01',1500000,100000,1600000,'2026-07-15','lunas'),
(2,1,'2026-08-01',1500000,100000,1600000,'2026-08-15','lunas'),
(3,1,'2026-09-01',1500000,100000,1600000,'2026-09-15','lunas'),
(4,1,'2026-10-01',1500000,100000,1600000,'2026-10-15','lunas'),
(5,1,'2026-11-01',1500000,100000,1600000,'2026-11-15','lunas'),
(6,2,'2026-07-01',1500000,100000,1600000,'2026-07-15','lunas'),
(7,2,'2026-08-01',1500000,100000,1600000,'2026-08-15','lunas'),
(8,2,'2026-09-01',1500000,100000,1600000,'2026-09-15','lunas'),
(9,2,'2026-10-01',1500000,100000,1600000,'2026-10-15','lunas'),
(10,2,'2026-11-01',1500000,100000,1600000,'2026-11-15','lunas'),
(11,3,'2026-07-01',1200000,100000,1300000,'2026-07-15','lunas'),
(12,3,'2026-08-01',1200000,100000,1300000,'2026-08-15','lunas'),
(13,3,'2026-09-01',1200000,100000,1300000,'2026-09-15','lunas'),
(14,3,'2026-10-01',1200000,100000,1300000,'2026-10-15','lunas'),
(15,3,'2026-11-01',1200000,100000,1300000,'2026-11-15','belum_bayar'),
(16,4,'2026-07-01',1500000,100000,1600000,'2026-07-15','lunas'),
(17,4,'2026-08-01',1500000,100000,1600000,'2026-08-15','lunas'),
(18,4,'2026-09-01',1500000,100000,1600000,'2026-09-15','lunas'),
(19,4,'2026-10-01',1500000,100000,1600000,'2026-10-15','lunas'),
(20,4,'2026-11-01',1500000,100000,1600000,'2026-11-15','belum_bayar'),
(21,5,'2026-07-01',1200000,100000,1300000,'2026-07-15','lunas'),
(22,5,'2026-08-01',1200000,100000,1300000,'2026-08-15','lunas'),
(23,5,'2026-09-01',1200000,100000,1300000,'2026-09-15','lunas'),
(24,5,'2026-10-01',1200000,100000,1300000,'2026-10-15','lunas'),
(25,5,'2026-11-01',1200000,100000,1300000,'2026-11-15','lunas'),
(26,6,'2026-07-01',1500000,100000,1600000,'2026-07-15','lunas'),
(27,6,'2026-08-01',1500000,100000,1600000,'2026-08-15','lunas'),
(28,6,'2026-09-01',1500000,100000,1600000,'2026-09-15','lunas'),
(29,6,'2026-10-01',1500000,100000,1600000,'2026-10-15','lunas'),
(30,6,'2026-11-01',1500000,100000,1600000,'2026-11-15','lunas'),
(31,7,'2026-07-01',1200000,100000,1300000,'2026-07-15','lunas'),
(32,7,'2026-08-01',1200000,100000,1300000,'2026-08-15','lunas'),
(33,7,'2026-09-01',1200000,100000,1300000,'2026-09-15','lunas'),
(34,7,'2026-10-01',1200000,100000,1300000,'2026-10-15','lunas'),
(35,7,'2026-11-01',1200000,100000,1300000,'2026-11-15','lunas'),
(36,8,'2026-07-01',1500000,100000,1600000,'2026-07-15','lunas'),
(37,8,'2026-08-01',1500000,100000,1600000,'2026-08-15','lunas'),
(38,8,'2026-09-01',1500000,100000,1600000,'2026-09-15','lunas'),
(39,8,'2026-10-01',1500000,100000,1600000,'2026-10-15','lunas'),
(40,8,'2026-11-01',1500000,100000,1600000,'2026-11-15','belum_bayar'),
(41,9,'2026-07-01',1200000,100000,1300000,'2026-07-15','lunas'),
(42,9,'2026-08-01',1200000,100000,1300000,'2026-08-15','lunas'),
(43,9,'2026-09-01',1200000,100000,1300000,'2026-09-15','lunas'),
(44,9,'2026-10-01',1200000,100000,1300000,'2026-10-15','lunas'),
(45,9,'2026-11-01',1200000,100000,1300000,'2026-11-15','lunas'),
(46,10,'2026-07-01',1500000,100000,1600000,'2026-07-15','lunas'),
(47,10,'2026-08-01',1500000,100000,1600000,'2026-08-15','lunas'),
(48,10,'2026-09-01',1500000,100000,1600000,'2026-09-15','lunas'),
(49,10,'2026-10-01',1500000,100000,1600000,'2026-10-15','lunas'),
(50,10,'2026-11-01',1500000,100000,1600000,'2026-11-15','lunas'),
(51,11,'2026-07-01',1200000,100000,1300000,'2026-07-15','lunas'),
(52,11,'2026-08-01',1200000,100000,1300000,'2026-08-15','lunas'),
(53,11,'2026-09-01',1200000,100000,1300000,'2026-09-15','lunas'),
(54,11,'2026-10-01',1200000,100000,1300000,'2026-10-15','lunas'),
(55,11,'2026-11-01',1200000,100000,1300000,'2026-11-15','lunas'),
(56,12,'2026-07-01',1500000,100000,1600000,'2026-07-15','lunas'),
(57,12,'2026-08-01',1500000,100000,1600000,'2026-08-15','lunas'),
(58,12,'2026-09-01',1500000,100000,1600000,'2026-09-15','lunas'),
(59,12,'2026-10-01',1500000,100000,1600000,'2026-10-15','lunas'),
(60,12,'2026-11-01',1500000,100000,1600000,'2026-11-15','lunas'),
(61,13,'2026-07-01',1200000,100000,1300000,'2026-07-15','lunas'),
(62,13,'2026-08-01',1200000,100000,1300000,'2026-08-15','lunas'),
(63,13,'2026-09-01',1200000,100000,1300000,'2026-09-15','lunas'),
(64,13,'2026-10-01',1200000,100000,1300000,'2026-10-15','lunas'),
(65,13,'2026-11-01',1200000,100000,1300000,'2026-11-15','lunas');

INSERT INTO pembayaran (id,tagihan_id,jumlah,metode,referensi,status,dibayar_pada) VALUES
(1,1,1600000,'qris','TRX-0001','berhasil','2026-07-03 10:01:00'),
(2,2,1600000,'dompet_digital','TRX-0002','berhasil','2026-08-03 10:01:00'),
(3,3,1600000,'transfer','TRX-0003','berhasil','2026-09-03 10:01:00'),
(4,4,1600000,'qris','TRX-0004','berhasil','2026-10-03 10:01:00'),
(5,5,1600000,'dompet_digital','TRX-0005','berhasil','2026-11-03 10:01:00'),
(6,6,1600000,'transfer','TRX-0006','berhasil','2026-07-04 10:02:00'),
(7,7,1600000,'qris','TRX-0007','berhasil','2026-08-04 10:02:00'),
(8,8,1600000,'dompet_digital','TRX-0008','berhasil','2026-09-04 10:02:00'),
(9,9,1600000,'transfer','TRX-0009','berhasil','2026-10-04 10:02:00'),
(10,10,1600000,'qris','TRX-0010','berhasil','2026-11-04 10:02:00'),
(11,11,1300000,'dompet_digital','TRX-0011','berhasil','2026-07-05 10:03:00'),
(12,12,1300000,'transfer','TRX-0012','berhasil','2026-08-05 10:03:00'),
(13,13,1300000,'qris','TRX-0013','berhasil','2026-09-05 10:03:00'),
(14,14,1300000,'dompet_digital','TRX-0014','berhasil','2026-10-05 10:03:00'),
(15,16,1600000,'transfer','TRX-0015','berhasil','2026-07-06 10:04:00'),
(16,17,1600000,'qris','TRX-0016','berhasil','2026-08-06 10:04:00'),
(17,18,1600000,'dompet_digital','TRX-0017','berhasil','2026-09-06 10:04:00'),
(18,19,1600000,'transfer','TRX-0018','berhasil','2026-10-06 10:04:00'),
(19,21,1300000,'qris','TRX-0019','berhasil','2026-07-07 10:05:00'),
(20,22,1300000,'dompet_digital','TRX-0020','berhasil','2026-08-07 10:05:00'),
(21,23,1300000,'transfer','TRX-0021','berhasil','2026-09-07 10:05:00'),
(22,24,1300000,'qris','TRX-0022','berhasil','2026-10-07 10:05:00'),
(23,25,1300000,'dompet_digital','TRX-0023','berhasil','2026-11-07 10:05:00'),
(24,26,1600000,'transfer','TRX-0024','berhasil','2026-07-08 10:06:00'),
(25,27,1600000,'qris','TRX-0025','berhasil','2026-08-08 10:06:00'),
(26,28,1600000,'dompet_digital','TRX-0026','berhasil','2026-09-08 10:06:00'),
(27,29,1600000,'transfer','TRX-0027','berhasil','2026-10-08 10:06:00'),
(28,30,1600000,'qris','TRX-0028','berhasil','2026-11-08 10:06:00'),
(29,31,1300000,'dompet_digital','TRX-0029','berhasil','2026-07-09 10:07:00'),
(30,32,1300000,'transfer','TRX-0030','berhasil','2026-08-09 10:07:00'),
(31,33,1300000,'qris','TRX-0031','berhasil','2026-09-09 10:07:00'),
(32,34,1300000,'dompet_digital','TRX-0032','berhasil','2026-10-09 10:07:00'),
(33,35,1300000,'transfer','TRX-0033','berhasil','2026-11-09 10:07:00'),
(34,36,1600000,'qris','TRX-0034','berhasil','2026-07-10 10:08:00'),
(35,37,1600000,'dompet_digital','TRX-0035','berhasil','2026-08-10 10:08:00'),
(36,38,1600000,'transfer','TRX-0036','berhasil','2026-09-10 10:08:00'),
(37,39,1600000,'qris','TRX-0037','berhasil','2026-10-10 10:08:00'),
(38,41,1300000,'dompet_digital','TRX-0038','berhasil','2026-07-02 10:09:00'),
(39,42,1300000,'transfer','TRX-0039','berhasil','2026-08-02 10:09:00'),
(40,43,1300000,'qris','TRX-0040','berhasil','2026-09-02 10:09:00'),
(41,44,1300000,'dompet_digital','TRX-0041','berhasil','2026-10-02 10:09:00'),
(42,45,1300000,'transfer','TRX-0042','berhasil','2026-11-02 10:09:00'),
(43,46,1600000,'qris','TRX-0043','berhasil','2026-07-03 10:10:00'),
(44,47,1600000,'dompet_digital','TRX-0044','berhasil','2026-08-03 10:10:00'),
(45,48,1600000,'transfer','TRX-0045','berhasil','2026-09-03 10:10:00'),
(46,49,1600000,'qris','TRX-0046','berhasil','2026-10-03 10:10:00'),
(47,50,1600000,'dompet_digital','TRX-0047','berhasil','2026-11-03 10:10:00'),
(48,51,1300000,'transfer','TRX-0048','berhasil','2026-07-04 10:11:00'),
(49,52,1300000,'qris','TRX-0049','berhasil','2026-08-04 10:11:00'),
(50,53,1300000,'dompet_digital','TRX-0050','berhasil','2026-09-04 10:11:00'),
(51,54,1300000,'transfer','TRX-0051','berhasil','2026-10-04 10:11:00'),
(52,55,1300000,'qris','TRX-0052','berhasil','2026-11-04 10:11:00'),
(53,56,1600000,'dompet_digital','TRX-0053','berhasil','2026-07-05 10:12:00'),
(54,57,1600000,'transfer','TRX-0054','berhasil','2026-08-05 10:12:00'),
(55,58,1600000,'qris','TRX-0055','berhasil','2026-09-05 10:12:00'),
(56,59,1600000,'dompet_digital','TRX-0056','berhasil','2026-10-05 10:12:00'),
(57,60,1600000,'transfer','TRX-0057','berhasil','2026-11-05 10:12:00'),
(58,61,1300000,'qris','TRX-0058','berhasil','2026-07-06 10:13:00'),
(59,62,1300000,'dompet_digital','TRX-0059','berhasil','2026-08-06 10:13:00'),
(60,63,1300000,'transfer','TRX-0060','berhasil','2026-09-06 10:13:00'),
(61,64,1300000,'qris','TRX-0061','berhasil','2026-10-06 10:13:00'),
(62,65,1300000,'dompet_digital','TRX-0062','berhasil','2026-11-06 10:13:00');

INSERT INTO pengeluaran (kos_id,kategori,deskripsi,jumlah,tanggal) VALUES
(1,'Listrik & air','Tagihan PLN dan PDAM',1800000,'2026-11-05'),
(1,'Perbaikan kamar','Perbaikan kamar 05',1500000,'2026-11-08'),
(1,'Kebersihan','Petugas kebersihan',800000,'2026-11-10'),
(1,'Listrik & air','Tagihan PLN dan PDAM',1700000,'2026-10-05'),
(1,'Kebersihan','Petugas kebersihan',800000,'2026-10-10');

INSERT INTO pengaduan (sewa_id,kategori,judul,deskripsi,status,dibuat_pada,selesai_pada) VALUES
(3,'Air','Keran air bocor','Keran di kamar mandi menetes terus.','diproses','2026-11-10 09:00:00',NULL),
(3,'Listrik','Lampu kamar mati','Lampu utama kamar tidak menyala.','selesai','2026-10-28 19:00:00','2026-10-29 10:00:00'),
(3,'Lainnya','Wi-Fi lambat','Koneksi Wi-Fi sering putus.','selesai','2026-10-15 20:00:00','2026-10-16 14:00:00');

INSERT INTO pengumuman (kos_id,judul,isi) VALUES
(1,'Jadwal pembersihan','Pembersihan area bersama dilakukan setiap Sabtu pukul 09.00.'),
(1,'Pembayaran sewa','Mohon bayar sewa sebelum tanggal 15 setiap bulan.');
