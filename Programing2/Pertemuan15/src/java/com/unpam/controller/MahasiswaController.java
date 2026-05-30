package com.unpam.controller;

import com.unpam.model.*;
import com.unpam.view.MainForm;
import java.io.*;
import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet(name = "MahasiswaController", urlPatterns = {"/MahasiswaController"})
public class MahasiswaController extends HttpServlet {

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");

        String aksi  = request.getParameter("aksi")  != null ? request.getParameter("aksi")  : "";
        String konten = "";
        Mahasiswa mahasiswa = new Mahasiswa();

        if (aksi.equals("simpan")) {
            try {
                Enkripsi enkripsi = new Enkripsi();
                mahasiswa.setNim(request.getParameter("nim"));
                mahasiswa.setNama(request.getParameter("nama"));
                mahasiswa.setSemester(Integer.parseInt(request.getParameter("semester")));
                mahasiswa.setKelas(request.getParameter("kelas"));
                mahasiswa.setPassword(enkripsi.hashMD5(request.getParameter("password")));

                if (mahasiswa.simpan()) {
                    konten = "<br><font color=green>Data mahasiswa berhasil disimpan</font>";
                } else {
                    konten = "<br><font color=red>" + mahasiswa.getPesan() + "</font>";
                }
            } catch (Exception ex) {
                konten = "<br><font color=red>Error: " + ex.getMessage() + "</font>";
            }
        }

        // Form tambah mahasiswa
        konten += "<br><h3>Data Mahasiswa</h3>"
                + "<form method='post' action='MahasiswaController'>"
                + "<input type='hidden' name='aksi' value='simpan'>"
                + "<table>"
                + "<tr><td>NIM</td><td><input type='text' name='nim' required></td></tr>"
                + "<tr><td>Nama</td><td><input type='text' name='nama' required></td></tr>"
                + "<tr><td>Semester</td><td><input type='number' name='semester' required></td></tr>"
                + "<tr><td>Kelas</td><td><input type='text' name='kelas' required></td></tr>"
                + "<tr><td>Password</td><td><input type='password' name='password' required></td></tr>"
                + "<tr><td></td><td><input type='submit' value='Simpan'></td></tr>"
                + "</table></form><br>";

        // Tabel daftar mahasiswa
        if (mahasiswa.tampilkan() && mahasiswa.getList() != null) {
            konten += "<table border='1' cellpadding='4'>"
                    + "<tr><th>NIM</th><th>Nama</th><th>Semester</th><th>Kelas</th></tr>";
            for (Object[] row : mahasiswa.getList()) {
                konten += "<tr><td>" + row[0] + "</td><td>" + row[1]
                        + "</td><td>" + row[2] + "</td><td>" + row[3] + "</td></tr>";
            }
            konten += "</table>";
        }

        new MainForm().tampilkan(request, response, konten);
    }

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException { processRequest(req, res); }
    @Override protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException { processRequest(req, res); }
}