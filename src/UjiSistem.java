import java.io.IOException;

public class UjiSistem {

    private static int gagal = 0;

    private static void cek(String nama, boolean kondisi) {
        System.out.println((kondisi ? "OK    " : "GAGAL ") + nama);
        if (!kondisi) gagal++;
    }

    private static boolean adaDiBisaDiambil(String kode) {
        for (DaftarTaut.Simpul<Matakuliah> p = Rekomendasi.getBisaDiambil().getKepala();
             p != null; p = p.berikut) {
            if (p.data.getKode().equalsIgnoreCase(kode)) return true;
        }
        return false;
    }

    private static boolean adaAlasanBelumBisa(String kode, String potonganAlasan) {
        for (DaftarTaut.Simpul<String> p = Rekomendasi.getBelumBisa().getKepala();
             p != null; p = p.berikut) {
            if (p.data.startsWith(kode + ":") && p.data.contains(potonganAlasan)) {
                return true;
            }
        }
        return false;
    }

    public static void main(String[] args) throws IOException {
        GrafPrasyarat graf = new GrafPrasyarat();
        int jmlMK = PembacaFile.bacaMatakuliah("data/matakuliah.csv", graf);
        int jmlPra = PembacaFile.bacaPrasyarat("data/prasyarat.csv", graf);

        cek("Jumlah MK terbaca = 37", jmlMK == 37 && graf.jumlahMK() == 37);
        cek("Jumlah relasi prasyarat = 19", jmlPra == 19);

        DataMahasiswa mhs1 = PembacaFile.bacaMahasiswa("data/mhs_01.txt", graf);
        cek("mhs_01 semester = Ganjil", "Ganjil".equals(mhs1.getSemesterBerikutnya()));
        cek("mhs_01 jumlah lulus = 28", mhs1.jumlahLulus() == 28);
        Rekomendasi.hitung(graf, mhs1);
        cek("mhs_01 bisa ambil PAPB, JN, KG, JST, SI, MPPI, BIND, PKL, SKR (9 MK)",
                Rekomendasi.getBisaDiambil().ukuran() == 9
                && adaDiBisaDiambil("PAPB")
                && adaDiBisaDiambil("PKL")
                && adaDiBisaDiambil("SKR"));
        cek("mhs_01 tidak ada MK yang belum bisa diambil", Rekomendasi.getBelumBisa().kosong());

        DataMahasiswa mhs2 = PembacaFile.bacaMahasiswa("data/mhs_02.txt", graf);
        cek("mhs_02 semester = Ganjil", "Ganjil".equals(mhs2.getSemesterBerikutnya()));
        cek("mhs_02 jumlah lulus = 20", mhs2.jumlahLulus() == 20);
        Rekomendasi.hitung(graf, mhs2);
        cek("mhs_02 bisa ambil PAPB (prasyarat APS lulus)", adaDiBisaDiambil("PAPB"));
        cek("mhs_02 bisa ambil SKR (Keduanya, tanpa prasyarat)", adaDiBisaDiambil("SKR"));
        cek("mhs_02 belum bisa ambil JN (belum lulus JK)", adaAlasanBelumBisa("JN", "belum lulus JK"));
        cek("mhs_02 belum bisa ambil KG (belum lulus IMK)", adaAlasanBelumBisa("KG", "belum lulus IMK"));
        cek("mhs_02 belum bisa ambil JST (belum lulus KALJ)", adaAlasanBelumBisa("JST", "belum lulus KALJ"));
        cek("mhs_02 belum bisa ambil SO (tidak ditawarkan ganjil)", adaAlasanBelumBisa("SO", "tidak ditawarkan semester ganjil"));

        DataMahasiswa mhs3 = PembacaFile.bacaMahasiswa("data/mhs_03.txt", graf);
        cek("mhs_03 semester = Genap", "Genap".equals(mhs3.getSemesterBerikutnya()));
        cek("mhs_03 jumlah lulus = 7", mhs3.jumlahLulus() == 7);
        Rekomendasi.hitung(graf, mhs3);
        cek("mhs_03 bisa ambil SO, AL, PLAN, BD, CAP, SKR",
                adaDiBisaDiambil("SO") && adaDiBisaDiambil("AL") && adaDiBisaDiambil("PLAN")
                && adaDiBisaDiambil("BD") && adaDiBisaDiambil("CAP") && adaDiBisaDiambil("SKR"));
        cek("mhs_03 belum bisa ambil PAW (belum lulus IMK)", adaAlasanBelumBisa("PAW", "belum lulus IMK"));
        cek("mhs_03 belum bisa ambil DAA (belum lulus ASD)", adaAlasanBelumBisa("DAA", "belum lulus ASD"));
        cek("mhs_03 belum bisa ambil KI (belum lulus JK)", adaAlasanBelumBisa("KI", "belum lulus JK"));
        cek("mhs_03 belum bisa ambil KALJ (belum lulus KA)", adaAlasanBelumBisa("KALJ", "belum lulus KA"));

        cek("Tidak ada peringatan PembacaFile", PembacaFile.getPeringatan().kosong());

        System.out.println(gagal == 0 ? "\nSEMUA PENGUJIAN LULUS" : "\n" + gagal + " PENGUJIAN GAGAL");
    }
}
