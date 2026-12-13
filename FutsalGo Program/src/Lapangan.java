public abstract class Lapangan {
    public String kode;
    public String nama;
    public int tarifDasar;

    public Lapangan(String kode, String nama, int tarifDasar) {
        this.kode = kode;
        this.nama = nama;
        this.tarifDasar = tarifDasar;
    }

    public abstract int hitungTarif(int durasi, int jamMulai);

    @Override
    public String toString() {
        return nama + " (Rp" + tarifDasar + "/jam)";
    }
}