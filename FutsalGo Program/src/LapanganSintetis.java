public class LapanganSintetis extends Lapangan {
    public LapanganSintetis() {
        super("SNT", "Lapangan B (Sintetis)", 100000);
    }

    @Override
    public int hitungTarif(int durasi, int jamMulai) {
        int total = 0;
        for (int i = 0; i < durasi; i++) {
            int jam = jamMulai + i;
            total += (jam >= 18) ? tarifDasar + 15000 : tarifDasar;
        }
        return total;
    }
}