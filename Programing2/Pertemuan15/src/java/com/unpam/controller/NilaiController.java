package com.unpam.controller;

import com.unpam.model.*;
import com.unpam.view.MainForm;
import java.io.*;
import java.sql.*;
import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet(name = "NilaiController", urlPatterns = {"/NilaiController"})
public class NilaiController extends HttpServlet {

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");

        String aksi  = request.getParameter("aksi") != null ? request.getParameter("aksi") : "";
        String konten = "";
        Nilai nilai = new Nilai();

        if (aksi.equals("simpan")) {
            try {
                nilai.setNim(request.getParameter("nim"));
                nilai.setKodeMataKuliah(request.getParameter("kode_matakuliah"));
                nilai.setTugas(Integer.parseInt(request.getParameter("tugas")));
                nilai.setUts(Integer.parseInt(request.getParameter("uts")));
                nilai.setUas(Integer.parseInt(request.getParameter("uas")));
                nilai.setKehadiran(Integer.parseInt(request.getParameter("kehadiran")));

                if (nilai.simpan()) {
                    konten = "<br><font color=green>Data nilai berhasil disimpan. "
                           + "Nilai Akhir: " + String.format("%.2f", nilai.getNilaiAkhir())
                           + " | Grade: " + nilai.getGrade() + "</font>";
                } else {
                    konten = "<br><font color=red>" + nilai.getPesan() + "</font>";
                }
            } catch (Exception ex) {
                konten = "<br><font color=red>Error: " + ex.getMessage() + "</font>";
            }
        }

        // Ambil list mahasiswa untuk dropdown
        String optionsMhs = "<option value=''>-- Pilih Mahasiswa --</option>";
        String optionsMk  = "<option value=''>-- Pilih Mata Kuliah --</option>";

        try {
            Koneksi k = new Koneksi();
            Connection conn = k.getConnection();
            if (conn != null) {
                Statement st = conn.createStatement();
                ResultSet rs = st.executeQuery("SELECT nim, nama FROM tbmahasiswa");
                while (rs.next()) {
                    optionsMhs += "<option value='" + rs.getString("nim") + "'>"
                               + rs.getString("nim") + " - " + rs.getString("nama") + "</option>";
                }
                rs.close();

                rs = st.executeQuery("SELECT kode_matakuliah, nama_matakuliah FROM tbmatakuliah");
                while (rs.next()) {
                    optionsMk += "<option value='" + rs.getString("kode_matakuliah") + "'>"
                              + rs.getString("kode_matakuliah") + " - " + rs.getString("nama_matakuliah") + "</option>";
                }
                rs.close(); st.close(); conn.close();
            }
        } catch (Exception ex) {
            konten += "<br><font color=red>Error load data: " + ex.getMessage() + "</font>";
        }

        // Form input nilai
        konten += "<br><h3>Input Nilai</h3>"
                + "<form method='post' action='NilaiController'>"
                + "<input type='hidden' name='aksi' value='simpan'>"
                + "<table>"
                + "<tr><td>Mahasiswa</td><td><select name='nim'>" + optionsMhs + "</select></td></tr>"
                + "<tr><td>Mata Kuliah</td><td><select name='kode_matakuliah'>" + optionsMk + "</select></td></tr>"
                + "<tr><td>Tugas (20%)</td><td><input type='number' name='tugas' min='0' max='100' required></td></tr>"
                + "<tr><td>UTS (30%)</td><td><input type='number' name='uts' min='0' max='100' required></td></tr>"
                + "<tr><td>UAS (40%)</td><td><input type='number' name='uas' min='0' max='100' required></td></tr>"
                + "<tr><td>Kehadiran (10%)</td><td><input type='number' name='kehadiran' min='0' max='100' required></td></tr>"
                + "<tr><td></td><td><input type='submit' value='Simpan'></td></tr>"
                + "</table></form><br>";

        // Tabel daftar nilai
        if (nilai.tampilkan() && nilai.getList() != null) {
            konten += "<h3>Daftar Nilai</h3>"
                    + "<table border='1' cellpadding='4'>"
                    + "<tr><th>NIM</th><th>Nama</th><th>Kode MK</th><th>Nama MK</th>"
                    + "<th>Tugas</th><th>UTS</th><th>UAS</th><th>Kehadiran</th>"
                    + "<th>Nilai Akhir</th><th>Grade</th></tr>";
            for (Object[] row : nilai.getList()) {
                konten += "<tr>";
                for (Object col : row) {
                    konten += "<td>" + col + "</td>";
                }
                konten += "</tr>";
            }
            konten += "</table>";
        }

        new MainForm().tampilkan(request, response, konten);
    }

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException { processRequest(req, res); }
    @Override protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException { processRequest(req, res); }
}