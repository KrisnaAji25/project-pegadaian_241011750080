package form;

import java.io.File;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.Map;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import koneksi.Koneksi;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.view.JasperViewer;

/**
 * Form Data Entry Pegadaian Barang (CRUD, Pencarian, Reset, Report, dan Preview Bukti).
 */
public class FormGadai extends javax.swing.JInternalFrame {

    private DefaultTableModel tabModel;
    private Connection cn;

    public FormGadai() {
        initComponents();
        this.setSize(1100, 560);
        cn = Koneksi.getConnection();
        judul();
        tampilData();
    }

    public void judul() {
        Object[] judul = {
            "NO. GADAI", "NASABAH", "NAMA BARANG", "KATEGORI", "PINJAMAN", "TGL. GADAI", "STATUS", "KETERANGAN"
        };
        tabModel = new DefaultTableModel(null, judul) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabelGadai.setModel(tabModel);
    }

    private Connection ensureConnection() {
        if (cn == null) {
            cn = Koneksi.getConnection();
        }
        if (cn == null) {
            JOptionPane.showMessageDialog(this,
                    "Koneksi database tidak tersedia. Pastikan MySQL (Laragon/XAMPP) sudah aktif!",
                    "Peringatan",
                    JOptionPane.WARNING_MESSAGE);
        }
        return cn;
    }

    public void tampilData() {
        Connection conn = ensureConnection();
        if (conn == null) {
            return;
        }
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM tb_gadai ORDER BY no_gadai ASC")) {
            tabModel.setRowCount(0);
            while (rs.next()) {
                Object[] data = {
                    rs.getString("no_gadai"),
                    rs.getString("nama_nasabah"),
                    rs.getString("nama_barang"),
                    rs.getString("kategori"),
                    rs.getLong("nilai_pinjaman"),
                    rs.getString("tgl_gadai"),
                    rs.getString("status"),
                    rs.getString("keterangan")
                };
                tabModel.addRow(data);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Gagal menampilkan data pegadaian: " + e.getMessage(),
                    "Error Database",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public void resetForm() {
        noGadaiTxt.setText("");
        namaNasabahTxt.setText("");
        namaBarangTxt.setText("");
        kategoriCB.setSelectedIndex(0);
        pinjamanTxt.setText("");
        tglGadaiDC.setDate(null);
        buttonGroup1.clearSelection();
        ketTxt.setText("");
        tabelGadai.clearSelection();
        noGadaiTxt.setEditable(true);
        noGadaiTxt.requestFocus();
    }

    public void cariData(String key) {
        Connection conn = ensureConnection();
        if (conn == null) {
            return;
        }
        String sql = "SELECT * FROM tb_gadai WHERE no_gadai LIKE ? OR nama_nasabah LIKE ? OR nama_barang LIKE ? OR kategori LIKE ? ORDER BY no_gadai ASC";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            String pattern = "%" + key.trim() + "%";
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            ps.setString(4, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                tabModel.setRowCount(0);
                while (rs.next()) {
                    Object[] data = {
                        rs.getString("no_gadai"),
                        rs.getString("nama_nasabah"),
                        rs.getString("nama_barang"),
                        rs.getString("kategori"),
                        rs.getLong("nilai_pinjaman"),
                        rs.getString("tgl_gadai"),
                        rs.getString("status"),
                        rs.getString("keterangan")
                    };
                    tabModel.addRow(data);
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Pencarian data gagal: " + e.getMessage(),
                    "Error Database",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private String getSelectedStatus() {
        if (aktifRB.isSelected()) {
            return "Aktif";
        }
        if (lunasRB.isSelected()) {
            return "Lunas";
        }
        return "";
    }

    private String getFormattedDate() {
        if (tglGadaiDC.getDate() == null) {
            return "";
        }
        return new SimpleDateFormat("yyyy-MM-dd").format(tglGadaiDC.getDate());
    }

    private Long parsePinjaman() {
        String raw = pinjamanTxt.getText().trim();
        if (raw.isEmpty()) {
            return null;
        }
        try {
            long val = Long.parseLong(raw);
            if (val <= 0) {
                JOptionPane.showMessageDialog(this,
                        "Nilai Pinjaman harus lebih dari 0!",
                        "Validasi Input",
                        JOptionPane.WARNING_MESSAGE);
                pinjamanTxt.requestFocus();
                return null;
            }
            return val;
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Nilai Pinjaman harus berupa angka (tanpa titik/koma)!",
                    "Validasi Input",
                    JOptionPane.WARNING_MESSAGE);
            pinjamanTxt.requestFocus();
            return null;
        }
    }

    private void showJasperReport(String jasperPath, String jrxmlPath, Map<String, Object> params, String title) {
        Connection conn = ensureConnection();
        if (conn == null) {
            return;
        }
        try {
            File reportFile = new File(jasperPath);
            File jrxmlFile = new File(jrxmlPath);
            JasperPrint jp;
            if (reportFile.exists() && (!jrxmlFile.exists() || reportFile.lastModified() >= jrxmlFile.lastModified())) {
                jp = JasperFillManager.fillReport(reportFile.getPath(), params, conn);
            } else if (jrxmlFile.exists()) {
                JasperCompileManager.compileReportToFile(jrxmlFile.getPath(), jasperPath);
                jp = JasperFillManager.fillReport(jasperPath, params, conn);
            } else {
                JOptionPane.showMessageDialog(this,
                        "File report tidak ditemukan: " + jasperPath,
                        "Peringatan",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            JasperViewer viewer = new JasperViewer(jp, false);
            viewer.setTitle(title);
            viewer.setVisible(true);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Gagal menampilkan laporan: " + e.getMessage(),
                    "Error Report",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        buttonGroup1 = new javax.swing.ButtonGroup();
        lblJudul = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        lblNoGadai = new javax.swing.JLabel();
        lblNasabah = new javax.swing.JLabel();
        lblBarang = new javax.swing.JLabel();
        lblKategori = new javax.swing.JLabel();
        lblPinjaman = new javax.swing.JLabel();
        lblTglGadai = new javax.swing.JLabel();
        lblStatus = new javax.swing.JLabel();
        lblKet = new javax.swing.JLabel();
        noGadaiTxt = new javax.swing.JTextField();
        namaNasabahTxt = new javax.swing.JTextField();
        namaBarangTxt = new javax.swing.JTextField();
        kategoriCB = new javax.swing.JComboBox<>();
        pinjamanTxt = new javax.swing.JTextField();
        tglGadaiDC = new com.toedter.calendar.JDateChooser();
        aktifRB = new javax.swing.JRadioButton();
        lunasRB = new javax.swing.JRadioButton();
        jScrollPane2 = new javax.swing.JScrollPane();
        ketTxt = new javax.swing.JTextArea();
        btnSimpan = new javax.swing.JButton();
        btnUbah = new javax.swing.JButton();
        btnHapus = new javax.swing.JButton();
        btnReset = new javax.swing.JButton();
        lblCari = new javax.swing.JLabel();
        cariTxt = new javax.swing.JTextField();
        btnReport = new javax.swing.JButton();
        btnPreview = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tabelGadai = new javax.swing.JTable();

        setClosable(true);
        setIconifiable(true);
        setMaximizable(true);
        setResizable(true);
        setTitle("Data Pegadaian Barang");

        lblJudul.setFont(new java.awt.Font("SansSerif", 1, 14)); // NOI18N
        lblJudul.setText("DATA PEGADAIAN BARANG");

        jPanel1.setBorder(javax.swing.BorderFactory.createTitledBorder("FORM TRANSAKSI GADAI"));

        lblNoGadai.setText("No. Gadai");

        lblNasabah.setText("Nama Nasabah");

        lblBarang.setText("Nama Barang");

        lblKategori.setText("Kategori");

        lblPinjaman.setText("Nilai Pinjaman");

        lblTglGadai.setText("Tgl. Gadai");

        lblStatus.setText("Status");

        lblKet.setText("Keterangan");

        kategoriCB.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Elektronik", "Emas / Perhiasan", "Kendaraan", "Lainnya" }));

        buttonGroup1.add(aktifRB);
        aktifRB.setText("Aktif");

        buttonGroup1.add(lunasRB);
        lunasRB.setText("Lunas");

        ketTxt.setColumns(20);
        ketTxt.setRows(3);
        jScrollPane2.setViewportView(ketTxt);

        btnSimpan.setText("SIMPAN");
        btnSimpan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSimpanActionPerformed(evt);
            }
        });

        btnUbah.setText("UBAH");
        btnUbah.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnUbahActionPerformed(evt);
            }
        });

        btnHapus.setText("HAPUS");
        btnHapus.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnHapusActionPerformed(evt);
            }
        });

        btnReset.setText("RESET");
        btnReset.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnResetActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblNoGadai)
                    .addComponent(lblNasabah)
                    .addComponent(lblBarang)
                    .addComponent(lblKategori)
                    .addComponent(lblPinjaman)
                    .addComponent(lblTglGadai)
                    .addComponent(lblStatus)
                    .addComponent(lblKet))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addComponent(noGadaiTxt)
                        .addComponent(namaNasabahTxt)
                        .addComponent(namaBarangTxt)
                        .addComponent(kategoriCB, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(pinjamanTxt)
                        .addComponent(tglGadaiDC, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(jPanel1Layout.createSequentialGroup()
                            .addComponent(aktifRB)
                            .addGap(18, 18, 18)
                            .addComponent(lunasRB))
                        .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 210, Short.MAX_VALUE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(btnSimpan, javax.swing.GroupLayout.PREFERRED_SIZE, 1, Short.MAX_VALUE)
                            .addComponent(btnHapus, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(btnUbah, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(btnReset, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblNoGadai)
                    .addComponent(noGadaiTxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblNasabah)
                    .addComponent(namaNasabahTxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblBarang)
                    .addComponent(namaBarangTxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblKategori)
                    .addComponent(kategoriCB, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblPinjaman)
                    .addComponent(pinjamanTxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTglGadai)
                    .addComponent(tglGadaiDC, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblStatus)
                    .addComponent(aktifRB)
                    .addComponent(lunasRB))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblKet)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 64, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(14, 14, 14)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnSimpan)
                    .addComponent(btnUbah))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnHapus)
                    .addComponent(btnReset))
                .addContainerGap(37, Short.MAX_VALUE))
        );

        lblCari.setText("Cari :");

        cariTxt.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                cariTxtKeyReleased(evt);
            }
        });

        btnReport.setText("Report PDF");
        btnReport.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnReportActionPerformed(evt);
            }
        });

        btnPreview.setText("Preview Bukti");
        btnPreview.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPreviewActionPerformed(evt);
            }
        });

        tabelGadai.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        tabelGadai.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tabelGadaiMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tabelGadai);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblJudul)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(lblCari)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(cariTxt, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(btnReport)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(btnPreview)
                                .addGap(0, 83, Short.MAX_VALUE))
                            .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE))))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblJudul)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(lblCari)
                            .addComponent(cariTxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnReport)
                            .addComponent(btnPreview))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnSimpanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimpanActionPerformed
        Connection conn = ensureConnection();
        if (conn == null) {
            return;
        }
        if (!noGadaiTxt.isEditable()) {
            JOptionPane.showMessageDialog(this,
                    "Anda sedang dalam mode ubah data. Klik RESET terlebih dahulu untuk menambah data baru!",
                    "Informasi",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String noGadai = noGadaiTxt.getText().trim();
        String nasabah = namaNasabahTxt.getText().trim();
        String barang = namaBarangTxt.getText().trim();
        String kategori = kategoriCB.getSelectedItem().toString();
        String tgl = getFormattedDate();
        String status = getSelectedStatus();
        String ket = ketTxt.getText().trim();

        if (noGadai.isEmpty() || nasabah.isEmpty() || barang.isEmpty() || tgl.isEmpty() || status.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Harap lengkapi semua data wajib (No. Gadai, Nasabah, Barang, Pinjaman, Tgl. Gadai, dan Status)!",
                    "Validasi Input",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        Long pinjaman = parsePinjaman();
        if (pinjaman == null) {
            return;
        }

        String sql = "INSERT INTO tb_gadai (no_gadai, nama_nasabah, nama_barang, kategori, nilai_pinjaman, tgl_gadai, status, keterangan) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, noGadai);
            ps.setString(2, nasabah);
            ps.setString(3, barang);
            ps.setString(4, kategori);
            ps.setLong(5, pinjaman);
            ps.setString(6, tgl);
            ps.setString(7, status);
            ps.setString(8, ket);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Data pegadaian berhasil disimpan!");
            tampilData();
            resetForm();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Gagal menyimpan data: " + e.getMessage(),
                    "Error Database",
                    JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnSimpanActionPerformed

    private void btnUbahActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUbahActionPerformed
        Connection conn = ensureConnection();
        if (conn == null) {
            return;
        }
        String noGadai = noGadaiTxt.getText().trim();
        if (noGadai.isEmpty() || noGadaiTxt.isEditable()) {
            JOptionPane.showMessageDialog(this,
                    "Pilih data pegadaian di tabel terlebih dahulu untuk diubah!",
                    "Peringatan",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String nasabah = namaNasabahTxt.getText().trim();
        String barang = namaBarangTxt.getText().trim();
        String kategori = kategoriCB.getSelectedItem().toString();
        String tgl = getFormattedDate();
        String status = getSelectedStatus();
        String ket = ketTxt.getText().trim();

        if (nasabah.isEmpty() || barang.isEmpty() || tgl.isEmpty() || status.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Harap lengkapi semua data wajib!",
                    "Validasi Input",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        Long pinjaman = parsePinjaman();
        if (pinjaman == null) {
            return;
        }

        String sql = "UPDATE tb_gadai SET nama_nasabah = ?, nama_barang = ?, kategori = ?, "
                + "nilai_pinjaman = ?, tgl_gadai = ?, status = ?, keterangan = ? WHERE no_gadai = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nasabah);
            ps.setString(2, barang);
            ps.setString(3, kategori);
            ps.setLong(4, pinjaman);
            ps.setString(5, tgl);
            ps.setString(6, status);
            ps.setString(7, ket);
            ps.setString(8, noGadai);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Data pegadaian berhasil diperbarui!");
            tampilData();
            resetForm();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Gagal mengubah data: " + e.getMessage(),
                    "Error Database",
                    JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnUbahActionPerformed

    private void btnHapusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHapusActionPerformed
        Connection conn = ensureConnection();
        if (conn == null) {
            return;
        }
        String noGadai = noGadaiTxt.getText().trim();
        if (noGadai.isEmpty() || noGadaiTxt.isEditable()) {
            JOptionPane.showMessageDialog(this,
                    "Pilih data pegadaian di tabel terlebih dahulu untuk dihapus!",
                    "Peringatan",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(this,
                "Apakah Anda yakin ingin menghapus data gadai '" + noGadai + "'?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION);
        if (konfirmasi == JOptionPane.YES_OPTION) {
            String sql = "DELETE FROM tb_gadai WHERE no_gadai = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, noGadai);
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Data pegadaian berhasil dihapus!");
                tampilData();
                resetForm();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this,
                        "Gagal menghapus data: " + e.getMessage(),
                        "Error Database",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }//GEN-LAST:event_btnHapusActionPerformed

    private void btnResetActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnResetActionPerformed
        resetForm();
    }//GEN-LAST:event_btnResetActionPerformed

    private void tabelGadaiMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tabelGadaiMouseClicked
        int i = tabelGadai.getSelectedRow();
        if (i > -1) {
            noGadaiTxt.setText(getTableValue(i, 0));
            namaNasabahTxt.setText(getTableValue(i, 1));
            namaBarangTxt.setText(getTableValue(i, 2));
            kategoriCB.setSelectedItem(getTableValue(i, 3));
            pinjamanTxt.setText(getTableValue(i, 4));

            try {
                java.util.Date date = new SimpleDateFormat("yyyy-MM-dd").parse(getTableValue(i, 5));
                tglGadaiDC.setDate(date);
            } catch (Exception e) {
                tglGadaiDC.setDate(null);
            }

            String status = getTableValue(i, 6);
            if ("Aktif".equalsIgnoreCase(status)) {
                aktifRB.setSelected(true);
            } else if ("Lunas".equalsIgnoreCase(status)) {
                lunasRB.setSelected(true);
            } else {
                buttonGroup1.clearSelection();
            }

            ketTxt.setText(getTableValue(i, 7));
            noGadaiTxt.setEditable(false);
        }
    }//GEN-LAST:event_tabelGadaiMouseClicked

    private void cariTxtKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_cariTxtKeyReleased
        cariData(cariTxt.getText());
    }//GEN-LAST:event_cariTxtKeyReleased

    private void btnReportActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnReportActionPerformed
        showJasperReport(
                "src/report/reportGadai.jasper",
                "src/report/reportGadai.jrxml",
                null,
                "Laporan Data Pegadaian Barang"
        );
    }//GEN-LAST:event_btnReportActionPerformed

    private void btnPreviewActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPreviewActionPerformed
        int row = tabelGadai.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this,
                    "Pilih data pegadaian di tabel terlebih dahulu!",
                    "Peringatan",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        String noGadai = getTableValue(row, 0);
        Map<String, Object> params = new HashMap<>();
        params.put("p_no_gadai", noGadai);
        showJasperReport(
                "src/report/buktiGadai.jasper",
                "src/report/buktiGadai.jrxml",
                params,
                "Preview Bukti Gadai - " + noGadai
        );
    }//GEN-LAST:event_btnPreviewActionPerformed

    private String getTableValue(int row, int col) {
        Object val = tabModel.getValueAt(row, col);
        return val != null ? val.toString() : "";
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JRadioButton aktifRB;
    private javax.swing.JButton btnHapus;
    private javax.swing.JButton btnPreview;
    private javax.swing.JButton btnReport;
    private javax.swing.JButton btnReset;
    private javax.swing.JButton btnSimpan;
    private javax.swing.JButton btnUbah;
    private javax.swing.ButtonGroup buttonGroup1;
    private javax.swing.JTextField cariTxt;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JComboBox<String> kategoriCB;
    private javax.swing.JTextArea ketTxt;
    private javax.swing.JLabel lblBarang;
    private javax.swing.JLabel lblCari;
    private javax.swing.JLabel lblJudul;
    private javax.swing.JLabel lblKategori;
    private javax.swing.JLabel lblKet;
    private javax.swing.JLabel lblNasabah;
    private javax.swing.JLabel lblNoGadai;
    private javax.swing.JLabel lblPinjaman;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JLabel lblTglGadai;
    private javax.swing.JRadioButton lunasRB;
    private javax.swing.JTextField namaBarangTxt;
    private javax.swing.JTextField namaNasabahTxt;
    private javax.swing.JTextField noGadaiTxt;
    private javax.swing.JTextField pinjamanTxt;
    private javax.swing.JTable tabelGadai;
    private com.toedter.calendar.JDateChooser tglGadaiDC;
    // End of variables declaration//GEN-END:variables
}
