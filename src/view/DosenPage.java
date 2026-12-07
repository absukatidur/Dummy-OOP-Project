package view;

import model.Dosen;
import javax.swing.*;
import java.awt.*;

public class DosenPage extends JFrame {

    private Dosen dosen;

    public DosenPage(Dosen dosen) {
        this.dosen = dosen;

        setTitle("SiUjian - Dashboard Dosen");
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

        JLabel lblTitle = new JLabel("SiUjian - Dashboard Dosen");
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 22));

        JLabel lblWelcome = new JLabel(
                "Selamat datang, " + dosen.getNama()
        );
        lblWelcome.setForeground(Color.WHITE);
        lblWelcome.setFont(new Font("Arial", Font.PLAIN, 14));

        header.add(lblTitle, BorderLayout.WEST);
        header.add(lblWelcome, BorderLayout.EAST);

        // Menu
        JPanel menu = new JPanel(new GridLayout(3, 1, 10, 10));
        menu.setBorder(
                BorderFactory.createEmptyBorder(40, 40, 40, 40)
        );

        JButton btnMataKuliah = new JButton("Mata Kuliah Saya");
        JButton btnKelolaUjian = new JButton("Kelola Ujian");
        JButton btnKelolaSoal = new JButton("Kelola Soal");

        menu.add(btnMataKuliah);
        menu.add(btnKelolaUjian);
        menu.add(btnKelolaSoal);

        // Footer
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
