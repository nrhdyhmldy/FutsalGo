import java.util.ArrayList;
import java.util.List;

public class Booking {
    public String namaPenyewa;
    public String noHp;
    public Lapangan lapangan;
    public String tanggal;
    public int jamMulai;
    public int durasi;
    public List<OpsiTambahan> opsiTambahan = new ArrayList<>();
    public Diskonable diskon;

    public int hitungTotal() {
        int subtotal = lapangan.hitungTarif(durasi, jamMulai);
        for (OpsiTambahan opsi : opsiTambahan) {
            subtotal += opsi.hitungSubtotal(durasi);
        }
        if (diskon != null) {
            subtotal -= diskon.hitungDiskon(subtotal);
        }
        return subtotal;
    }
}