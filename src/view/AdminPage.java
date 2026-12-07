package view;

import model.Admin;
import javax.swing.*;
import java.awt.*;

public class AdminPage extends JFrame {

    private Admin admin;

    public AdminPage(Admin admin) {
        this.admin = admin;

        setTitle("SiUjian - Dashboard Admin");
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(30, 60, 100));
        header.setBorder(
                BorderFactory.createEmptyBorder(15, 20, 15, 20)
        );

        JLabel lblTitle = new JLabel("SiUjian - Administrator");
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 22));

        JLabel lblWelcome = new JLabel(
                "Selamat datang, " + admin.getNama()
        );
        lblWelcome.setForeground(Color.WHITE);
        lblWelcome.setFont(new Font("Arial", Font.PLAIN, 14));

        header.add(lblTitle, BorderLayout.WEST);
        header.add(lblWelcome, BorderLayout.EAST);

        // Menu
        JPanel menu = new JPanel(new GridLayout(4, 1, 10, 10));
        menu.setBorder(
                BorderFactory.createEmptyBorder(30, 40, 30, 40)
        );

        JButton btnKelolaDosen = new JButton("Kelola Akun Dosen");
        JButton btnKelolaMahasiswa = new JButton("Kelola Akun Mahasiswa");
        JButton btnKelolaMatkul = new JButton("Kelola Mata Kuliah");
        JButton btnPendaftaran = new JButton(
                "Pendaftaran Mahasiswa ke Mata Kuliah"
        );

        menu.add(btnKelolaDosen);
        menu.add(btnKelolaMahasiswa);
        menu.add(btnKelolaMatkul);
        menu.add(btnPendaftaran);

        // Tombol Logout
        JButton btnLogout = new JButton("Logout");
        btnLogout.addActionListener(e -> logout());

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footer.setBorder(
                BorderFactory.createEmptyBorder(5, 15, 10, 15)
        );
        footer.add(btnLogout);

        add(header, BorderLayout.NORTH);
        add(menu, BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);
    }

    private void logout() {
        int pilihan = JOptionPane.showConfirmDialog(
                this,
                "Apakah Anda yakin ingin logout?",
                "Konfirmasi Logout",
                JOptionPane.YES_NO_OPTION
        );

        if (pilihan == JOptionPane.YES_OPTION) {
            dispose();
            new LoginPage().setVisible(true);
        }
    }
}
