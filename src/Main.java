import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

public class Main {

    private static final String DEFAULT_MATAKULIAH = "data/matakuliah.csv";
    private static final String DEFAULT_PRASYARAT  = "data/prasyarat.csv";
    private static final String DEFAULT_MAHASISWA  = "data/mhs_01.txt";

    public static void main(String[] args) {
        String pathMK;
        String pathPrasyarat;
        String pathMahasiswa;

        if (args.length >= 3) {
            pathMK = args[0];
            pathPrasyarat = args[1];
            pathMahasiswa = args[2];
        } else {
            BufferedReader input = new BufferedReader(new InputStreamReader(System.in));
            try {
                System.out.println("=== Sistem Rekomendasi Pengambilan Mata Kuliah ===");
                pathMK = bacaPath(input, "Path file matakuliah.csv", DEFAULT_MATAKULIAH);
                pathPrasyarat = bacaPath(input, "Path file prasyarat.csv", DEFAULT_PRASYARAT);
                pathMahasiswa = bacaPath(input, "Path file mhs_xx.txt", DEFAULT_MAHASISWA);
                System.out.println();
            } catch (IOException e) {
                System.err.println("Gagal membaca input: " + e.getMessage());
                return;
            }
        }

        jalankan(pathMK, pathPrasyarat, pathMahasiswa);
    }

    public static void jalankan(String pathMK, String pathPrasyarat, String pathMahasiswa) {
        GrafPrasyarat graf = new GrafPrasyarat();

        try {
            PembacaFile.bacaMatakuliah(pathMK, graf);
            PembacaFile.bacaPrasyarat(pathPrasyarat, graf);
            DataMahasiswa mhs = PembacaFile.bacaMahasiswa(pathMahasiswa, graf);

            if (!PembacaFile.getPeringatan().kosong()) {
                System.out.println("[Peringatan]");
                for (DaftarTaut.Simpul<String> p = PembacaFile.getPeringatan().getKepala();
                     p != null; p = p.berikut) {
                    System.out.println("- " + p.data);
                }
                System.out.println();
            }

            Rekomendasi.hitung(graf, mhs);
            Rekomendasi.cetak();

        } catch (IOException e) {
            System.err.println("Gagal membaca file: " + e.getMessage());
        }
    }

    private static String bacaPath(BufferedReader input, String label, String defaultPath)
            throws IOException {
        System.out.print(label + " [" + defaultPath + "]: ");
        String line = input.readLine();
        if (line == null || line.trim().isEmpty()) {
            return defaultPath;
        }
        return line.trim();
    }
}
