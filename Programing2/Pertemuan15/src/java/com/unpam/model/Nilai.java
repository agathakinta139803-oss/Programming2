package com.unpam.model;

import java.sql.*;

public class Nilai {
    private String nim, namaMataKuliah, kodeMataKuliah, grade;
    private int tugas, uts, uas, kehadiran;
    private double nilaiAkhir;
    private String pesan;
    private Object[][] list;
    private final Koneksi koneksi = new Koneksi();

    public String getNim()                      { return nim; }
    public void setNim(String nim)              { this.nim = nim; }
    public String getNamaMataKuliah()           { return namaMataKuliah; }
    public void setNamaMataKuliah(String n)     { this.namaMataKuliah = n; }
    public String getKodeMataKuliah()           { return kodeMataKuliah; }
    public void setKodeMataKuliah(String k)     { this.kodeMataKuliah = k; }
    public String getGrade()                    { return grade; }
    public int getTugas()                       { return tugas; }
    public void setTugas(int t)                 { this.tugas = t; }
    public int getUts()                         { return uts; }
    public void setUts(int u)                   { this.uts = u; }
    public int getUas()                         { return uas; }
    public void setUas(int u)                   { this.uas = u; }
    public int getKehadiran()                   { return kehadiran; }
    public void setKehadiran(int k)             { this.kehadiran = k; }
    public double getNilaiAkhir()               { return nilaiAkhir; }
    public String getPesan()                    { return pesan; }
    public Object[][] getList()                 { return list; }

    public boolean simpan() {
        boolean adaKesalahan = false;

        // Hitung nilai akhir
        nilaiAkhir = (tugas * 0.20) + (uts * 0.30) + (uas * 0.40) + (kehadiran * 0.10);

        // Tentukan grade
        if      (nilaiAkhir >= 85) grade = "A";
        else if (nilaiAkhir >= 75) grade = "B+";
        else if (nilaiAkhir >= 65) grade = "B";
        else if (nilaiAkhir >= 55) grade = "C+";
        else if (nilaiAkhir >= 45) grade = "C";
        else                       grade = "D";

        Connection connection;
        if ((connection = koneksi.getConnection()) != null) {
            String sql = "";
            try {
                sql = "INSERT INTO tbnilai(nim, kode_matakuliah, tugas, uts, uas, kehadiran, nilai_akhir, grade) "
                    + "VALUES (?,?,?,?,?,?,?,?)";
                PreparedStatement ps = connection.prepareStatement(sql);
                ps.setString(1, nim);
                ps.setString(2, kodeMataKuliah);
                ps.setInt(3, tugas);
                ps.setInt(4, uts);
                ps.setInt(5, uas);
                ps.setInt(6, kehadiran);
                ps.setDouble(7, nilaiAkhir);
                ps.setString(8, grade);
                int hasil = ps.executeUpdate();
                if (hasil < 1) {
                    adaKesalahan = true;
                    pesan = "Gagal menyimpan data nilai";
                }
                ps.close(); connection.close();
            } catch (SQLException ex) {
                adaKesalahan = true;
                pesan = "Tidak dapat membuka tabel tbnilai\n" + ex + "\n" + sql;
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
                Statement st = connection.createStatement(
                    ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY);
                ResultSet rs = st.executeQuery(
                    "SELECT n.nim, mhs.nama, n.kode_matakuliah, mk.nama_matakuliah, "
                    + "n.tugas, n.uts, n.uas, n.kehadiran, n.nilai_akhir, n.grade "
                    + "FROM tbnilai n "
                    + "LEFT JOIN tbmahasiswa mhs ON n.nim = mhs.nim "
                    + "LEFT JOIN tbmatakuliah mk ON n.kode_matakuliah = mk.kode_matakuliah");
                rs.last();
                int jumlahBaris = rs.getRow();
                rs.beforeFirst();
                list = new Object[jumlahBaris][10];
                int i = 0;
                while (rs.next()) {
                    list[i][0] = rs.getString("nim");
                    list[i][1] = rs.getString("nama");
                    list[i][2] = rs.getString("kode_matakuliah");
                    list[i][3] = rs.getString("nama_matakuliah");
                    list[i][4] = rs.getInt("tugas");
                    list[i][5] = rs.getInt("uts");
                    list[i][6] = rs.getInt("uas");
                    list[i][7] = rs.getInt("kehadiran");
                    list[i][8] = String.format("%.2f", rs.getDouble("nilai_akhir"));
                    list[i][9] = rs.getString("grade");
                    i++;
                }
                rs.close(); st.close(); connection.close();
            } catch (SQLException ex) {
                adaKesalahan = true;
                pesan = "Tidak dapat membuka tabel tbnilai\n" + ex;
            }
        } else {
            adaKesalahan = true;
            pesan = "Tidak dapat melakukan koneksi ke server\n" + koneksi.getPesanKesalahan();
        }
        return !adaKesalahan;
    }
}