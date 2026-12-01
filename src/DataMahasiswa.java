/**
 * Dibuat oleh: nadya
 */

public class DataMahasiswa {

    private final String nama;
    private final DaftarTaut<String> kodeLulus = new DaftarTaut<>();
    private String semesterBerikutnya;

    public DataMahasiswa(String nama) {
        this.nama = nama;
        this.semesterBerikutnya = null;
    }

    public boolean tambahLulus(String kode) {
        if (kode == null) return false;
        String k = kode.trim().toUpperCase();
        if (k.isEmpty()) return false;
        if (sudahLulus(k)) return false;
        kodeLulus.tambah(k);
        return true;
    }

    public boolean sudahLulus(String kode) {
        if (kode == null) return false;
        String k = kode.trim();
        for (DaftarTaut.Simpul<String> p = kodeLulus.getKepala(); p != null; p = p.berikut) {
            if (p.data.equalsIgnoreCase(k)) return true;
        }
        return false;
    }

    public DaftarTaut<String> getDaftarLulus() {
        return kodeLulus;
    }

    public int jumlahLulus() {
        return kodeLulus.ukuran();
    }

    public boolean setSemesterBerikutnya(String semester) {
        if (semester == null) return false;
        String s = semester.trim();
        if (s.equalsIgnoreCase("ganjil")) {
            semesterBerikutnya = "Ganjil";
            return true;
        }
        if (s.equalsIgnoreCase("genap")) {
            semesterBerikutnya = "Genap";
            return true;
        }
        return false;
    }

    public String getSemesterBerikutnya() {
        return semesterBerikutnya;
    }

    public String getNama() {
        return nama;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(nama).append(" | semester berikutnya: ")
          .append(semesterBerikutnya == null ? "-" : semesterBerikutnya)
          .append(" | lulus (").append(kodeLulus.ukuran()).append("): ");
        for (DaftarTaut.Simpul<String> p = kodeLulus.getKepala(); p != null; p = p.berikut) {
            sb.append(p.data);
            if (p.berikut != null) sb.append(", ");
        }
        return sb.toString();
    }
}