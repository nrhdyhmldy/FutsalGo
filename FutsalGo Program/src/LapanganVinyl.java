public class LapanganVinyl extends Lapangan {
    public LapanganVinyl() {
        super("VNL", "Lapangan A (Vinyl)", 120000);
    }

    @Override
    public int hitungTarif(int durasi, int jamMulai) {
        int total = 0;
        for (int i = 0; i < durasi; i++) {
            int jam = jamMulai + i;
            total += (jam >= 18) ? tarifDasar + 20000 : tarifDasar;
        }
        return total;
    }
}