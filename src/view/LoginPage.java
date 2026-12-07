package view;

import dao.UserDAO;
import model.User;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class LoginPage extends JFrame {
    private final JTextField username = new JTextField();
    private final JPasswordField password = new JPasswordField();
    private final UserDAO userDAO = new UserDAO();
    private final Color navy = new Color(17,35,64);
    private final Color blue = new Color(37,99,235);

    public LoginPage() {
        setTitle("SiUjian | Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900,560);
        setMinimumSize(new Dimension(760,500));
        setLocationRelativeTo(null);
        setContentPane(createUI());
    }

    private JPanel createUI() {
        JPanel root = new JPanel(new GridLayout(1,2));
        JPanel left = new JPanel();
        left.setBackground(navy);
        left.setLayout(new BoxLayout(left,BoxLayout.Y_AXIS));
        left.setBorder(new EmptyBorder(65,48,50,42));
        JLabel logo=new JLabel("◈  SiUjian");
        logo.setFont(new Font("Segoe UI",Font.BOLD,34));logo.setForeground(Color.WHITE);
        JLabel headline=new JLabel("<html><div style='font-size:30px;font-weight:bold;color:white'>Ujian lebih<br>terarah dan<br>terorganisir.</div></html>");
        headline.setBorder(new EmptyBorder(65,0,20,0));
        JLabel desc=new JLabel("<html><div style='color:#C7D5E8;font-size:14px;line-height:1.6'>Platform ujian akademik untuk dosen dan mahasiswa.<br>Kelola kelas, susun soal, dan evaluasi hasil dalam satu aplikasi.</div></html>");
        left.add(logo);left.add(headline);left.add(desc);left.add(Box.createVerticalGlue());
        JLabel foot=new JLabel("SIUJIAN • DESKTOP APPLICATION");foot.setForeground(new Color(145,169,199));foot.setFont(new Font("Segoe UI",Font.BOLD,10));left.add(foot);

        JPanel right=new JPanel(new GridBagLayout());right.setBackground(new Color(247,249,253));
        JPanel form=new JPanel();form.setBackground(Color.WHITE);form.setLayout(new BoxLayout(form,BoxLayout.Y_AXIS));
        form.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(229,234,243)),new EmptyBorder(34,34,34,34)));
        form.setPreferredSize(new Dimension(340,370));
        JLabel title=new JLabel("Selamat datang");
        title.setFont(new Font("Segoe UI",Font.BOLD,25));title.setForeground(navy);
        JLabel subtitle=new JLabel("Masuk ke akun SiUjian kamu");
        subtitle.setFont(new Font("Segoe UI",Font.PLAIN,13));subtitle.setForeground(new Color(110,123,143));
        form.add(title);form.add(Box.createVerticalStrut(7));form.add(subtitle);form.add(Box.createVerticalStrut(28));
        form.add(fieldLabel("USERNAME"));username.setMaximumSize(new Dimension(300,42));styleField(username);form.add(username);
        form.add(Box.createVerticalStrut(17));form.add(fieldLabel("PASSWORD"));password.setMaximumSize(new Dimension(300,42));styleField(password);form.add(password);
        form.add(Box.createVerticalStrut(25));
        JButton login=new JButton("Masuk ke Dashboard");
        login.setMaximumSize(new Dimension(300,44));login.setBackground(blue);login.setForeground(Color.WHITE);
        login.setFont(new Font("Segoe UI",Font.BOLD,13));login.setFocusPainted(false);login.setBorderPainted(false);
        login.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        login.addActionListener(e->prosesLogin());password.addActionListener(e->prosesLogin());
        form.add(login);form.add(Box.createVerticalStrut(20));
        JLabel hint=new JLabel("<html><div style='text-align:center;color:#8995A8;font-size:10px'>Akses diberikan sesuai peran akun<br>Administrator • Dosen • Mahasiswa</div></html>");
        hint.setAlignmentX(Component.CENTER_ALIGNMENT);form.add(hint);
        right.add(form);
        root.add(left);root.add(right);return root;
    }
    private JLabel fieldLabel(String text){JLabel l=new JLabel(text);l.setFont(new Font("Segoe UI",Font.BOLD,10));l.setForeground(new Color(91,106,128));l.setBorder(new EmptyBorder(0,0,7,0));return l;}
    private void styleField(JTextField f){f.setFont(new Font("Segoe UI",Font.PLAIN,14));f.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(220,227,238)),new EmptyBorder(8,11,8,11)));f.setBackground(new Color(250,251,253));}
    private void prosesLogin(){
        String u=username.getText().trim(),p=new String(password.getPassword());
        if(u.isEmpty()||p.isEmpty()){JOptionPane.showMessageDialog(this,"Username dan password wajib diisi.");return;}
        User user=userDAO.login(u,p);
        if(user==null){JOptionPane.showMessageDialog(this,"Username atau password salah, atau database belum terhubung.","Login gagal",JOptionPane.ERROR_MESSAGE);return;}
        dispose();new AppUI(user).setVisible(true);
    }
}
