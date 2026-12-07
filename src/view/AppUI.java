package view;

import config.DatabaseConnection;
import java.awt.*;
import java.sql.*;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import model.User;

/**
 * SiUjian desktop application UI.
 * Semua operasi database menggunakan PreparedStatement.
 */
public class AppUI extends JFrame {
    private static final Color NAVY = new Color(17, 35, 64);
    private static final Color BLUE = new Color(37, 99, 235);
    private static final Color BG = new Color(243, 246, 251);
    private static final Color WHITE = Color.WHITE;
    private final User user;
    private JPanel contentPanel;

    public AppUI(User user) {
        this.user = user;
        setTitle("SiUjian | Sistem Informasi Ujian");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1000, 650));
        setSize(1120, 720);
        setLocationRelativeTo(null);
        setContentPane(buildShell());
    }

    private JPanel buildShell() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG);
        JPanel side = new JPanel();
        side.setBackground(NAVY);
        side.setPreferredSize(new Dimension(235, 0));
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBorder(new EmptyBorder(28, 18, 22, 18));
        JLabel brand = new JLabel("◈  SiUjian");
        brand.setForeground(WHITE);
        brand.setFont(new Font("Segoe UI", Font.BOLD, 27));
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);
        side.add(brand);
        JLabel sub = new JLabel("SISTEM INFORMASI UJIAN");
        sub.setForeground(new Color(164, 184, 212));
        sub.setFont(new Font("Segoe UI", Font.BOLD, 9));
        sub.setBorder(new EmptyBorder(8, 3, 35, 0));
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        side.add(sub);
        String role = user.getRole();
        String[] menus = role.equals("ADMIN")
            ? new String[]{"Dashboard","Kelola Dosen","Kelola Mahasiswa","Mata Kuliah","Pendaftaran"}
            : role.equals("DOSEN")
            ? new String[]{"Dashboard","Mata Kuliah Saya","Kelola Ujian","Kelola Soal","Hasil Ujian"}
            : new String[]{"Dashboard","Mata Kuliah Saya","Daftar Ujian","Riwayat Nilai"};
        for (String m : menus) {
            JButton b = navButton(m);
            b.addActionListener(e -> showPage(m));
            side.add(b);
            side.add(Box.createVerticalStrut(8));
        }
        side.add(Box.createVerticalGlue());
        JButton logout = navButton("Keluar Akun");
        logout.addActionListener(e -> {
            if (JOptionPane.showConfirmDialog(this,"Keluar dari akun?","Konfirmasi",
                    JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION) {
                dispose(); new LoginPage().setVisible(true);
            }
        });
        side.add(logout);

        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(BG);
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(WHITE);
        top.setBorder(new EmptyBorder(18, 28, 18, 28));
        JLabel title = new JLabel("Portal " + role.substring(0,1)+role.substring(1).toLowerCase());
        title.setFont(new Font("Segoe UI", Font.BOLD, 21));
        title.setForeground(NAVY);
        JLabel profile = new JLabel(user.getNama()+"   •   "+role);
        profile.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        profile.setForeground(new Color(91,105,126));
        top.add(title,BorderLayout.WEST); top.add(profile,BorderLayout.EAST);
        main.add(top,BorderLayout.NORTH);
        contentPanel = new JPanel(new BorderLayout());
        contentPanel.setName("content"); contentPanel.setBackground(BG);
        contentPanel.setBorder(new EmptyBorder(28,28,28,28));
        main.add(contentPanel,BorderLayout.CENTER);
        root.add(side,BorderLayout.WEST); root.add(main,BorderLayout.CENTER);
        showPage("Dashboard");
        return root;
    }

    private JButton navButton(String text) {
        JButton b = new JButton(text);
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.setMaximumSize(new Dimension(205,42));
        b.setPreferredSize(new Dimension(205,42));
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setForeground(new Color(231,238,248));
        b.setBackground(new Color(28,52,87));
        b.setFont(new Font("Segoe UI",Font.BOLD,13));
        b.setBorder(new EmptyBorder(0,14,0,8));
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private JPanel content() {
        return contentPanel;
    }

    private void showPage(String page) {
        JPanel c=content(); c.removeAll();
        JLabel heading=new JLabel(page);
        heading.setFont(new Font("Segoe UI",Font.BOLD,25)); heading.setForeground(NAVY);
        JPanel wrapper=new JPanel(new BorderLayout(0,18)); wrapper.setOpaque(false);
        wrapper.add(heading,BorderLayout.NORTH);
        if(page.equals("Dashboard")) wrapper.add(dashboard(),BorderLayout.CENTER);
        else if(page.equals("Kelola Dosen")) wrapper.add(userManager("DOSEN"),BorderLayout.CENTER);
        else if(page.equals("Kelola Mahasiswa")) wrapper.add(userManager("MAHASISWA"),BorderLayout.CENTER);
        else if(page.equals("Mata Kuliah") || page.equals("Mata Kuliah Saya"))
            wrapper.add(user.getRole().equals("MAHASISWA") ? studentCourses() :
                courseManager(user.getRole().equals("DOSEN")),BorderLayout.CENTER);
        else if(page.equals("Pendaftaran")) wrapper.add(enrollmentManager(),BorderLayout.CENTER);
        else if(page.equals("Kelola Ujian")) wrapper.add(quizManager(),BorderLayout.CENTER);
        else if(page.equals("Kelola Soal")) wrapper.add(questionManager(),BorderLayout.CENTER);
        else if(page.equals("Daftar Ujian")) wrapper.add(studentQuizList(),BorderLayout.CENTER);
        else if(page.equals("Riwayat Nilai") || page.equals("Hasil Ujian"))
            wrapper.add(historyPage(),BorderLayout.CENTER);
        c.add(wrapper,BorderLayout.CENTER); c.revalidate(); c.repaint();
    }

    private JPanel dashboard() {
        JPanel p=new JPanel(new BorderLayout(0,20)); p.setOpaque(false);
        JPanel hero=new JPanel(new BorderLayout()); hero.setBackground(NAVY);
        hero.setBorder(new EmptyBorder(28,30,28,30));
        JLabel welcome=new JLabel("<html><div style='color:#9DB7D8;font-size:12px'>SELAMAT DATANG</div>"
            +"<div style='color:white;font-size:25px;font-weight:bold;margin-top:8px'>Halo, "+html(user.getNama())+"!</div>"
            +"<div style='color:#D6E1F0;font-size:13px;margin-top:8px'>Kelola aktivitas akademik dan ujianmu melalui SiUjian.</div></html>");
        hero.add(welcome,BorderLayout.CENTER); p.add(hero,BorderLayout.NORTH);
        JPanel cards=new JPanel(new GridLayout(1,3,16,16)); cards.setOpaque(false);
        String[][] stats=user.getRole().equals("ADMIN")
            ? new String[][]{{"Dosen","SELECT COUNT(*) FROM dosen"},{"Mahasiswa","SELECT COUNT(*) FROM mahasiswa"},{"Mata Kuliah","SELECT COUNT(*) FROM mata_kuliah"}}
            : user.getRole().equals("DOSEN")
            ? new String[][]{{"Mata Kuliah","SELECT COUNT(*) FROM mata_kuliah WHERE id_dosen="+user.getIdUser()},{"Ujian","SELECT COUNT(*) FROM quizzes q JOIN mata_kuliah m ON q.id_matkul=m.id_matkul WHERE m.id_dosen="+user.getIdUser()},{"Soal","SELECT COUNT(*) FROM questions q JOIN quizzes z ON q.id_quiz=z.id_quiz JOIN mata_kuliah m ON z.id_matkul=m.id_matkul WHERE m.id_dosen="+user.getIdUser()}}
            : new String[][]{{"Mata Kuliah","SELECT COUNT(*) FROM mahasiswa_matkul WHERE id_mahasiswa="+user.getIdUser()},{"Ujian Aktif","SELECT COUNT(*) FROM quizzes q JOIN mahasiswa_matkul mm ON q.id_matkul=mm.id_matkul WHERE mm.id_mahasiswa="+user.getIdUser()+" AND q.status='PUBLISHED'"},{"Ujian Selesai","SELECT COUNT(*) FROM attempts WHERE id_mahasiswa="+user.getIdUser()+" AND status<>'IN_PROGRESS'"}};
        for(String[] s:stats) cards.add(statCard(s[0],scalar(s[1])));
        p.add(cards,BorderLayout.CENTER);
        return p;
    }

    private JPanel statCard(String name,long value) {
        JPanel card=new JPanel(new BorderLayout(0,10)); card.setBackground(WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(225,231,240)),
            new EmptyBorder(22,22,22,22)));
        JLabel n=new JLabel(name); n.setForeground(new Color(105,119,140)); n.setFont(new Font("Segoe UI",Font.BOLD,14));
        JLabel v=new JLabel(String.valueOf(value)); v.setForeground(BLUE); v.setFont(new Font("Segoe UI",Font.BOLD,34));
        card.add(n,BorderLayout.NORTH); card.add(v,BorderLayout.CENTER); return card;
    }

    private JPanel panelWithTable(JTable table, JPanel actions) {
        JPanel p=new JPanel(new BorderLayout(0,12)); p.setOpaque(false);
        table.setRowHeight(30); table.setFont(new Font("Segoe UI",Font.PLAIN,13));
        table.getTableHeader().setFont(new Font("Segoe UI",Font.BOLD,12));
        table.getTableHeader().setBackground(new Color(230,237,247));
        JScrollPane scroll=new JScrollPane(table); scroll.setBorder(BorderFactory.createLineBorder(new Color(222,229,239)));
        p.add(actions,BorderLayout.NORTH); p.add(scroll,BorderLayout.CENTER); return p;
    }
    private DefaultTableModel model(String... cols) { return new DefaultTableModel(cols,0){public boolean isCellEditable(int r,int c){return false;}}; }
    private JTable table(DefaultTableModel m){return new JTable(m);}
    private JPanel actions(JButton... buttons) {
        JPanel p=new JPanel(new FlowLayout(FlowLayout.LEFT,8,0)); p.setOpaque(false);
        for(JButton b:buttons){b.setFont(new Font("Segoe UI",Font.BOLD,12)); b.setFocusPainted(false); b.setBackground(BLUE); b.setForeground(WHITE); b.setBorder(new EmptyBorder(9,15,9,15));p.add(b);} return p;
    }
    private JButton btn(String s){return new JButton(s);}
    private void msg(String s){JOptionPane.showMessageDialog(this,s);}
    private String input(String label,String initial){return (String)JOptionPane.showInputDialog(this,label,"Form Data",JOptionPane.PLAIN_MESSAGE,null,null,initial==null?"":initial);}
    private int selectedId(JTable t){int r=t.getSelectedRow(); if(r<0){msg("Pilih data pada tabel terlebih dahulu.");return -1;}return Integer.parseInt(t.getValueAt(r,0).toString());}

    private JPanel userManager(String role) {
        DefaultTableModel m=model("ID","Nama","Username"); JTable t=table(m); loadUsers(m,role);
        JButton add=btn("＋ Tambah"), edit=btn("✎ Ubah"), del=btn("Hapus"), refresh=btn("Muat Ulang");
        add.addActionListener(e->{
            JTextField n=new JTextField(),u=new JTextField();JPasswordField pw=new JPasswordField();
            Object[] f={"Nama",n,"Username",u,"Password",pw};
            if(JOptionPane.showConfirmDialog(this,f,"Tambah "+role,JOptionPane.OK_CANCEL_OPTION)==0){
                if(n.getText().isBlank()||u.getText().isBlank()||pw.getPassword().length==0){msg("Semua kolom wajib diisi.");return;}
                if(createAccount(role,n.getText().trim(),u.getText().trim(),new String(pw.getPassword()))) loadUsers(m,role);
                else msg("Gagal menambah akun. Pastikan username belum digunakan.");
            }
        });
        edit.addActionListener(e->{int id=selectedId(t);if(id<0)return;String n=input("Nama baru:",t.getValueAt(t.getSelectedRow(),1).toString());if(n!=null&&!n.isBlank()){exec("UPDATE users SET nama=? WHERE id_user=?",n,id);loadUsers(m,role);}});
        del.addActionListener(e->{int id=selectedId(t);if(id<0)return;if(JOptionPane.showConfirmDialog(this,"Hapus akun ini? Data terkait juga dapat terhapus.","Konfirmasi",JOptionPane.YES_NO_OPTION)==0){deleteAccount(role,id);loadUsers(m,role);}});
        refresh.addActionListener(e->loadUsers(m,role));
        return panelWithTable(t,actions(add,edit,del,refresh));
    }
    private boolean createAccount(String role,String nama,String username,String password){
        try(Connection c=DatabaseConnection.getConnection()){
            if(c==null)return false;
            c.setAutoCommit(false);
            try{
                int id;
                try(PreparedStatement p=c.prepareStatement("INSERT INTO users(nama,username,password) VALUES(?,?,?)",Statement.RETURN_GENERATED_KEYS)){
                    p.setString(1,nama);p.setString(2,username);p.setString(3,password);p.executeUpdate();
                    try(ResultSet r=p.getGeneratedKeys()){if(!r.next())throw new SQLException("ID user tidak ditemukan");id=r.getInt(1);}
                }
                try(PreparedStatement p=c.prepareStatement("INSERT INTO "+role.toLowerCase()+"(id_user) VALUES(?)")){
                    p.setInt(1,id);p.executeUpdate();
                }
                c.commit();return true;
            }catch(Exception e){c.rollback();throw e;}
        }catch(Exception e){e.printStackTrace();return false;}
    }

    private void deleteAccount(String role,int id){
        if(role.equals("DOSEN")){
            List<Integer> ids=new ArrayList<>();
            query("SELECT id_matkul FROM mata_kuliah WHERE id_dosen="+id,rs->ids.add(rs.getInt(1)));
            for(int courseId:ids){
                List<Integer> quizzes=new ArrayList<>();
                query("SELECT id_quiz FROM quizzes WHERE id_matkul="+courseId,rs->quizzes.add(rs.getInt(1)));
                for(int quizId:quizzes) deleteQuiz(quizId);
                exec("DELETE FROM mahasiswa_matkul WHERE id_matkul=?",courseId);
                exec("DELETE FROM mata_kuliah WHERE id_matkul=?",courseId);
            }
        }
        exec("DELETE FROM users WHERE id_user=?",id);
    }

    private void loadUsers(DefaultTableModel m,String role){m.setRowCount(0);query("SELECT u.id_user,u.nama,u.username FROM users u JOIN "+role.toLowerCase()+" r ON r.id_user=u.id_user ORDER BY u.nama",rs->{m.addRow(new Object[]{rs.getInt(1),rs.getString(2),rs.getString(3)});});}

    private JPanel courseManager(boolean lecturerOnly) {
        DefaultTableModel m=model("ID","Kode","Mata Kuliah","ID Dosen","Nama Dosen");
        JTable t=table(m); loadCourses(m,lecturerOnly);
        JButton add=btn("＋ Tambah"),edit=btn("✎ Ubah"),del=btn("Hapus"),refresh=btn("Muat Ulang");
        add.setVisible(!lecturerOnly);edit.setVisible(!lecturerOnly);del.setVisible(!lecturerOnly);
        add.addActionListener(e->courseForm(null,m,lecturerOnly));
        edit.addActionListener(e->{int id=selectedId(t);if(id>=0)courseForm(id,m,lecturerOnly);});
        del.addActionListener(e->{int id=selectedId(t);if(id>=0&&JOptionPane.showConfirmDialog(this,"Hapus mata kuliah?","Konfirmasi",0)==0){exec("DELETE FROM mata_kuliah WHERE id_matkul=?",id);loadCourses(m,lecturerOnly);}});
        refresh.addActionListener(e->loadCourses(m,lecturerOnly));
        return panelWithTable(t,actions(add,edit,del,refresh));
    }
    private void loadCourses(DefaultTableModel m,boolean own){m.setRowCount(0);String sql="SELECT c.id_matkul,c.kode_matkul,c.nama_matkul,c.id_dosen,u.nama FROM mata_kuliah c JOIN users u ON c.id_dosen=u.id_user "+(own?"WHERE c.id_dosen="+user.getIdUser():"")+" ORDER BY c.nama_matkul";query(sql,rs->{m.addRow(new Object[]{rs.getInt(1),rs.getString(2),rs.getString(3),rs.getInt(4),rs.getString(5)});});}
    private void courseForm(Integer id,DefaultTableModel m,boolean own){
        JTextField kode=new JTextField(),nama=new JTextField(); JComboBox<Item> dosen=new JComboBox<>();
        query("SELECT d.id_user,u.nama FROM dosen d JOIN users u ON d.id_user=u.id_user ORDER BY u.nama",rs->dosen.addItem(new Item(rs.getInt(1),rs.getString(2))));
        if(id!=null)query("SELECT * FROM mata_kuliah WHERE id_matkul="+id,rs->{kode.setText(rs.getString("kode_matkul"));nama.setText(rs.getString("nama_matkul"));select(dosen,rs.getInt("id_dosen"));});
        Object[] fields=own?new Object[]{"Kode",kode,"Nama Mata Kuliah",nama}:new Object[]{"Kode",kode,"Nama Mata Kuliah",nama,"Dosen",dosen};
        if(JOptionPane.showConfirmDialog(this,fields,id==null?"Tambah Mata Kuliah":"Ubah Mata Kuliah",0)==0){
            if(kode.getText().isBlank()||nama.getText().isBlank()){msg("Data wajib diisi.");return;}
            int did=own?user.getIdUser():dosen.getSelectedItem()==null?-1:((Item)dosen.getSelectedItem()).id;
            if(did<0){msg("Tambahkan akun dosen terlebih dahulu.");return;}
            if(id==null)exec("INSERT INTO mata_kuliah(id_dosen,kode_matkul,nama_matkul) VALUES(?,?,?)",did,kode.getText().trim(),nama.getText().trim());
            else exec("UPDATE mata_kuliah SET id_dosen=?,kode_matkul=?,nama_matkul=? WHERE id_matkul=?",did,kode.getText().trim(),nama.getText().trim(),id);
            loadCourses(m,own);
        }
    }

    private JPanel studentCourses(){
        DefaultTableModel m=model("Kode","Mata Kuliah","Nama Dosen");
        JTable t=table(m);
        query("SELECT c.kode_matkul,c.nama_matkul,u.nama FROM mahasiswa_matkul mm JOIN mata_kuliah c ON c.id_matkul=mm.id_matkul JOIN users u ON u.id_user=c.id_dosen WHERE mm.id_mahasiswa="+user.getIdUser()+" ORDER BY c.nama_matkul",
            rs->m.addRow(new Object[]{rs.getString(1),rs.getString(2),rs.getString(3)}));
        return panelWithTable(t,new JPanel(new FlowLayout(FlowLayout.LEFT)));
    }

    private JPanel enrollmentManager() {
    DefaultTableModel m = model(
        "ID Mahasiswa",
        "Mahasiswa",
        "Mata Kuliah",
        "Kode",
        "ID Matkul"
    );

    JTable t = table(m);
    loadEnroll(m);

    JComboBox<Item> students = new JComboBox<>();
    JComboBox<Item> courses = new JComboBox<>();

    students.setPreferredSize(new Dimension(190, 34));
    courses.setPreferredSize(new Dimension(215, 34));

    students.setMaximumRowCount(10);
    courses.setMaximumRowCount(10);

    // Muat data mahasiswa dan mata kuliah
    loadEnrollmentOptions(students, courses);

    JButton add = btn("＋ Daftarkan");
    JButton del = btn("Hapus Pendaftaran");
    JButton refresh = btn("Muat Ulang");

    // Tombol daftarkan mahasiswa
    add.addActionListener(e -> {
        Item selectedStudent = (Item) students.getSelectedItem();
        Item selectedCourse = (Item) courses.getSelectedItem();

        if (selectedStudent == null) {
            msg("Pilih mahasiswa terlebih dahulu.");
            return;
        }

        if (selectedCourse == null) {
            msg("Mata kuliah belum tersedia. Periksa data mata kuliah.");
            return;
        }

        int result = exec(
            "INSERT IGNORE INTO mahasiswa_matkul(id_mahasiswa, id_matkul) VALUES (?, ?)",
            selectedStudent.id,
            selectedCourse.id
        );

        if (result > 0) {
            msg("Mahasiswa berhasil didaftarkan ke mata kuliah.");
            loadEnroll(m);
        } else if (result == 0) {
            msg("Mahasiswa sudah terdaftar pada mata kuliah tersebut.");
        } else {
            msg("Pendaftaran gagal. Periksa koneksi dan database.");
        }
    });

    // Tombol hapus pendaftaran
    del.addActionListener(e -> {
        int row = t.getSelectedRow();

        if (row < 0) {
            msg("Pilih data pendaftaran pada tabel terlebih dahulu.");
            return;
        }

        int idMahasiswa = Integer.parseInt(
            t.getValueAt(row, 0).toString()
        );

        int idMatkul = Integer.parseInt(
            t.getValueAt(row, 4).toString()
        );

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Hapus pendaftaran mahasiswa ini?",
            "Konfirmasi",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            int result = exec(
                "DELETE FROM mahasiswa_matkul WHERE id_mahasiswa = ? AND id_matkul = ?",
                idMahasiswa,
                idMatkul
            );

            if (result > 0) {
                msg("Pendaftaran berhasil dihapus.");
                loadEnroll(m);
            } else {
                msg("Gagal menghapus pendaftaran.");
            }
        }
    });

    // Muat ulang tabel dan dropdown
    refresh.addActionListener(e -> {
        loadEnrollmentOptions(students, courses);
        loadEnroll(m);
    });

    JPanel top = actions(add, del, refresh);

    top.add(new JLabel("Mahasiswa:"));
    top.add(students);

    top.add(new JLabel("Mata Kuliah:"));
    top.add(courses);

    return panelWithTable(t, top);
}

    private void loadEnrollmentOptions(
    JComboBox<Item> students,
    JComboBox<Item> courses
) {
    students.removeAllItems();
    courses.removeAllItems();

    // Memuat mahasiswa
    String studentSQL = """
        SELECT m.id_user, u.nama
        FROM mahasiswa m
        JOIN users u ON u.id_user = m.id_user
        ORDER BY u.nama
    """;

    // Memuat mata kuliah
    String courseSQL = """
        SELECT id_matkul, kode_matkul, nama_matkul
        FROM mata_kuliah
        ORDER BY nama_matkul
    """;

    try (Connection conn = DatabaseConnection.getConnection()) {

        // Dropdown mahasiswa
        try (
            PreparedStatement ps = conn.prepareStatement(studentSQL);
            ResultSet rs = ps.executeQuery()
        ) {
            while (rs.next()) {
                students.addItem(
                    new Item(
                        rs.getInt("id_user"),
                        rs.getString("nama")
                    )
                );
            }
        }

        // Dropdown mata kuliah
        try (
            PreparedStatement ps = conn.prepareStatement(courseSQL);
            ResultSet rs = ps.executeQuery()
        ) {
            while (rs.next()) {
                int id = rs.getInt("id_matkul");

                String kode = rs.getString("kode_matkul");
                String nama = rs.getString("nama_matkul");

                courses.addItem(
                    new Item(id, kode + " - " + nama)
                );
            }
        }

        if (students.getItemCount() == 0) {
            System.out.println("Belum ada data mahasiswa.");
        }

        if (courses.getItemCount() == 0) {
            System.out.println("Belum ada data mata kuliah.");
        }

    } catch (SQLException e) {
        e.printStackTrace();

        msg(
            "Gagal memuat data pendaftaran.\n" +
            "Periksa koneksi database dan tabel mahasiswa/mata_kuliah.\n\n" +
            e.getMessage()
        );
    }
    }   

    private void loadEnroll(DefaultTableModel m){m.setRowCount(0);query("SELECT mm.id_mahasiswa,u.nama,c.nama_matkul,c.id_matkul,c.kode_matkul FROM mahasiswa_matkul mm JOIN users u ON u.id_user=mm.id_mahasiswa JOIN mata_kuliah c ON c.id_matkul=mm.id_matkul ORDER BY u.nama",rs->m.addRow(new Object[]{rs.getInt(1),rs.getString(2),rs.getString(3),rs.getString(5),rs.getInt(4)}));}

    private JPanel quizManager(){
        DefaultTableModel m=model("ID","Mata Kuliah","Judul Ujian","Durasi (menit)","Status","ID Matkul");JTable t=table(m);loadQuizzes(m,true);
        JButton add=btn("＋ Buat Ujian"),edit=btn("✎ Ubah"),publish=btn("Publikasikan / Draft"),del=btn("Hapus"),refresh=btn("Muat Ulang");
        add.addActionListener(e->quizForm(null,m));edit.addActionListener(e->{int id=selectedId(t);if(id>=0)quizForm(id,m);});
        publish.addActionListener(e->{
            int id=selectedId(t);
            if(id<0)return;
            String current=t.getValueAt(t.getSelectedRow(),4).toString();
            String next=current.equals("DRAFT")?"PUBLISHED":"DRAFT";
            if(next.equals("PUBLISHED") && scalar("SELECT COUNT(*) FROM questions WHERE id_quiz="+id)==0){
                msg("Ujian belum dapat dipublikasikan karena belum memiliki soal.");
                return;
            }
            if(exec("UPDATE quizzes SET status=? WHERE id_quiz=?",next,id)>0)loadQuizzes(m,true);
        });
        del.addActionListener(e->{int id=selectedId(t);if(id>=0&&JOptionPane.showConfirmDialog(this,"Hapus ujian beserta soal dan riwayat terkait?","Konfirmasi",0)==0){deleteQuiz(id);loadQuizzes(m,true);}});
        refresh.addActionListener(e->loadQuizzes(m,true));
        return panelWithTable(t,actions(add,edit,publish,del,refresh));
    }
    private void loadQuizzes(DefaultTableModel m,boolean own){m.setRowCount(0);String sql="SELECT q.id_quiz,c.nama_matkul,q.judul,q.durasi,q.status,q.id_matkul FROM quizzes q JOIN mata_kuliah c ON c.id_matkul=q.id_matkul "+(own?"WHERE c.id_dosen="+user.getIdUser():"")+" ORDER BY q.id_quiz DESC";query(sql,rs->m.addRow(new Object[]{rs.getInt(1),rs.getString(2),rs.getString(3),rs.getInt(4),rs.getString(5),rs.getInt(6)}));}
    private void quizForm(Integer id,DefaultTableModel m){
        JComboBox<Item> course=new JComboBox<>();query("SELECT id_matkul,nama_matkul FROM mata_kuliah WHERE id_dosen="+user.getIdUser(),rs->course.addItem(new Item(rs.getInt(1),rs.getString(2))));
        JTextField title=new JTextField(),desc=new JTextField(),duration=new JTextField("60");String status="DRAFT";
        if(id!=null)query("SELECT * FROM quizzes WHERE id_quiz="+id,rs->{title.setText(rs.getString("judul"));desc.setText(rs.getString("deskripsi"));duration.setText(""+rs.getInt("durasi"));select(course,rs.getInt("id_matkul"));});
        Object[] f={"Mata Kuliah",course,"Judul",title,"Deskripsi",desc,"Durasi (menit)",duration};
        if(JOptionPane.showConfirmDialog(this,f,id==null?"Buat Ujian":"Ubah Ujian",0)==0){
            try{int d=Integer.parseInt(duration.getText());if(d<1||title.getText().isBlank()||course.getSelectedItem()==null)throw new Exception();int cid=((Item)course.getSelectedItem()).id;
                if(id==null)exec("INSERT INTO quizzes(id_matkul,judul,deskripsi,durasi,status) VALUES(?,?,?,?,?)",cid,title.getText().trim(),desc.getText().trim(),d,"DRAFT");
                else exec("UPDATE quizzes SET id_matkul=?,judul=?,deskripsi=?,durasi=? WHERE id_quiz=?",cid,title.getText().trim(),desc.getText().trim(),d,id);
                loadQuizzes(m,true);
            }catch(Exception ex){msg("Pastikan mata kuliah dipilih, judul diisi, dan durasi berupa angka positif.");}
        }
    }
    private void deleteQuiz(int id){exec("DELETE a FROM answers a JOIN attempts t ON a.id_attempt=t.id_attempt WHERE t.id_quiz=?",id);exec("DELETE FROM attempts WHERE id_quiz=?",id);exec("DELETE qo FROM question_options qo JOIN questions q ON q.id_question=qo.id_question WHERE q.id_quiz=?",id);exec("DELETE FROM questions WHERE id_quiz=?",id);exec("DELETE FROM quizzes WHERE id_quiz=?",id);}

    private JPanel questionManager(){
        DefaultTableModel m=model("ID Soal","Ujian","Pertanyaan","Tipe","ID Ujian");JTable t=table(m);loadQuestions(m);
        JButton add=btn("＋ Tambah Soal"),edit=btn("✎ Ubah Pertanyaan"),del=btn("Hapus"),refresh=btn("Muat Ulang");
        add.addActionListener(e->addQuestion(m));edit.addActionListener(e->{int id=selectedId(t);if(id>=0){String q=input("Pertanyaan baru:",t.getValueAt(t.getSelectedRow(),2).toString());if(q!=null&&!q.isBlank()){exec("UPDATE questions SET pertanyaan=? WHERE id_question=?",q,id);loadQuestions(m);}}});
        del.addActionListener(e->{
            int id=selectedId(t);
            if(id<0)return;
            int quizId=Integer.parseInt(t.getValueAt(t.getSelectedRow(),4).toString());
            if(scalar("SELECT COUNT(*) FROM attempts WHERE id_quiz="+quizId)>0){
                msg("Soal tidak dapat dihapus karena ujian sudah pernah dikerjakan mahasiswa. Riwayat nilai harus tetap konsisten.");
                return;
            }
            if(JOptionPane.showConfirmDialog(this,"Hapus soal beserta pilihan jawabannya?","Konfirmasi",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION){
                exec("DELETE FROM question_options WHERE id_question=?",id);
                if(exec("DELETE FROM questions WHERE id_question=?",id)>0)loadQuestions(m);
            }
        });
        refresh.addActionListener(e->loadQuestions(m));
        return panelWithTable(t,actions(add,edit,del,refresh));
    }
    private void loadQuestions(DefaultTableModel m){m.setRowCount(0);query("SELECT q.id_question,z.judul,q.pertanyaan,q.tipe_soal,q.id_quiz FROM questions q JOIN quizzes z ON z.id_quiz=q.id_quiz JOIN mata_kuliah c ON c.id_matkul=z.id_matkul WHERE c.id_dosen="+user.getIdUser()+" ORDER BY q.id_question",rs->m.addRow(new Object[]{rs.getInt(1),rs.getString(2),rs.getString(3),rs.getString(4),rs.getInt(5)}));}
    private void addQuestion(DefaultTableModel m){
        JComboBox<Item> quiz=new JComboBox<>();query("SELECT q.id_quiz,CONCAT(c.nama_matkul,' - ',q.judul) FROM quizzes q JOIN mata_kuliah c ON c.id_matkul=q.id_matkul WHERE c.id_dosen="+user.getIdUser(),rs->quiz.addItem(new Item(rs.getInt(1),rs.getString(2))));
        JTextField question=new JTextField();JComboBox<String> type=new JComboBox<>(new String[]{"PILIHAN_GANDA","BENAR_SALAH"});
        JTextField[] opts={new JTextField(),new JTextField(),new JTextField(),new JTextField()};
        JComboBox<String> correct=new JComboBox<>(new String[]{"A","B","C","D"});
        JPanel fields=new JPanel(new GridLayout(0,2,6,6));fields.add(new JLabel("Ujian"));fields.add(quiz);fields.add(new JLabel("Jenis soal"));fields.add(type);fields.add(new JLabel("Pertanyaan"));fields.add(question);
        for(int i=0;i<4;i++){fields.add(new JLabel("Pilihan "+(char)('A'+i)));fields.add(opts[i]);}
        fields.add(new JLabel("Kunci jawaban"));fields.add(correct);
        type.addActionListener(e->{boolean pg=type.getSelectedIndex()==0;for(JTextField o:opts)o.setEnabled(pg);correct.setEnabled(pg);});
        if(JOptionPane.showConfirmDialog(this,fields,"Tambah Soal",0)==0){
            if(quiz.getSelectedItem()==null||question.getText().isBlank()){msg("Pilih ujian dan isi pertanyaan.");return;}
            int qid=((Item)quiz.getSelectedItem()).id;
            if(type.getSelectedIndex()==1){
                String ans=(String)JOptionPane.showInputDialog(this,"Kunci jawaban","Benar/Salah",JOptionPane.PLAIN_MESSAGE,null,new String[]{"Benar","Salah"},"Benar");
                if(ans==null)return;
                insertQuestion(qid,question.getText(),"BENAR_SALAH",Arrays.asList("Benar","Salah"),ans.equals("Benar")?0:1);
            } else {
                List<String> values=new ArrayList<>();for(JTextField o:opts){if(o.getText().isBlank()){msg("Isi keempat pilihan jawaban.");return;}values.add(o.getText().trim());}
                insertQuestion(qid,question.getText(),"PILIHAN_GANDA",values,correct.getSelectedIndex());
            }
            loadQuestions(m);
        }
    }
    private void insertQuestion(int quiz,String text,String type,List<String> opts,int correct){
        try(Connection c=DatabaseConnection.getConnection()){
            c.setAutoCommit(false);
            try(PreparedStatement p=c.prepareStatement("INSERT INTO questions(id_quiz,pertanyaan,tipe_soal) VALUES(?,?,?)",Statement.RETURN_GENERATED_KEYS)){
                p.setInt(1,quiz);p.setString(2,text);p.setString(3,type);p.executeUpdate();
                try(ResultSet r=p.getGeneratedKeys()){r.next();int qid=r.getInt(1);
                    try(PreparedStatement o=c.prepareStatement("INSERT INTO question_options(id_question,teks_pilihan,is_correct) VALUES(?,?,?)")){
                        for(int i=0;i<opts.size();i++){o.setInt(1,qid);o.setString(2,opts.get(i));o.setBoolean(3,i==correct);o.addBatch();}o.executeBatch();
                    }
                }c.commit();
            }catch(Exception e){c.rollback();throw e;}
        }catch(Exception e){msg("Gagal menyimpan soal: "+e.getMessage());}
    }

    private JPanel studentQuizList(){
        DefaultTableModel m=model("ID","Mata Kuliah","Ujian","Durasi","Status");JTable t=table(m);
        loadStudentQuizzes(m);
        JButton start=btn("Mulai Ujian"),refresh=btn("Muat Ulang");
        start.addActionListener(e->{int id=selectedId(t);if(id>=0){if(!t.getValueAt(t.getSelectedRow(),4).equals("PUBLISHED")){msg("Ujian belum dipublikasikan.");return;}startExam(id);loadStudentQuizzes(m);}});
        refresh.addActionListener(e->loadStudentQuizzes(m));
        return panelWithTable(t,actions(start,refresh));
    }
    private void loadStudentQuizzes(DefaultTableModel m){m.setRowCount(0);query("SELECT q.id_quiz,c.nama_matkul,q.judul,q.durasi,q.status FROM quizzes q JOIN mata_kuliah c ON c.id_matkul=q.id_matkul JOIN mahasiswa_matkul mm ON mm.id_matkul=c.id_matkul WHERE mm.id_mahasiswa="+user.getIdUser()+" ORDER BY q.id_quiz DESC",rs->m.addRow(new Object[]{rs.getInt(1),rs.getString(2),rs.getString(3),rs.getInt(4),rs.getString(5)}));}
    private void startExam(int quizId){
        if(scalar("SELECT COUNT(*) FROM attempts WHERE id_mahasiswa="+user.getIdUser()+" AND id_quiz="+quizId)>0){msg("Ujian ini sudah pernah dikerjakan. Setiap mahasiswa hanya dapat mengerjakan satu kali.");return;}
        int duration=(int)scalar("SELECT durasi FROM quizzes WHERE id_quiz="+quizId);
        List<ExamQuestion> qs=new ArrayList<>();
        query("SELECT id_question,pertanyaan FROM questions WHERE id_quiz="+quizId,rs->{
            ExamQuestion q=new ExamQuestion(rs.getInt(1),rs.getString(2));
            query("SELECT id_option,teks_pilihan FROM question_options WHERE id_question="+q.id,op->q.options.add(new Opt(op.getInt(1),op.getString(2))));
            qs.add(q);
        });
        if(qs.isEmpty()){msg("Ujian belum memiliki soal.");return;}
        int attemptId;
        try{attemptId=insertAttempt(quizId,duration);}catch(Exception ex){msg("Gagal memulai ujian: "+ex.getMessage());return;}
        JDialog d=new JDialog(this,"Ujian Berlangsung",true);
        d.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
        d.setSize(760,650);d.setLocationRelativeTo(this);d.setLayout(new BorderLayout(12,12));
        JLabel timer=new JLabel("",SwingConstants.CENTER);timer.setFont(new Font("Segoe UI",Font.BOLD,20));timer.setForeground(new Color(220,65,65));timer.setBorder(new EmptyBorder(12,8,0,8));d.add(timer,BorderLayout.NORTH);
        JPanel body=new JPanel();body.setLayout(new BoxLayout(body,BoxLayout.Y_AXIS));body.setBorder(new EmptyBorder(15,22,15,22));
        Map<Integer,Integer> answers=new LinkedHashMap<>();
        for(int i=0;i<qs.size();i++){
            ExamQuestion q=qs.get(i);JPanel block=new JPanel();block.setLayout(new BoxLayout(block,BoxLayout.Y_AXIS));block.setBorder(new EmptyBorder(8,0,16,0));
            JLabel label=new JLabel("<html><b>"+(i+1)+". "+html(q.text)+"</b></html>");block.add(label);
            ButtonGroup group=new ButtonGroup();
            for(Opt o:q.options){JRadioButton rb=new JRadioButton(o.text);rb.setOpaque(false);group.add(rb);block.add(rb);rb.addActionListener(ev->answers.put(q.id,o.id));}
            body.add(block);
        }
        JScrollPane scroll=new JScrollPane(body);d.add(scroll,BorderLayout.CENTER);
        JButton submit=btn("Kumpulkan Jawaban");JPanel foot=new JPanel();foot.add(submit);d.add(foot,BorderLayout.SOUTH);
        final int[] left={duration*60};
        final boolean[] finished={false};
        final boolean[] timeExpired={false};
        javax.swing.Timer clock=new javax.swing.Timer(1000,e->{
            left[0]--;
            timer.setText("Sisa waktu: "+(left[0]/60)+" menit "+(left[0]%60)+" detik");
        });
        timer.setText("Sisa waktu: "+duration+" menit");
        Runnable collectAnswers=()->{
            if(finished[0])return;
            clock.stop();
            if(finishExam(attemptId,qs,answers,timeExpired[0])){
                finished[0]=true;
                d.dispose();
                msg(timeExpired[0] ? "Waktu habis. Jawaban berhasil dikumpulkan otomatis." : "Ujian berhasil dikumpulkan.");
            }
        };
        // Ketika waktu habis, hentikan timer dan tetap izinkan percobaan penyimpanan ulang jika database bermasalah.
        clock.addActionListener(e->{
            if(left[0]<=0&&!finished[0]&&!timeExpired[0]){
                timeExpired[0]=true;
                clock.stop();
                timer.setText("Waktu habis. Jawaban siap dikumpulkan.");
                collectAnswers.run();
            }
        });
        clock.start();
        submit.addActionListener(e->{
            if(JOptionPane.showConfirmDialog(d,"Kumpulkan jawaban sekarang?","Konfirmasi",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION){
                collectAnswers.run();
            }
        });
        d.addWindowListener(new java.awt.event.WindowAdapter(){
            @Override public void windowClosing(java.awt.event.WindowEvent e){
                int choice=JOptionPane.showConfirmDialog(d,
                    "Jika keluar sekarang, jawaban akan langsung dikumpulkan. Lanjutkan?",
                    "Keluar dari ujian",JOptionPane.YES_NO_OPTION);
                if(choice==JOptionPane.YES_OPTION)collectAnswers.run();
            }
        });
        d.setVisible(true);
        clock.stop();
    }
    private int insertAttempt(int quiz,int duration)throws SQLException{
        try(Connection c=DatabaseConnection.getConnection();PreparedStatement p=c.prepareStatement("INSERT INTO attempts(id_mahasiswa,id_quiz,waktu_mulai,batas_waktu,status) VALUES(?,?,NOW(),DATE_ADD(NOW(),INTERVAL ? MINUTE),'IN_PROGRESS')",Statement.RETURN_GENERATED_KEYS)){
            p.setInt(1,user.getIdUser());p.setInt(2,quiz);p.setInt(3,duration);p.executeUpdate();try(ResultSet r=p.getGeneratedKeys()){r.next();return r.getInt(1);}
        }
    }
    private boolean finishExam(int attempt,List<ExamQuestion> qs,Map<Integer,Integer> answers,boolean timeUp){
        String status = timeUp ? "TIME_UP" : "SUBMITTED";
        try (Connection c = DatabaseConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                // Pastikan attempt masih berjalan dan ambil ujian yang sedang dikerjakan.
                int quizId;
                try (PreparedStatement p = c.prepareStatement(
                        "SELECT id_quiz FROM attempts WHERE id_attempt=? AND status='IN_PROGRESS' FOR UPDATE")) {
                    p.setInt(1, attempt);
                    try (ResultSet r = p.executeQuery()) {
                        if (!r.next()) throw new SQLException("Attempt tidak ditemukan atau sudah dikumpulkan.");
                        quizId = r.getInt(1);
                    }
                }

                // Simpan jawaban yang dipilih. Validasi memastikan opsi memang milik soal dan ujian ini.
                String saveSql = "INSERT INTO answers(id_attempt,id_question,id_option) "
                        + "SELECT ?,q.id_question,o.id_option FROM questions q "
                        + "JOIN question_options o ON o.id_question=q.id_question "
                        + "WHERE q.id_question=? AND o.id_option=? AND q.id_quiz=? "
                        + "ON DUPLICATE KEY UPDATE id_option=VALUES(id_option)";
                try (PreparedStatement p = c.prepareStatement(saveSql)) {
                    for (ExamQuestion q : qs) {
                        Integer selected = answers.get(q.id);
                        if (selected == null) continue;
                        p.setInt(1, attempt);
                        p.setInt(2, q.id);
                        p.setInt(3, selected);
                        p.setInt(4, quizId);
                        if (p.executeUpdate() == 0) {
                            throw new SQLException("Pilihan jawaban tidak valid untuk soal " + q.id + ".");
                        }
                    }
                }

                int totalQuestions;
                try (PreparedStatement p = c.prepareStatement(
                        "SELECT COUNT(*) FROM questions WHERE id_quiz=?")) {
                    p.setInt(1, quizId);
                    try (ResultSet r = p.executeQuery()) { r.next(); totalQuestions = r.getInt(1); }
                }
                int correct;
                try (PreparedStatement p = c.prepareStatement(
                        "SELECT COUNT(*) FROM answers a "
                        + "JOIN questions q ON q.id_question=a.id_question "
                        + "JOIN question_options o ON o.id_option=a.id_option "
                        + "WHERE a.id_attempt=? AND q.id_quiz=? AND o.is_correct=1")) {
                    p.setInt(1, attempt);
                    p.setInt(2, quizId);
                    try (ResultSet r = p.executeQuery()) { r.next(); correct = r.getInt(1); }
                }
                double score = totalQuestions == 0 ? 0.0 : (100.0 * correct / totalQuestions);
                try (PreparedStatement p = c.prepareStatement(
                        "UPDATE attempts SET nilai=?,status=?,waktu_selesai=NOW() "
                        + "WHERE id_attempt=? AND status='IN_PROGRESS'")) {
                    p.setDouble(1, score);
                    p.setString(2, status);
                    p.setInt(3, attempt);
                    if (p.executeUpdate() != 1) throw new SQLException("Status attempt gagal diperbarui.");
                }
                c.commit();
                return true;
            } catch (Exception e) {
                c.rollback();
                throw e;
            }
        } catch (Exception e) {
            e.printStackTrace();
            msg("Gagal menyimpan hasil ujian: " + e.getMessage() + "\nSilakan coba kumpulkan kembali.");
            return false;
        }
    }

    private JPanel historyPage(){
        DefaultTableModel m=model("ID Attempt","Mata Kuliah","Ujian","Mulai","Selesai","Nilai","Status");JTable t=table(m);
        String sql=user.getRole().equals("MAHASISWA")
            ?"SELECT a.id_attempt,c.nama_matkul,q.judul,a.waktu_mulai,a.waktu_selesai,a.nilai,a.status FROM attempts a JOIN quizzes q ON q.id_quiz=a.id_quiz JOIN mata_kuliah c ON c.id_matkul=q.id_matkul WHERE a.id_mahasiswa="+user.getIdUser()+" ORDER BY a.waktu_mulai DESC"
            :"SELECT a.id_attempt,c.nama_matkul,q.judul,a.waktu_mulai,a.waktu_selesai,a.nilai,a.status FROM attempts a JOIN quizzes q ON q.id_quiz=a.id_quiz JOIN mata_kuliah c ON c.id_matkul=q.id_matkul WHERE c.id_dosen="+user.getIdUser()+" ORDER BY a.waktu_mulai DESC";
        query(sql,rs->m.addRow(new Object[]{rs.getInt(1),rs.getString(2),rs.getString(3),rs.getTimestamp(4),rs.getTimestamp(5),rs.getDouble(6),rs.getString(7)}));
        JButton refresh=btn("Muat Ulang");
        refresh.addActionListener(e->{m.setRowCount(0);query(sql,rs->m.addRow(new Object[]{rs.getInt(1),rs.getString(2),rs.getString(3),rs.getTimestamp(4),rs.getTimestamp(5),rs.getDouble(6),rs.getString(7)}));});
        return panelWithTable(t,actions(refresh));
    }

    private interface Row {void accept(ResultSet rs)throws Exception;}
    private void query(String sql,Row row){try(Connection c=DatabaseConnection.getConnection();Statement s=c.createStatement();ResultSet r=s.executeQuery(sql)){while(r.next())row.accept(r);}catch(Exception e){System.err.println("Query gagal: "+sql);e.printStackTrace();}}
    private int exec(String sql,Object... values){try(Connection c=DatabaseConnection.getConnection();PreparedStatement p=c.prepareStatement(sql)){for(int i=0;i<values.length;i++)p.setObject(i+1,values[i]);return p.executeUpdate();}catch(Exception e){System.err.println("SQL gagal: "+sql);e.printStackTrace();return -1;}}
    private long scalar(String sql){final long[] v={0};query(sql,r->v[0]=r.getLong(1));return v[0];}
    private void select(JComboBox<Item> combo,int id){for(int i=0;i<combo.getItemCount();i++)if(combo.getItemAt(i).id==id){combo.setSelectedIndex(i);return;}}
    private String html(String s){return s==null?"":s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;");}
    private static class Item {int id;String name;Item(int i,String n){id=i;name=n;}public String toString(){return name;}}
    private static class Opt {int id;String text;Opt(int i,String t){id=i;text=t;}}
    private static class ExamQuestion {int id;String text;List<Opt> options=new ArrayList<>();ExamQuestion(int i,String t){id=i;text=t;}}
}
