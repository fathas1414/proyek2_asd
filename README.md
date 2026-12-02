# Sistem Rekomendasi Pengambilan Mata Kuliah

Program ini dibuat untuk memenuhi tugas Proyek 2 mata kuliah Algoritma dan Struktur Data. Sistem akan membaca tiga berkas masukan (`matakuliah.csv`, `prasyarat.csv`, dan `mhs_xx.txt`), lalu menampilkan daftar mata kuliah yang sudah bisa diambil pada semester berikutnya beserta daftar mata kuliah yang belum bisa diambil lengkap dengan alasannya.

Seluruh struktur data utama di dalam program ini, mulai dari *linked list* hingga graf prasyarat, diimplementasikan secara mandiri tanpa menggunakan koleksi bawaan Java seperti `TreeMap`, `TreeSet`, ataupun `ArrayList`.

## Anggota Kelompok & Pembagian Tugas

* **Sulthan Fathan Albany (255150707111076)**: Struktur data inti (`Matakuliah.java`, `DaftarTaut.java`, `GrafPrasyarat.java`)
* **Nadya Aurelly Putri (255150700111036)**: Pembaca file & data mahasiswa (`PembacaFile.java`, `DataMahasiswa.java`)
* **Mohammed Ilham (255150707111086)**: Algoritma rekomendasi (`Rekomendasi.java`)
* **Talitha Althaf Nugroho (255150700111044)**: Program utama, output, pengujian, laporan (`Main.java`, `UjiSistem.java`, `README.md`, `laporan/`)

## Struktur Proyek

```text
proyek2_asd/
├── data/
│   ├── matakuliah.csv
│   ├── prasyarat.csv
│   ├── mhs_01.txt
│   ├── mhs_02.txt
│   └── mhs_03.txt
├── laporan/
│   └── Laporan Proyek 2 ASD.pdf
├── src/
│   ├── DaftarTaut.java
│   ├── DataMahasiswa.java
│   ├── GrafPrasyarat.java
│   ├── Main.java
│   ├── Matakuliah.java
│   ├── PembacaFile.java
│   ├── Rekomendasi.java
│   ├── UjiGraf.java
│   └── UjiSistem.java
├── .gitignore
└── README.md
```

## Format Berkas Masukan

Seluruh berkas data disimpan di dalam folder `data/` dengan ketentuan format sebagai berikut:

* **`matakuliah.csv`**: Berisi daftar mata kuliah kurikulum beserta kode, nama mata kuliah, jumlah SKS, semester ideal, dan periode penawaran (`Ganjil`, `Genap`, atau `Keduanya`).
* **`prasyarat.csv`**: Berisi pasangan relasi prasyarat antarmata kuliah dengan format `kode_prasyarat;kode_matakuliah` (contoh: `PDAS;PLAN`).
* **`mhs_xx.txt`**: Berisi informasi target semester berikutnya (`Ganjil` atau `Genap`) dan daftar kode mata kuliah yang telah diluluskan mahasiswa.

## Cara Menjalankan Program

Jalankan perintah berikut dari direktori utama (`proyek2_asd/`) untuk mengompilasi seluruh kode sumber dan menjalankan program utama:

```bash
javac -d out src/*.java
java -cp out Main
```

## Pengujian

Proyek ini dilengkapi dua kelas pengujian mandiri untuk memvalidasi struktur data maupun alur keseluruhan sistem:

```bash
# Menjalankan unit test struktur data graf dan linked list
java -cp out UjiGraf

# Menjalankan integration test dengan berkas data kurikulum dan mahasiswa
java -cp out UjiSistem
```

## Contoh Keluaran Program

Saat dijalankan, program akan mengelompokkan mata kuliah ke dalam dua bagian utama berdasarkan hasil pengecekan periode semester dan status kelulusan prasyarat:

```text
Target Semester Berikutnya: Genap

Mata Kuliah yang Dapat Diambil:
- [PLAN] Pemrograman Lanjut (4 SKS)
- [BASD] Basis Data (4 SKS)
...

Mata Kuliah yang Belum Dapat Diambil:
- [ALSD] Algoritma dan Struktur Data -> Alasan: Prasyarat belum lulus (PLAN)
- [JARK] Jaringan Komputer -> Alasan: Tidak ditawarkan pada semester Genap
...
```
