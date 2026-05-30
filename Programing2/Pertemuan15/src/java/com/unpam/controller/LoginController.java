package com.unpam.controller;

import com.unpam.model.*;
import com.unpam.view.MainForm;
import java.io.*;
import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet(name = "LoginController", urlPatterns = {"/LoginController"})
public class LoginController extends HttpServlet {

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");

        String aksi = request.getParameter("aksi") != null ? request.getParameter("aksi") : "";
        String konten = "";
        HttpSession session = request.getSession(true);

        if (aksi.equals("login")) {
            String nim      = request.getParameter("nim");
            String password = request.getParameter("password");
            try {
                Enkripsi enkripsi = new Enkripsi();
                String passwordHash = enkripsi.hashMD5(password);
                Koneksi koneksi = new Koneksi();
                java.sql.Connection conn = koneksi.getConnection();
                if (conn != null) {
                    java.sql.PreparedStatement ps = conn.prepareStatement(
                        "SELECT nama FROM tbmahasiswa WHERE nim=? AND password=?");
                    ps.setString(1, nim);
                    ps.setString(2, passwordHash);
                    java.sql.ResultSet rs = ps.executeQuery();
                    if (rs.next()) {
                        String nama = rs.getString("nama");
                        session.setAttribute("userName", nama);
                        session.setAttribute("nim", nim);
                        String menu = "<br><b>Master Data</b><br>"
                                + "<a href='MahasiswaController'>Mahasiswa</a><br>"
                                + "<a href='MataKuliahController'>Mata Kuliah</a><br><br>"
                                + "<b>Transaksi</b><br><a href=.>Nilai</a><br><br>"
                                + "<b>Laporan</b><br><a href=.>Nilai</a><br><br>"
                                + "<a href='LogoutController'>Logout</a><br>";
                        session.setAttribute("menu", menu);
                        konten = "<br><h2>Login Berhasil!</h2><h3>Selamat Datang, " + nama + "</h3>";
                    } else {
                        konten = "<br><font color=red>NIM atau Password salah!</font>";
                    }
                    rs.close(); ps.close(); conn.close();
                }
            } catch (Exception ex) {
                konten = "<br><font color=red>Error: " + ex.getMessage() + "</font>";
            }
        }

        if (konten.equals("")) {
            konten = "<br><h3>Login</h3>"
                    + "<form method='post' action='LoginController'>"
                    + "<input type='hidden' name='aksi' value='login'>"
                    + "<table>"
                    + "<tr><td>NIM</td><td><input type='text' name='nim' required></td></tr>"
                    + "<tr><td>Password</td><td><input type='password' name='password' required></td></tr>"
                    + "<tr><td></td><td><input type='submit' value='Login'></td></tr>"
                    + "</table></form>";
        }

        new MainForm().tampilkan(request, response, konten);
    }

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException { processRequest(req, res); }
    @Override protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException { processRequest(req, res); }
}