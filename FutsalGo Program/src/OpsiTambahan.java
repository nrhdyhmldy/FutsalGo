public class OpsiTambahan {
    public String nama;
    public int hargaSatuan;
    public int jumlah;
    public boolean perJam;

    public OpsiTambahan(String nama, int hargaSatuan, int jumlah, boolean perJam) {
        this.nama = nama;
        this.hargaSatuan = hargaSatuan;
        this.jumlah = jumlah;
        this.perJam = perJam;
    }

    public int hitungSubtotal(int durasi) {
        return perJam ? (hargaSatuan * durasi) : (hargaSatuan * jumlah);
    }
}