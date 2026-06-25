/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.stbhinneka.gudangkeluar;

import java.sql.*;
import java.time.LocalDate;
import java.util.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class FormGudangKeluar extends javax.swing.JFrame {
    private String usernameLogin;
    private DefaultTableModel tableModel;
    private Map<String, Integer> mapBarang   = new LinkedHashMap<>();
    private Map<String, Integer> mapSupplier = new LinkedHashMap<>();

    public FormGudangKeluar(String username) {
        initComponents();
        this.usernameLogin = username;
        setLocationRelativeTo(null);
        setTitle("Input Gudang Keluar - Sistem Manajemen Gudang");

        setupTable();
        setupKomboSatuan();
        loadDataTabel();

        txtTanggal.setText(LocalDate.now().toString());
        lblUser.setText("Login sebagai: " + username);
    }

    // =================== SETUP TABEL ========================
    private void setupTable() {
        tableModel = new DefaultTableModel(
            new String[]{"ID", "Tanggal", "Supplier", "SKU",
                         "Nama Barang", "Qty", "Keterangan"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        tblData.setModel(tableModel);
        tblData.setRowHeight(22);
        tblData.getTableHeader().setReorderingAllowed(false);
        tblData.getColumnModel().getColumn(0).setPreferredWidth(40);
        tblData.getColumnModel().getColumn(1).setPreferredWidth(90);
        tblData.getColumnModel().getColumn(2).setPreferredWidth(120);
        tblData.getColumnModel().getColumn(3).setPreferredWidth(70);
        tblData.getColumnModel().getColumn(4).setPreferredWidth(150);
        tblData.getColumnModel().getColumn(5).setPreferredWidth(50);
        tblData.getColumnModel().getColumn(6).setPreferredWidth(150);
    }

    // =================== SETUP COMBO SATUAN ================
    private void setupKomboSatuan() {
        cmbSatuan.removeAllItems();
        String[] satuan = {"Pcs", "Box", "Kg", "Gram", "Liter",
                           "Ml", "Lusin", "Roll", "Lembar", "Set"};
        for (String s : satuan) {
            cmbSatuan.addItem(s);
        }
    }

    // =================== LOAD COMBO BARANG =================
    private void loadComboBarang() {
        // ── [PERBAIKAN 2] Koneksi → huruf besar K ──────────────
        Connection conn = koneksi.getKoneksi();
        if (conn != null) {
            try {
                String sql = "SELECT id_barang, nama_barang, sku FROM barang ORDER BY nama_barang";
                Statement st = conn.createStatement();
                ResultSet rs = st.executeQuery(sql);
                while (rs.next()) {
                    String label = rs.getString("nama_barang")
                                 + " [" + rs.getString("sku") + "]";
                    mapBarang.put(label, rs.getInt("id_barang"));
                    // Barang ditampilkan di txtNamaBarang & txtKodeBarang manual oleh user
                    // (karena form ini sudah pakai JTextField, bukan ComboBox untuk barang)
                }
                rs.close(); st.close(); conn.close();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this,
                    "Gagal load barang: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // =================== LOAD DATA KE TABEL ================
    private void loadDataTabel() {
        tableModel.setRowCount(0);
        // ── [PERBAIKAN 2] Koneksi → huruf besar K ──────────────
        // ── [PERBAIKAN 5] Query ke tabel yang benar di DB Anda ─
        Connection conn = koneksi.getKoneksi();
        if (conn != null) {
            try {
                String sql =
                    "SELECT tk.id_transaksi, tk.tanggal, " +
                    "       s.nama_supplier, b.sku, b.nama_barang, " +
                    "       tk.qty, tk.keterangan " +
                    "FROM transaksi_keluar tk " +
                    "LEFT JOIN supplier s ON tk.id_supplier = s.id_supplier " +
                    "LEFT JOIN barang   b ON tk.id_barang   = b.id_barang " +
                    "ORDER BY tk.id_transaksi DESC";
                Statement st = conn.createStatement();
                ResultSet rs = st.executeQuery(sql);
                while (rs.next()) {
                    tableModel.addRow(new Object[]{
                        rs.getInt("id_transaksi"),
                        rs.getString("tanggal"),
                        rs.getString("nama_supplier"),
                        rs.getString("sku"),
                        rs.getString("nama_barang"),
                        rs.getInt("qty"),
                        rs.getString("keterangan")
                    });
                }
                rs.close(); st.close(); conn.close();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this,
                    "Error memuat data: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // =================== SIMPAN DATA =======================
    private void simpanData() {

    String tanggal    = txtTanggal.getText().trim();
    String kode       = txtKodeBarang.getText().trim();
    String nama       = txtNamaBarang.getText().trim();
    String jumlahStr  = txtJumlah.getText().trim();
    String tujuan     = txtTujuan.getText().trim();
    String keterangan = txtKeterangan.getText().trim();

    // ================= VALIDASI =================
    if (tanggal.isEmpty() || kode.isEmpty()
            || nama.isEmpty() || jumlahStr.isEmpty()) {

        JOptionPane.showMessageDialog(this,
                "Tanggal, Kode Barang, Nama Barang dan Jumlah wajib diisi!",
                "Validasi",
                JOptionPane.WARNING_MESSAGE);
        return;
    }

    int jumlah;

    try {
        jumlah = Integer.parseInt(jumlahStr);

        if (jumlah <= 0) {
            JOptionPane.showMessageDialog(this,
                    "Jumlah harus lebih dari 0!",
                    "Validasi",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

    } catch (NumberFormatException e) {

        JOptionPane.showMessageDialog(this,
                "Jumlah harus berupa angka!",
                "Validasi",
                JOptionPane.WARNING_MESSAGE);
        return;
    }

    Connection conn = null;

    try {

        conn = koneksi.getKoneksi();

        if (conn == null) {
            JOptionPane.showMessageDialog(this,
                    "Koneksi database gagal!",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // ================= TRANSACTION =================
        conn.setAutoCommit(false);

        // =================================================
        // 1. CEK BARANG BERDASARKAN SKU
        // =================================================
        int idBarang = -1;
        int stokSaatIni = 0;

        String sqlBarang =
                "SELECT id_barang, nama_barang, stok "
                + "FROM barang "
                + "WHERE sku = ?";

        PreparedStatement psBarang =
                conn.prepareStatement(sqlBarang);

        psBarang.setString(1, kode);

        ResultSet rsBarang =
                psBarang.executeQuery();

        if (rsBarang.next()) {

            idBarang = rsBarang.getInt("id_barang");
            stokSaatIni = rsBarang.getInt("stok");

        } else {

            JOptionPane.showMessageDialog(this,
                    "Kode SKU '" + kode + "' tidak ditemukan!",
                    "Validasi",
                    JOptionPane.WARNING_MESSAGE);

            conn.rollback();

            rsBarang.close();
            psBarang.close();

            return;
        }

        rsBarang.close();
        psBarang.close();

        // =================================================
        // 2. CEK STOK
        // =================================================
        if (jumlah > stokSaatIni) {

            JOptionPane.showMessageDialog(this,
                    "Stok tidak mencukupi!\n\n"
                    + "Stok tersedia : " + stokSaatIni
                    + "\nJumlah keluar : " + jumlah,
                    "Validasi",
                    JOptionPane.WARNING_MESSAGE);

            conn.rollback();
            return;
        }

        // =================================================
        // 3. CARI SUPPLIER
        // =================================================
        Integer idSupplier = null;

        if (!tujuan.isEmpty()) {

            String sqlSupplier =
                    "SELECT id_supplier "
                    + "FROM supplier "
                    + "WHERE nama_supplier = ?";

            PreparedStatement psSupplier =
                    conn.prepareStatement(sqlSupplier);

            psSupplier.setString(1, tujuan);

            ResultSet rsSupplier =
                    psSupplier.executeQuery();

            if (rsSupplier.next()) {
                idSupplier =
                        rsSupplier.getInt("id_supplier");
            }

            rsSupplier.close();
            psSupplier.close();
        }

        // =================================================
        // 4. INSERT TRANSAKSI KELUAR
        // =================================================
        String sqlInsert =
                "INSERT INTO transaksi_keluar "
                + "(tanggal,id_supplier,id_barang,qty,keterangan) "
                + "VALUES (?,?,?,?,?)";

        PreparedStatement psInsert =
                conn.prepareStatement(sqlInsert);

        psInsert.setString(1, tanggal);

        if (idSupplier == null) {
            psInsert.setNull(2, java.sql.Types.INTEGER);
        } else {
            psInsert.setInt(2, idSupplier);
        }

        psInsert.setInt(3, idBarang);
        psInsert.setInt(4, jumlah);
        psInsert.setString(5, keterangan);

        int hasilInsert =
                psInsert.executeUpdate();

        psInsert.close();

        if (hasilInsert <= 0) {

            conn.rollback();

            JOptionPane.showMessageDialog(this,
                    "Gagal menyimpan transaksi!",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);

            return;
        }

        // =================================================
        // 5. UPDATE STOK BARANG
        // =================================================
        String sqlUpdateStok =
                "UPDATE barang "
                + "SET stok = stok - ? "
                + "WHERE id_barang = ?";

        PreparedStatement psUpdate =
                conn.prepareStatement(sqlUpdateStok);

        psUpdate.setInt(1, jumlah);
        psUpdate.setInt(2, idBarang);

        psUpdate.executeUpdate();

        psUpdate.close();

        // =================================================
        // 6. COMMIT
        // =================================================
        conn.commit();

        JOptionPane.showMessageDialog(this,
                "Transaksi berhasil disimpan!\n"
                + "Stok berhasil dikurangi sebanyak "
                + jumlah,
                "Sukses",
                JOptionPane.INFORMATION_MESSAGE);

        bersihkanForm();
        loadDataTabel();

    } catch (Exception e) {

        try {
            if (conn != null) {
                conn.rollback();
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }

        JOptionPane.showMessageDialog(this,
                "Error : " + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE);

        e.printStackTrace();

    } finally {

        try {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

    }
}

    // =================== BERSIHKAN FORM ====================
    private void bersihkanForm() {
        txtTanggal.setText(LocalDate.now().toString());
        txtKodeBarang.setText("");
        txtNamaBarang.setText("");
        txtJumlah.setText("");
        cmbSatuan.setSelectedIndex(0);
        txtTujuan.setText("");
        txtKeterangan.setText("");
        txtKodeBarang.requestFocus();
    }
    

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblUser = new javax.swing.JLabel();
        txtTanggal = new javax.swing.JTextField();
        txtKodeBarang = new javax.swing.JTextField();
        txtNamaBarang = new javax.swing.JTextField();
        txtJumlah = new javax.swing.JTextField();
        cmbSatuan = new javax.swing.JComboBox<>();
        txtTujuan = new javax.swing.JTextField();
        jScrollPane1 = new javax.swing.JScrollPane();
        txtKeterangan = new javax.swing.JTextArea();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblData = new javax.swing.JTable();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        lblUser.setText("User");

        txtTanggal.addActionListener(this::txtTanggalActionPerformed);

        txtKodeBarang.addActionListener(this::txtKodeBarangActionPerformed);

        txtNamaBarang.addActionListener(this::txtNamaBarangActionPerformed);

        txtJumlah.addActionListener(this::txtJumlahActionPerformed);

        cmbSatuan.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "pcs", "box", "kg", "liter" }));

        txtKeterangan.setColumns(20);
        txtKeterangan.setRows(5);
        jScrollPane1.setViewportView(txtKeterangan);

        jButton1.setText("Simpan");
        jButton1.addActionListener(this::jButton1ActionPerformed);

        jButton2.setText("Reset");
        jButton2.addActionListener(this::jButton2ActionPerformed);

        tblData.setBorder(javax.swing.BorderFactory.createCompoundBorder());
        tblData.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null}
            },
            new String [] {
                "Tanggal", "Kode Barang", "Nama Barang", "Jumlah Keluar", "Satuan", "Tujuan", "Keterangan", "Sisa Stok"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Object.class, java.lang.Integer.class, java.lang.String.class, java.lang.Integer.class, java.lang.String.class, java.lang.String.class, java.lang.Long.class, java.lang.Integer.class
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }
        });
        jScrollPane2.setViewportView(tblData);

        jLabel1.setText("Tanggal");

        jLabel2.setText("Kode Barang");

        jLabel3.setText("Nama Barang");

        jLabel4.setText("Jumlah Keluar");

        jLabel5.setText("Satuan");

        jLabel6.setText("Tujuan");

        jLabel7.setText("Keterangan");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jLabel1)
                            .addComponent(jLabel2)
                            .addComponent(jLabel3)
                            .addComponent(jLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(45, 45, 45))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel7, javax.swing.GroupLayout.DEFAULT_SIZE, 129, Short.MAX_VALUE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)))
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jButton1)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jButton2))
                    .addComponent(txtKodeBarang)
                    .addComponent(txtTanggal)
                    .addComponent(txtNamaBarang)
                    .addComponent(lblUser, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtJumlah)
                    .addComponent(cmbSatuan, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtTujuan)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 362, Short.MAX_VALUE))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 638, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(38, 38, 38))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblUser)
                        .addGap(18, 18, 18)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(txtTanggal, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel1))
                        .addGap(18, 18, 18)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(txtKodeBarang, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel2))
                        .addGap(18, 18, 18)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(txtNamaBarang, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel3))
                        .addGap(18, 18, 18)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(txtJumlah, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel4))
                        .addGap(18, 18, 18)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(cmbSatuan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel5))
                        .addGap(18, 18, 18)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(txtTujuan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel6))
                        .addGap(18, 18, 18)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel7))
                        .addGap(18, 18, 18)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jButton2)
                            .addComponent(jButton1))))
                .addContainerGap(25, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtTanggalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtTanggalActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtTanggalActionPerformed

    private void txtKodeBarangActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtKodeBarangActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtKodeBarangActionPerformed

    private void txtNamaBarangActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtNamaBarangActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtNamaBarangActionPerformed

    private void txtJumlahActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtJumlahActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtJumlahActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        simpanData();
    }//GEN-LAST:event_jButton1ActionPerformed

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        bersihkanForm();
    }//GEN-LAST:event_jButton2ActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {         

        java.awt.EventQueue.invokeLater(
            () -> new FormGudangKeluar("test").setVisible(true)
        );
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JComboBox<String> cmbSatuan;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JLabel lblUser;
    private javax.swing.JTable tblData;
    private javax.swing.JTextField txtJumlah;
    private javax.swing.JTextArea txtKeterangan;
    private javax.swing.JTextField txtKodeBarang;
    private javax.swing.JTextField txtNamaBarang;
    private javax.swing.JTextField txtTanggal;
    private javax.swing.JTextField txtTujuan;
    // End of variables declaration//GEN-END:variables
}
