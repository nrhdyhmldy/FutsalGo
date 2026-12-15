import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
public class HalamanRiwayatTransaksi extends JPanel{
    private JTable tbTable;
    private DefaultTableModel model;
    private JLabel lblStatus;
    private JButton btnMuat;
    private int nomorPemuatan = 0;

    public HalamanRiwayatTransaksi(){
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        String[] kolom = {"ID", "Jadwal Main", "Nama Bookingan", "Lapangan", "Rincian", "Total Harga"};
        model = new DefaultTableModel(kolom, 0){
            @Override
            public boolean isCellEditable(int row, int column){
                return false;
            }

        };

        tbTable = new JTable(model);
        tbTable.setRowHeight(24);
        tbTable.getTableHeader().setReorderingAllowed(false);

        int[] lebar = {40, 200, 130, 140, 220, 100};

        for (int i = 0; i < lebar.length; i++){
            tbTable.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);
        }

        lblStatus = new JLabel("Memuat riwayat...");
        btnMuat = new JButton("Muat Ulang");

        JPanel panelBawah = new JPanel(new BorderLayout());
        panelBawah.add(lblStatus, BorderLayout.WEST);
        panelBawah.add(btnMuat, BorderLayout.EAST);

        add(new JScrollPane(tbTable), BorderLayout.CENTER);
        add(panelBawah, BorderLayout.SOUTH);

        btnMuat.addActionListener(e -> muatRiwayat());

        muatRiwayat();
    }

    public void muatRiwayat(){
        nomorPemuatan++;

        model.setRowCount(0);
        btnMuat.setEnabled(false);
        lblStatus.setText("Memuat riwayat dari database...");
        lblStatus.setToolTipText(null);

        new MuatRiwayatThread(this, nomorPemuatan).start();
    }

    public void tampilkanRiwayat(int nomor, List<Object[]> data, String pesanError){
        if(nomor != nomorPemuatan) return;

        btnMuat.setEnabled(true);
        model.setRowCount(0);
        if (data == null){
            lblStatus.setText("Gagal memuat riwayat.");

            lblStatus.setToolTipText(pesanError);
            return;
        }

        for (Object[] baris : data){
            model.addRow(baris);
        }

        if (data.isEmpty()){
            lblStatus.setText("Belum ada transaksi.");
        }else{
            lblStatus.setText("Menampilkan " + data.size() + " transaksi.");
        }
    }
}
