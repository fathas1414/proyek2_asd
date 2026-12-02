import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;

/**
 * Dibuat oleh: nadya
 */

public class PembacaFile {

    private static final DaftarTaut<String> peringatan = new DaftarTaut<>();

    public static DaftarTaut<String> getPeringatan() {
        return peringatan;
    }

    public static int bacaMatakuliah(String path, GrafPrasyarat graf) throws IOException {
        int berhasil = 0;
        BufferedReader br = buka(path);
        try {
            String baris;
            int noBaris = 0;
            while ((baris = br.readLine()) != null) {
                noBaris++;
                baris = bersihkan(baris, noBaris);
                if (baris == null) continue;

                String[] kol = pecahKolom(baris);
                if (kol.length < 5) {
                    catat(path, noBaris, "kolom kurang dari 5, dilewati");
                    continue;
                }
                if (!angka(kol[2]) || !angka(kol[3])) {
                    if (noBaris == 1) continue;
                    catat(path, noBaris, "sks/semester bukan angka, dilewati");
                    continue;
                }
                int sks = Integer.parseInt(kol[2]);
                int semester = Integer.parseInt(kol[3]);
                String tipe = normalisasiTipe(kol[4]);

                Matakuliah mk = new Matakuliah(kol[0], kol[1], sks, semester, tipe);
                if (graf.tambahMK(mk)) {
                    berhasil++;
                } else {
                    catat(path, noBaris, "kode " + mk.getKode() + " sudah ada, dilewati");
                }
            }
        } finally {
            br.close();
        }
        return berhasil;
    }

    public static int bacaPrasyarat(String path, GrafPrasyarat graf) throws IOException {
        int berhasil = 0;
        BufferedReader br = buka(path);
        try {
            String baris;
            int noBaris = 0;
            while ((baris = br.readLine()) != null) {
                noBaris++;
                baris = bersihkan(baris, noBaris);
                if (baris == null) continue;

                String[] kol = pecahKolom(baris);
                if (kol.length < 2) {
                    catat(path, noBaris, "kolom kurang dari 2, dilewati");
                    continue;
                }
                String pra = kol[0];
                String mk = kol[1];

                if (noBaris == 1 && graf.getMK(pra) == null && graf.getMK(mk) == null) continue;

                if (graf.getMK(pra) == null) {
                    catat(path, noBaris, "kode prasyarat '" + pra + "' tidak dikenal");
                    continue;
                }
                if (graf.getMK(mk) == null) {
                    catat(path, noBaris, "kode MK '" + mk + "' tidak dikenal");
                    continue;
                }
                if (graf.tambahPrasyarat(pra, mk)) {
                    berhasil++;
                } else {
                    catat(path, noBaris, "sisi " + pra + " -> " + mk + " sudah ada, dilewati");
                }
            }
        } finally {
            br.close();
        }
        return berhasil;
    }

    public static DataMahasiswa bacaMahasiswa(String path, GrafPrasyarat graf) throws IOException {
        DataMahasiswa mhs = new DataMahasiswa(namaTanpaEkstensi(path));
        BufferedReader br = buka(path);
        try {
            String baris;
            int noBaris = 0;
            while ((baris = br.readLine()) != null) {
                noBaris++;
                baris = bersihkan(baris, noBaris);
                if (baris == null) continue;

                String semester = cariSemester(baris);
                if (semester != null) {
                    mhs.setSemesterBerikutnya(semester);
                    if (!baris.contains(",") && !baris.contains(";")) continue;
                }

                int titikDua = baris.indexOf(':');
                int samaDengan = baris.indexOf('=');
                int pemisahLabel = (titikDua >= 0) ? titikDua : samaDengan;
                if (pemisahLabel >= 0) baris = baris.substring(pemisahLabel + 1).trim();

                String[] token = pecahKolom(baris);
                for (int i = 0; i < token.length; i++) {
                    String t = token[i].trim();
                    if (t.isEmpty()) continue;
                    if (cariSemester(t) != null) continue;

                    t = buangNomor(t);
                    if (t.isEmpty()) continue;

                    if (!masukkanLulus(t, graf, mhs)) {
                        String[] bagian = t.split("\\s+");
                        if (bagian.length > 1) {
                            for (int j = 0; j < bagian.length; j++) {
                                if (!masukkanLulus(bagian[j], graf, mhs)) {
                                    catat(path, noBaris, "MK '" + bagian[j] + "' tidak dikenal");
                                }
                            }
                        } else {
                            catat(path, noBaris, "MK '" + t + "' tidak dikenal");
                        }
                    }
                }
            }
        } finally {
            br.close();
        }

        if (mhs.getSemesterBerikutnya() == null) {
            catat(path, 0, "semester berikutnya (ganjil/genap) tidak ditemukan di file");
        }
        return mhs;
    }

    private static boolean masukkanLulus(String teks, GrafPrasyarat graf, DataMahasiswa mhs) {
        Matakuliah mk = graf.getMK(teks);
        if (mk == null) mk = cariBerdasarkanNama(teks, graf);
        if (mk == null) return false;
        mhs.tambahLulus(mk.getKode());
        return true;
    }

    private static Matakuliah cariBerdasarkanNama(String nama, GrafPrasyarat graf) {
        String n = nama.trim();
        for (DaftarTaut.Simpul<Matakuliah> p = graf.getSemuaMK().getKepala(); p != null; p = p.berikut) {
            if (p.data.getNama().equalsIgnoreCase(n)) return p.data;
        }
        return null;
    }

    private static String cariSemester(String teks) {
        String t = teks.trim().toLowerCase();
        boolean ada = t.contains("ganjil");
        boolean adaGenap = t.contains("genap");
        if (ada && !adaGenap) return "Ganjil";
        if (adaGenap && !ada) return "Genap";
        return null;
    }

    private static String normalisasiTipe(String tipe) {
        String t = tipe.trim().toLowerCase();
        boolean ganjil = t.contains("ganjil");
        boolean genap = t.contains("genap");
        if ((ganjil && genap) || t.contains("keduanya") || t.contains("both")) return "Keduanya";
        if (ganjil) return "Ganjil";
        if (genap) return "Genap";
        return tipe.trim();
    }

    private static String buangNomor(String t) {
        int i = 0;
        while (i < t.length() && Character.isDigit(t.charAt(i))) i++;
        if (i > 0 && i < t.length() && (t.charAt(i) == '.' || t.charAt(i) == ')')) {
            return t.substring(i + 1).trim();
        }
        return t;
    }

    private static String[] pecahKolom(String baris) {
        String[] hasil;
        if (baris.indexOf(';') >= 0)       hasil = baris.split(";", -1);
        else if (baris.indexOf(',') >= 0)  hasil = baris.split(",", -1);
        else if (baris.indexOf('\t') >= 0) hasil = baris.split("\t", -1);
        else                               hasil = new String[] { baris };
        for (int i = 0; i < hasil.length; i++) {
            hasil[i] = hasil[i].trim();
            if (hasil[i].length() >= 2 && hasil[i].startsWith("\"") && hasil[i].endsWith("\"")) {
                hasil[i] = hasil[i].substring(1, hasil[i].length() - 1).trim();
            }
        }
        return hasil;
    }

    private static String bersihkan(String baris, int noBaris) {
        if (noBaris == 1 && baris.length() > 0 && baris.charAt(0) == '\uFEFF') {
            baris = baris.substring(1);
        }
        baris = baris.trim();
        if (baris.isEmpty() || baris.startsWith("#")) return null;
        return baris;
    }

    private static boolean angka(String s) {
        if (s == null || s.isEmpty()) return false;
        for (int i = 0; i < s.length(); i++) {
            if (!Character.isDigit(s.charAt(i))) return false;
        }
        return true;
    }

    private static BufferedReader buka(String path) throws IOException {
        return new BufferedReader(new InputStreamReader(new FileInputStream(path), "UTF-8"));
    }

    private static String namaTanpaEkstensi(String path) {
        String nama = new File(path).getName();
        int titik = nama.lastIndexOf('.');
        return titik > 0 ? nama.substring(0, titik) : nama;
    }

    private static void catat(String path, int noBaris, String pesan) {
        String file = new File(path).getName();
        peringatan.tambah(file + (noBaris > 0 ? " baris " + noBaris : "") + ": " + pesan);
    }
}