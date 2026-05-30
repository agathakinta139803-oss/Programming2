package com.unpam.model;

import com.unpam.view.PesanDialog;
import java.sql.*;

public class Mahasiswa {
    private String nim, nama, kelas, password;
    private int semester;
    private String pesan;
    private Object[][] list;
    private final Koneksi koneksi       = new Koneksi();
    private final PesanDialog pesanDialog = new PesanDialog();

    public String getNim()             { return nim; }
    public void setNim(String nim)     { this.nim = nim; }
    public String getNama()            { return nama; }
    public void setNama(String nama)   { this.nama = nama; }
    public String getKelas()           { return kelas; }
    public void setKelas(String kelas) { this.kelas = kelas; }
    public int getSemester()           { return semester; }
    public void setSemester(int s)     { this.semester = s; }
    public String getPesan()           { return pesan; }
    public String getPassword()        { return password; }
    public void setPassword(String p)  { this.password = p; }
    public Object[][] getList()        { return list; }
    public void setList(Object[][] l)  { this.list = l; }

    public boolean simpan() {
        boolean adaKesalahan = false;
        Connection connection;
        if ((connection = koneksi.getConnection()) != null) {
            int jumlahSimpan = 0;
            String SQLStatemen = "";
            PreparedStatement preparedStatement = null;
            try {
                SQLStatemen = "INSERT INTO tbmahasiswa(nim, nama, semester, kelas, password) VALUES (?,?,?,?,?)";
                preparedStatement = connection.prepareStatement(SQLStatemen);
                preparedStatement.setString(1, nim);
                preparedStatement.setString(2, nama);
                preparedStatement.setInt(3, semester);
                preparedStatement.setString(4, kelas);
                preparedStatement.setString(5, password);
                jumlahSimpan = preparedStatement.executeUpdate();
                if (jumlahSimpan < 1) {
                    adaKesalahan = true;
                    pesan = "Gagal menyimpan data mahasiswa";
                }
                preparedStatement.close();
                connection.close();
            } catch (SQLException ex) {
                adaKesalahan = true;
                pesan = "Tidak dapat membuka tabel tbmahasiswa\n" + ex + "\n" + SQLStatemen;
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
                ResultSet rs = st.executeQuery("SELECT * FROM tbmahasiswa");
                rs.last();
                int jumlahBaris = rs.getRow();
                rs.beforeFirst();
                list = new Object[jumlahBaris][5];
                int i = 0;
                while (rs.next()) {
                    list[i][0] = rs.getString("nim");
                    list[i][1] = rs.getString("nama");
                    list[i][2] = rs.getInt("semester");
                    list[i][3] = rs.getString("kelas");
                    list[i][4] = rs.getString("password");
                    i++;
                }
                rs.close(); st.close(); connection.close();
            } catch (SQLException ex) {
                adaKesalahan = true;
                pesan = "Tidak dapat membuka tabel tbmahasiswa\n" + ex;
            }
        } else {
            adaKesalahan = true;
            pesan = "Tidak dapat melakukan koneksi ke server\n" + koneksi.getPesanKesalahan();
        }
        return !adaKesalahan;
    }
}