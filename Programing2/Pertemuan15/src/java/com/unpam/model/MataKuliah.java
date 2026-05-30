package com.unpam.model;

import com.unpam.view.PesanDialog;
import java.sql.*;

public class MataKuliah {
    private String kodeMataKuliah, namaMataKuliah;
    private int jumlahSks;
    private String pesan;
    private Object[][] list;
    private final Koneksi koneksi         = new Koneksi();
    private final PesanDialog pesanDialog = new PesanDialog();

    public String getKodeMataKuliah()                  { return kodeMataKuliah; }
    public void setKodeMataKuliah(String k)            { this.kodeMataKuliah = k; }
    public String getNamaMataKuliah()                  { return namaMataKuliah; }
    public void setNamaMataKuliah(String n)            { this.namaMataKuliah = n; }
    public int getJumlahSks()                          { return jumlahSks; }
    public void setJumlahSks(int s)                    { this.jumlahSks = s; }
    public String getPesan()                           { return pesan; }
    public Object[][] getList()                        { return list; }
    public void setList(Object[][] l)                  { this.list = l; }

    public boolean simpan() {
        boolean adaKesalahan = false;
        Connection connection;
        if ((connection = koneksi.getConnection()) != null) {
            try {
                String sql = "INSERT INTO tbmatakuliah VALUES (?,?,?)";
                PreparedStatement ps = connection.prepareStatement(sql);
                ps.setString(1, kodeMataKuliah);
                ps.setString(2, namaMataKuliah);
                ps.setInt(3, jumlahSks);
                int hasil = ps.executeUpdate();
                if (hasil < 1) {
                    adaKesalahan = true;
                    pesan = "Gagal menyimpan data mata kuliah";
                }
                ps.close(); connection.close();
            } catch (SQLException ex) {
                adaKesalahan = true;
                pesan = "Tidak dapat membuka tabel tbmatakuliah\n" + ex;
            }
        } else {
            adaKesalahan = true;
            pesan = "Tidak dapat melakukan koneksi ke server\n" + koneksi.getPesanKesalahan();
        }
        return !adaKesalahan;
    }

    public boolean tampilkan() {
        boolean adaKesalahan = false;
        Connection connection;
        if ((connection = koneksi.getConnection()) != null) {
            try {
                Statement st = connection.createStatement(ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY);
                ResultSet rs = st.executeQuery("SELECT * FROM tbmatakuliah");
                rs.last();
                int jumlahBaris = rs.getRow();
                rs.beforeFirst();
                list = new Object[jumlahBaris][3];
                int i = 0;
                while (rs.next()) {
                    list[i][0] = rs.getString("kode_matakuliah");
                    list[i][1] = rs.getString("nama_matakuliah");
                    list[i][2] = rs.getInt("sks");
                    i++;
                }
                rs.close(); st.close(); connection.close();
            } catch (SQLException ex) {
                adaKesalahan = true;
                pesan = "Tidak dapat membuka tabel tbmatakuliah\n" + ex;
            }
        } else {
            adaKesalahan = true;
            pesan = "Tidak dapat melakukan koneksi ke server\n" + koneksi.getPesanKesalahan();
        }
        return !adaKesalahan;
    }
}