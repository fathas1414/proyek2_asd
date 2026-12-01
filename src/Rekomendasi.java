/**
 * Algoritma rekomendasi pengambilan mata kuliah.
 *
 * Input : GrafPrasyarat (semua MK + relasi prasyarat) dan DataMahasiswa (lulus + semester berikutnya).
 * Output: daftar MK yang bisa diambil + daftar MK yang belum bisa beserta alasannya.
   Dibuat oleh: Ilham
 */
public class Rekomendasi {

    private static DaftarTaut<Matakuliah> bisaDiambil = new DaftarTaut<>();
    private static DaftarTaut<String> belumBisa = new DaftarTaut<>();

    public static DaftarTaut<Matakuliah> getBisaDiambil() { return bisaDiambil; }
    public static DaftarTaut<String> getBelumBisa()       { return belumBisa; }

     //Hitung rekomendasi. Aman dipanggil berkali-kali      
    public static void hitung(GrafPrasyarat graf, DataMahasiswa mhs) {
        bersihkan();

        String semester = mhs.getSemesterBerikutnya();
        if (semester == null) {
            belumBisa.tambah("(semester berikutnya belum di-set di file mahasiswa)");
            return;
        }

        // iterasi semua MK di graf, urut sesuai matakuliah.csv
        for (DaftarTaut.Simpul<Matakuliah> p = graf.getSemuaMK().getKepala();
             p != null; p = p.berikut) {

            Matakuliah mk = p.data;

            // 1. kalau sudah lulus, jangan ditawarkan lagi
            if (mhs.sudahLulus(mk.getKode())) continue;

            // 2. cek semester
            boolean semesterCocok = mk.ditawarkan(semester);

            // 3. cek prasyarat
            String alasanPrasyarat = cekPrasyarat(graf, mhs, mk.getKode());

            if (semesterCocok && alasanPrasyarat == null) {
                bisaDiambil.tambah(mk);
            } else {
                StringBuilder alasan = new StringBuilder();
                if (!semesterCocok) {
                    alasan.append("tidak ditawarkan semester ").append(semester.toLowerCase());
                }
                if (alasanPrasyarat != null) {
                    if (alasan.length() > 0) alasan.append(", ");
                    alasan.append(alasanPrasyarat);
                }
                belumBisa.tambah(mk.getKode() + ": " + alasan);
            }
        }
    }

    //Cetak hasil ke stdout
    public static void cetak() {
        System.out.println("Daftar MK yang bisa diambil:");
        if (bisaDiambil.kosong()) {
            System.out.println("- (tidak ada)");
        } else {
            int no = 1;
            for (DaftarTaut.Simpul<Matakuliah> p = bisaDiambil.getKepala();
                 p != null; p = p.berikut) {
                System.out.println(no++ + ". " + p.data);
            }
        }

        System.out.println("\nDaftar MK yang belum bisa diambil semester depan:");
        if (belumBisa.kosong()) {
            System.out.println("- (tidak ada)");
        } else {
            for (DaftarTaut.Simpul<String> p = belumBisa.getKepala();
                 p != null; p = p.berikut) {
                System.out.println(p.data);
            }
        }
    }

    // ---------- helper ----------
    /**
     * Kembalikan null kalau semua prasyarat sudah lulus,
     * atau string alasan "belum lulus X, Y" kalau ada yang kurang.
     */
    private static String cekPrasyarat(GrafPrasyarat graf, DataMahasiswa mhs, String kodeMK) {
        DaftarTaut<Matakuliah> prasyarat = graf.getDaftarPrasyarat(kodeMK);
        if (prasyarat == null || prasyarat.kosong()) return null;

        StringBuilder kurang = new StringBuilder();
        for (DaftarTaut.Simpul<Matakuliah> p = prasyarat.getKepala();
             p != null; p = p.berikut) {
            if (!mhs.sudahLulus(p.data.getKode())) {
                if (kurang.length() > 0) kurang.append(", ");
                kurang.append(p.data.getKode());
            }
        }
        return (kurang.length() == 0) ? null : "belum lulus " + kurang;
    }

    // Kosongkan hasil sebelumnya supaya bisa dipakai ulang.
    private static void bersihkan() {
        bisaDiambil = new DaftarTaut<>();
        belumBisa = new DaftarTaut<>();
    }
}