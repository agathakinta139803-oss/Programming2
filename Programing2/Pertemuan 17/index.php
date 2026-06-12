<?php
session_start();

// ==========================================
// 1. KONEKSI DATABASE
// ==========================================
$host     = "localhost"; 
$user     = "xkzgnqmn_rentalcar"; 
$password = "xkzgnqmn_rentalcar"; 
$database = "xkzgnqmn_rentalcar";

$conn = mysqli_connect($host, $user, $password, $database);

if (!$conn) {
    die("<script>alert('Koneksi Database Gagal: " . mysqli_connect_error() . "');</script>");
}

$message = "";
$error_login = "";

// ==========================================
// 2. PROSES LOGIN & LOGOUT
// ==========================================
// Proses Logout
if (isset($_GET['action']) && $_GET['action'] == 'logout') {
    session_destroy();
    header("Location: index.php");
    exit;
}

// Proses Login
if (isset($_POST['login'])) {
    $username = mysqli_real_escape_string($conn, $_POST['username']);
    $pass     = md5($_POST['password']); 

    $cek = mysqli_query($conn, "SELECT * FROM tb_admin WHERE username='$username' AND password='$pass'");
    
    if (mysqli_num_rows($cek) > 0) {
        $data = mysqli_fetch_assoc($cek);
        $_SESSION['admin_name'] = $data['nama_lengkap'];
        header("Location: index.php");
        exit;
    } else {
        $error_login = "Username atau Password salah!";
    }
}

// ==========================================
// 3. PROSES CRUD & FETCH DATA
// ==========================================
if (isset($_SESSION['admin_name'])) {
    
    // -- PROSES SIMPAN DATA --
    if (isset($_POST['submit_mobil'])) {
        $plat_nomor    = $_POST['plat_nomor'];
        $merk_mobil    = $_POST['merk_mobil'];
        $tahun_keluaran = $_POST['tahun_keluaran'];
        $harga_sewa    = $_POST['harga_sewa'];

        $query = "INSERT INTO tb_mobil (plat_nomor, merk_mobil, tahun_keluaran, harga_sewa) 
                  VALUES ('$plat_nomor', '$merk_mobil', '$tahun_keluaran', '$harga_sewa')";
        if (mysqli_query($conn, $query)) { $message = "Data Mobil berhasil disimpan!"; }
    }

    if (isset($_POST['submit_customer'])) {
        $nik_ktp      = $_POST['nik_ktp'];
        $nama_lengkap = $_POST['nama_lengkap'];
        $no_telepon   = $_POST['no_telepon'];
        $alamat       = $_POST['alamat'];

        $query = "INSERT INTO tb_customer (nik_ktp, nama_lengkap, no_telepon, alamat) 
                  VALUES ('$nik_ktp', '$nama_lengkap', '$no_telepon', '$alamat')";
        if (mysqli_query($conn, $query)) { $message = "Data Customer berhasil disimpan!"; }
    }

    if (isset($_POST['submit_transaksi'])) {
        $id_customer     = $_POST['id_customer'];
        $id_mobil        = $_POST['id_mobil'];
        $tanggal_sewa    = $_POST['tanggal_sewa'];
        $tanggal_kembali = $_POST['tanggal_kembali'];

        $query_transaksi = "INSERT INTO tb_transaksi (id_customer, id_mobil, tanggal_sewa, tanggal_kembali) 
                            VALUES ('$id_customer', '$id_mobil', '$tanggal_sewa', '$tanggal_kembali')";
        
        if (mysqli_query($conn, $query_transaksi)) {
            mysqli_query($conn, "UPDATE tb_mobil SET status='Disewa' WHERE id_mobil='$id_mobil'");
            $message = "Transaksi Sewa berhasil diproses!";
        }
    }

    // -- FETCH DATA UNTUK DROPDOWN & DASHBOARD --
    $list_customer = mysqli_query($conn, "SELECT * FROM tb_customer");
    $list_mobil    = mysqli_query($conn, "SELECT * FROM tb_mobil WHERE status='Tersedia'");
    
    $count_mobil = mysqli_fetch_assoc(mysqli_query($conn, "SELECT COUNT(*) as total FROM tb_mobil"))['total'];
    $count_cust  = mysqli_fetch_assoc(mysqli_query($conn, "SELECT COUNT(*) as total FROM tb_customer"))['total'];
    $count_trans = mysqli_fetch_assoc(mysqli_query($conn, "SELECT COUNT(*) as total FROM tb_transaksi"))['total'];

    // -- FETCH DATA UNTUK TABEL LISTING --
    $data_mobil = mysqli_query($conn, "SELECT * FROM tb_mobil ORDER BY id_mobil DESC");
    $data_customer = mysqli_query($conn, "SELECT * FROM tb_customer ORDER BY id_customer DESC");
    // Gunakan JOIN untuk menampilkan nama dari relasi ID
    $data_transaksi = mysqli_query($conn, "
        SELECT t.*, c.nama_lengkap, m.merk_mobil, m.plat_nomor 
        FROM tb_transaksi t
        JOIN tb_customer c ON t.id_customer = c.id_customer
        JOIN tb_mobil m ON t.id_mobil = m.id_mobil
        ORDER BY t.id_transaksi DESC
    ");
}
?>

<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Premium PREMFLIX RENT System</title>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@300;400;500;600;700&display=swap" rel="stylesheet">
    
    <style>
        * { box-sizing: border-box; margin: 0; padding: 0; font-family: 'Poppins', sans-serif; }
        body { background-color: #f4f7f6; color: #333; display: flex; min-height: 100vh; }
        
        /* ================= LOGIN ================= */
        .login-body { justify-content: center; align-items: center; background: linear-gradient(135deg, #1e3c72 0%, #2a5298 100%); }
        .login-container { background: white; padding: 40px; border-radius: 12px; box-shadow: 0 10px 25px rgba(0,0,0,0.2); width: 100%; max-width: 400px; text-align: center; }
        .login-container h2 { margin-bottom: 10px; color: #1e3c72; }
        .login-container p { color: #777; margin-bottom: 25px; font-size: 14px; }
        .login-container .error-msg { background: #ff4d4d; color: white; padding: 10px; border-radius: 5px; margin-bottom: 15px; font-size: 13px; }
        .login-container input { width: 100%; padding: 12px 15px; margin-bottom: 15px; border: 1px solid #ddd; border-radius: 6px; outline: none; }
        .login-container button { width: 100%; padding: 12px; background: #2a5298; color: white; border: none; border-radius: 6px; font-weight: 600; cursor: pointer; transition: 0.3s; }
        .login-container button:hover { background: #1e3c72; }

        /* ================= SIDEBAR ================= */
        .sidebar { width: 260px; background: #111827; color: white; display: flex; flex-direction: column; transition: 0.3s; }
        .sidebar-header { padding: 25px 20px; text-align: center; border-bottom: 1px solid #1f2937; }
        .sidebar-header h3 { font-size: 20px; font-weight: 700; color: #3b82f6; letter-spacing: 1px; }
        .sidebar-header p { font-size: 12px; color: #9ca3af; margin-top: 5px; }
        .sidebar-menu { flex: 1; padding: 20px 0; }
        .menu-item { padding: 15px 25px; display: flex; align-items: center; color: #d1d5db; text-decoration: none; cursor: pointer; transition: 0.2s; border-left: 4px solid transparent; }
        .menu-item i { margin-right: 15px; font-size: 18px; width: 20px; text-align: center; }
        .menu-item:hover, .menu-item.active { background: #1f2937; color: white; border-left-color: #3b82f6; }
        .sidebar-footer { padding: 20px; border-top: 1px solid #1f2937; }
        .btn-logout { display: block; width: 100%; text-align: center; padding: 10px; background: #ef4444; color: white; text-decoration: none; border-radius: 6px; font-weight: 500; transition: 0.3s; }
        .btn-logout:hover { background: #dc2626; }

        /* ================= MAIN CONTENT ================= */
        .main-content { flex: 1; padding: 30px 40px; overflow-y: auto; max-height: 100vh; }
        .topbar { display: flex; justify-content: space-between; align-items: center; margin-bottom: 30px; background: white; padding: 15px 25px; border-radius: 10px; box-shadow: 0 2px 10px rgba(0,0,0,0.05); }
        .user-info { display: flex; align-items: center; gap: 10px; font-weight: 500; color: #4b5563; }
        .user-info i { font-size: 24px; color: #3b82f6; }

        /* Dashboard Cards */
        .dashboard-cards { display: grid; grid-template-columns: repeat(auto-fit, minmax(200px, 1fr)); gap: 20px; margin-bottom: 30px; }
        .card { background: white; padding: 20px; border-radius: 10px; box-shadow: 0 4px 6px rgba(0,0,0,0.05); display: flex; align-items: center; justify-content: space-between; }
        .card-info h4 { font-size: 14px; color: #6b7280; font-weight: 500; }
        .card-info h2 { font-size: 28px; color: #111827; margin-top: 5px; }
        .card-icon { width: 50px; height: 50px; border-radius: 10px; display: flex; justify-content: center; align-items: center; font-size: 24px; color: white; }
        .bg-blue { background: #3b82f6; }
        .bg-green { background: #10b981; }
        .bg-purple { background: #8b5cf6; }

        /* Form Area */
        .tab-content { display: none; background: white; padding: 30px; border-radius: 12px; box-shadow: 0 4px 15px rgba(0,0,0,0.03); animation: fadeIn 0.4s ease; margin-bottom: 40px; }
        .tab-content.active { display: block; }
        .tab-content h2 { margin-bottom: 25px; color: #1f2937; font-size: 20px; border-bottom: 2px solid #f3f4f6; padding-bottom: 12px; }
        
        .form-group { margin-bottom: 20px; }
        .form-group label { display: block; margin-bottom: 8px; font-weight: 500; font-size: 14px; color: #374151; }
        input, select, textarea { width: 100%; padding: 12px; border: 1px solid #d1d5db; border-radius: 8px; font-size: 14px; outline: none; transition: 0.2s; background: #f9fafb; }
        input:focus, select:focus, textarea:focus { border-color: #3b82f6; background: white; box-shadow: 0 0 0 3px rgba(59,130,246,0.1); }
        button[type="submit"] { padding: 12px 25px; background: #3b82f6; color: white; border: none; border-radius: 8px; cursor: pointer; font-size: 15px; font-weight: 600; transition: 0.2s; display: inline-flex; align-items: center; gap: 8px; }
        button[type="submit"]:hover { background: #2563eb; }

        .alert { background: #d1fae5; color: #065f46; border-left: 4px solid #10b981; padding: 15px; border-radius: 6px; margin-bottom: 25px; font-weight: 500; display: flex; align-items: center; gap: 10px; }

        /* ================= TABEL DATA ================= */
        .table-container { margin-top: 40px; overflow-x: auto; }
        .table-container h3 { font-size: 18px; color: #374151; margin-bottom: 15px; border-bottom: 2px solid #f3f4f6; padding-bottom: 10px; }
        .data-table { width: 100%; border-collapse: collapse; font-size: 14px; white-space: nowrap; }
        .data-table th, .data-table td { padding: 12px 15px; text-align: left; border-bottom: 1px solid #e5e7eb; }
        .data-table th { background-color: #f9fafb; color: #4b5563; font-weight: 600; }
        .data-table tbody tr:hover { background-color: #f3f4f6; }
        
        .badge { padding: 6px 12px; border-radius: 20px; font-size: 12px; font-weight: 600; text-align: center; display: inline-block; }
        .badge.tersedia { background: #d1fae5; color: #065f46; }
        .badge.disewa { background: #fee2e2; color: #b91c1c; }

        @keyframes fadeIn { from { opacity: 0; transform: translateY(10px); } to { opacity: 1; transform: translateY(0); } }
    </style>
</head>

<?php if (!isset($_SESSION['admin_name'])): ?>
    <body class="login-body">
        <div class="login-container">
            <i class="fa-solid fa-car-side" style="font-size: 40px; color: #2a5298; margin-bottom: 15px;"></i>
            <h2>Admin Login</h2>
            <p>Sistem Informasi Penyewaan Mobil</p>
            
            <?php if (!empty($error_login)): ?>
                <div class="error-msg"><?php echo $error_login; ?></div>
            <?php endif; ?>

            <form action="" method="POST">
                <input type="text" name="username" placeholder="Username" required autofocus>
                <input type="password" name="password" placeholder="Password" required>
                <button type="submit" name="login">LOGIN SISTEM</button>
            </form>
            <p style="margin-top: 20px; font-size: 12px; color: #aaa;">Gunakan akun demo Username: <b>admin</b> | pass: <b>password123</b></p>
        </div>
    </body>

<?php else: ?>
    <body>
        <div class="sidebar">
            <div class="sidebar-header">
                <h3><i class="fa-solid fa-car"></i> PREMFLIX RENT</h3>
                <p>Management System</p>
            </div>
            <div class="sidebar-menu">
                <div class="menu-item active" onclick="switchTab(event, 'dashboard')">
                    <i class="fa-solid fa-house"></i> Dashboard
                </div>
                <div class="menu-item" onclick="switchTab(event, 'mobil')">
                    <i class="fa-solid fa-car-side"></i> Kelola Mobil
                </div>
                <div class="menu-item" onclick="switchTab(event, 'customer')">
                    <i class="fa-solid fa-users"></i> Kelola Customer
                </div>
                <div class="menu-item" onclick="switchTab(event, 'transaksi')">
                    <i class="fa-solid fa-file-invoice-dollar"></i> Transaksi Sewa
                </div>
            </div>
            <div class="sidebar-footer">
                <a href="?action=logout" class="btn-logout"><i class="fa-solid fa-right-from-bracket"></i> Logout</a>
            </div>
        </div>

        <div class="main-content">
            
            <div class="topbar">
                <h3 style="color: #374151;">Sistem Aplikasi PREMFLIX RENT</h3>
                <div class="user-info">
                    <i class="fa-solid fa-circle-user"></i>
                    <span>Halo, <?php echo htmlspecialchars($_SESSION['admin_name']); ?>!</span>
                </div>
            </div>

            <?php if (!empty($message)): ?>
                <div class="alert" id="success-alert">
                    <i class="fa-solid fa-circle-check"></i> <?php echo $message; ?>
                </div>
            <?php endif; ?>

            <div id="dashboard" class="tab-content active">
                <h2><i class="fa-solid fa-chart-pie"></i> Ringkasan Sistem</h2>
                <div class="dashboard-cards">
                    <div class="card">
                        <div class="card-info">
                            <h4>Total Mobil</h4>
                            <h2><?php echo $count_mobil; ?></h2>
                        </div>
                        <div class="card-icon bg-blue"><i class="fa-solid fa-car"></i></div>
                    </div>
                    <div class="card">
                        <div class="card-info">
                            <h4>Total Customer</h4>
                            <h2><?php echo $count_cust; ?></h2>
                        </div>
                        <div class="card-icon bg-green"><i class="fa-solid fa-users"></i></div>
                    </div>
                    <div class="card">
                        <div class="card-info">
                            <h4>Total Transaksi</h4>
                            <h2><?php echo $count_trans; ?></h2>
                        </div>
                        <div class="card-icon bg-purple"><i class="fa-solid fa-file-contract"></i></div>
                    </div>
                </div>
            </div>

            <div id="mobil" class="tab-content">
                <h2><i class="fa-solid fa-plus-circle"></i> Input Data Mobil Baru</h2>
                <form action="" method="POST">
                    <div style="display: flex; gap: 20px;">
                        <div class="form-group" style="flex: 1;">
                            <label>Plat Nomor</label>
                            <input type="text" name="plat_nomor" placeholder="Cth: B 1234 ABC" required>
                        </div>
                        <div class="form-group" style="flex: 1;">
                            <label>Merk / Model Mobil</label>
                            <input type="text" name="merk_mobil" placeholder="Cth: Toyota Avanza" required>
                        </div>
                    </div>
                    <div style="display: flex; gap: 20px;">
                        <div class="form-group" style="flex: 1;">
                            <label>Tahun Keluaran</label>
                            <input type="number" name="tahun_keluaran" placeholder="Cth: 2023" required>
                        </div>
                        <div class="form-group" style="flex: 1;">
                            <label>Harga Sewa/Hari (Rp)</label>
                            <input type="number" name="harga_sewa" placeholder="Cth: 350000" required>
                        </div>
                    </div>
                    <button type="submit" name="submit_mobil"><i class="fa-solid fa-save"></i> Simpan Mobil</button>
                </form>

                <div class="table-container">
                    <h3><i class="fa-solid fa-list"></i> Daftar Data Mobil</h3>
                    <table class="data-table">
                        <thead>
                            <tr>
                                <th>ID</th>
                                <th>Plat Nomor</th>
                                <th>Merk Mobil</th>
                                <th>Tahun</th>
                                <th>Harga Sewa</th>
                                <th>Status</th>
                            </tr>
                        </thead>
                        <tbody>
                            <?php while($row = mysqli_fetch_assoc($data_mobil)): ?>
                            <tr>
                                <td>#<?php echo $row['id_mobil']; ?></td>
                                <td><b><?php echo htmlspecialchars($row['plat_nomor']); ?></b></td>
                                <td><?php echo htmlspecialchars($row['merk_mobil']); ?></td>
                                <td><?php echo $row['tahun_keluaran']; ?></td>
                                <td>Rp <?php echo number_format($row['harga_sewa']); ?></td>
                                <td>
                                    <?php if($row['status'] == 'Tersedia'): ?>
                                        <span class="badge tersedia">Tersedia</span>
                                    <?php else: ?>
                                        <span class="badge disewa">Disewa</span>
                                    <?php endif; ?>
                                </td>
                            </tr>
                            <?php endwhile; ?>
                        </tbody>
                    </table>
                </div>
            </div>

            <div id="customer" class="tab-content">
                <h2><i class="fa-solid fa-user-plus"></i> Input Data Customer Baru</h2>
                <form action="" method="POST">
                    <div style="display: flex; gap: 20px;">
                        <div class="form-group" style="flex: 1;">
                            <label>NIK KTP</label>
                            <input type="text" name="nik_ktp" placeholder="16 digit NIK" required maxlength="16">
                        </div>
                        <div class="form-group" style="flex: 1;">
                            <label>Nama Lengkap</label>
                            <input type="text" name="nama_lengkap" placeholder="Sesuai KTP" required>
                        </div>
                    </div>
                    <div class="form-group">
                        <label>Nomor Telepon / WA</label>
                        <input type="text" name="no_telepon" placeholder="Cth: 08123456789" required>
                    </div>
                    <div class="form-group">
                        <label>Alamat Lengkap</label>
                        <textarea name="alamat" rows="2" placeholder="Alamat rumah..." required></textarea>
                    </div>
                    <button type="submit" name="submit_customer"><i class="fa-solid fa-save"></i> Simpan Customer</button>
                </form>

                <div class="table-container">
                    <h3><i class="fa-solid fa-list"></i> Daftar Data Customer</h3>
                    <table class="data-table">
                        <thead>
                            <tr>
                                <th>ID</th>
                                <th>NIK</th>
                                <th>Nama Lengkap</th>
                                <th>No. Telepon</th>
                                <th>Alamat</th>
                            </tr>
                        </thead>
                        <tbody>
                            <?php while($row = mysqli_fetch_assoc($data_customer)): ?>
                            <tr>
                                <td>#<?php echo $row['id_customer']; ?></td>
                                <td><?php echo htmlspecialchars($row['nik_ktp']); ?></td>
                                <td><b><?php echo htmlspecialchars($row['nama_lengkap']); ?></b></td>
                                <td><?php echo htmlspecialchars($row['no_telepon']); ?></td>
                                <td><?php echo htmlspecialchars($row['alamat']); ?></td>
                            </tr>
                            <?php endwhile; ?>
                        </tbody>
                    </table>
                </div>
            </div>

            <div id="transaksi" class="tab-content">
                <h2><i class="fa-solid fa-handshake"></i> Input Transaksi Baru</h2>
                <form action="" method="POST" onsubmit="return validasiTanggal()">
                    <div style="display: flex; gap: 20px;">
                        <div class="form-group" style="flex: 1;">
                            <label>Pilih Customer</label>
                            <select name="id_customer" required>
                                <option value="" disabled selected>-- Pilih Customer --</option>
                                <?php mysqli_data_seek($list_customer, 0); while($row = mysqli_fetch_assoc($list_customer)): ?>
                                    <option value="<?php echo $row['id_customer']; ?>">
                                        <?php echo htmlspecialchars($row['nama_lengkap']) . " (" . htmlspecialchars($row['nik_ktp']) . ")"; ?>
                                    </option>
                                <?php endwhile; ?>
                            </select>
                        </div>
                        <div class="form-group" style="flex: 1;">
                            <label>Pilih Mobil (Tersedia)</label>
                            <select name="id_mobil" required>
                                <option value="" disabled selected>-- Pilih Mobil --</option>
                                <?php mysqli_data_seek($list_mobil, 0); while($row = mysqli_fetch_assoc($list_mobil)): ?>
                                    <option value="<?php echo $row['id_mobil']; ?>">
                                        <?php echo htmlspecialchars($row['merk_mobil']) . " - " . htmlspecialchars($row['plat_nomor']); ?>
                                    </option>
                                <?php endwhile; ?>
                            </select>
                        </div>
                    </div>
                    <div style="display: flex; gap: 20px;">
                        <div class="form-group" style="flex: 1;">
                            <label>Mulai Sewa</label>
                            <input type="date" name="tanggal_sewa" id="tgl_sewa" required>
                        </div>
                        <div class="form-group" style="flex: 1;">
                            <label>Pengembalian</label>
                            <input type="date" name="tanggal_kembali" id="tgl_kembali" required>
                        </div>
                    </div>
                    <button type="submit" name="submit_transaksi"><i class="fa-solid fa-check-circle"></i> Proses Transaksi</button>
                </form>

                <div class="table-container">
                    <h3><i class="fa-solid fa-clock-rotate-left"></i> Riwayat Transaksi Sewa</h3>
                    <table class="data-table">
                        <thead>
                            <tr>
                                <th>ID TRX</th>
                                <th>Nama Customer</th>
                                <th>Mobil Disewa</th>
                                <th>Tgl Sewa</th>
                                <th>Tgl Kembali</th>
                            </tr>
                        </thead>
                        <tbody>
                            <?php while($row = mysqli_fetch_assoc($data_transaksi)): ?>
                            <tr>
                                <td><b>#TRX-<?php echo $row['id_transaksi']; ?></b></td>
                                <td><?php echo htmlspecialchars($row['nama_lengkap']); ?></td>
                                <td><?php echo htmlspecialchars($row['merk_mobil']) . " (" . htmlspecialchars($row['plat_nomor']) . ")"; ?></td>
                                <td><?php echo date('d M Y', strtotime($row['tanggal_sewa'])); ?></td>
                                <td><?php echo date('d M Y', strtotime($row['tanggal_kembali'])); ?></td>
                            </tr>
                            <?php endwhile; ?>
                        </tbody>
                    </table>
                </div>
            </div>

        </div>

        <script>
            // Logika pindah Tab Menu Sidebar
            function switchTab(event, tabId) {
                const contents = document.querySelectorAll('.tab-content');
                contents.forEach(content => content.classList.remove('active'));

                const menus = document.querySelectorAll('.menu-item');
                menus.forEach(menu => menu.classList.remove('active'));

                document.getElementById(tabId).classList.add('active');
                event.currentTarget.classList.add('active');

                localStorage.setItem('activeMenu', tabId);
            }

            // Validasi Tanggal
            function validasiTanggal() {
                const tglSewa = new Date(document.getElementById('tgl_sewa').value);
                const tglKembali = new Date(document.getElementById('tgl_kembali').value);
                if (tglKembali < tglSewa) {
                    alert("Gagal: Tanggal pengembalian tidak boleh sebelum tanggal mulai sewa!");
                    return false;
                }
                return true;
            }

            // Keep Tab position & hapus alert
            window.onload = function() {
                const activeMenu = localStorage.getItem('activeMenu');
                if (activeMenu) {
                    const targetBtn = Array.from(document.querySelectorAll('.menu-item'))
                                           .find(btn => btn.getAttribute('onclick').includes(activeMenu));
                    if (targetBtn) { targetBtn.click(); }
                }

                const alertBox = document.getElementById('success-alert');
                if (alertBox) {
                    setTimeout(() => { alertBox.style.display = 'none'; }, 4000);
                }
            };
        </script>
    </body>
<?php endif; ?>
</html>