package com.unpam.controller;

import com.unpam.model.MataKuliah;
import com.unpam.view.MainForm;
import java.io.*;
import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet(name = "MataKuliahController", urlPatterns = {"/MataKuliahController"})
public class MataKuliahController extends HttpServlet {

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");

        String aksi  = request.getParameter("aksi") != null ? request.getParameter("aksi") : "";
        String konten = "";
        MataKuliah mk = new MataKuliah();

        if (aksi.equals("simpan")) {
            mk.setKodeMataKuliah(request.getParameter("kode"));
            mk.setNamaMataKuliah(request.getParameter("nama"));
            mk.setJumlahSks(Integer.parseInt(request.getParameter("sks")));
            if (mk.simpan()) {
                konten = "<br><font color=green>Data mata kuliah berhasil disimpan</font>";
            } else {
                konten = "<br><font color=red>" + mk.getPesan() + "</font>";
            }
        }

        konten += "<br><h3>Data Mata Kuliah</h3>"
                + "<form method='post' action='MataKuliahController'>"
                + "<input type='hidden' name='aksi' value='simpan'>"
                + "<table>"
                + "<tr><td>Kode MK</td><td><input type='text' name='kode' required></td></tr>"
                + "<tr><td>Nama MK</td><td><input type='text' name='nama' required></td></tr>"
                + "<tr><td>SKS</td><td><input type='number' name='sks' required></td></tr>"
                + "<tr><td></td><td><input type='submit' value='Simpan'></td></tr>"
                + "</table></form><br>";

        if (mk.tampilkan() && mk.getList() != null) {
            konten += "<table border='1' cellpadding='4'>"
                    + "<tr><th>Kode MK</th><th>Nama MK</th><th>SKS</th></tr>";
            for (Object[] row : mk.getList()) {
                konten += "<tr><td>" + row[0] + "</td><td>" + row[1] + "</td><td>" + row[2] + "</td></tr>";
            }
            konten += "</table>";
        }

        new MainForm().tampilkan(request, response, konten);
    }

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException { processRequest(req, res); }
    @Override protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException { processRequest(req, res); }
}