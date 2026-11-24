import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class Fornt extends JFrame {
    public static final Color BG = new Color(0xF7, 0xF9, 0xFC);
    public static final Color WHITE = Color.WHITE;
    public static final Color BLUE = new Color(0x25, 0x63, 0xEB);
    public static final Color BLUE_LIGHT = new Color(0xEF, 0xF6, 0xFF);
    public static final Color DARK = new Color(0x0F, 0x17, 0x2A);
    public static final Color GRAY = new Color(0x64, 0x74, 0x8B);
    public static final Color LINE = new Color(0xE2, 0xE8, 0xF0);
    public static final Color RED = new Color(0xE1, 0x1D, 0x48);
    public static final Color RED_LIGHT = new Color(0xFF, 0xF1, 0xF2);

    public CardLayout cards = new CardLayout();
    public JPanel root = new JPanel(cards);
    public Contact selectedContact = null;

    public Fornt() {
        setTitle("Smart Phonebook");
        setSize(375, 812);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        root.add(loginScreen(), "LOGIN");
        root.add(ContactsScreen.build(this), "CONTACTS");
        root.add(OptimizeScreen.build(this), "OPTIMIZE");
        add(root);
        cards.show(root, "LOGIN");
    }

    // MÀN HÌNH 1: ĐĂNG NHẬP THẬT VỚI SQLITE
    private JPanel loginScreen() {
        JPanel p = new JPanel(null);
        p.setBackground(BG);

        p.add(roundBadge("📖", 28, 36, 32, 32, 10, BLUE, WHITE, 14));
        p.add(lbl("Smart Phonebook", 68, 36, 200, 32, 16, true, DARK));
        p.add(roundBadge("👤+", 28, 100, 48, 48, 14, BLUE_LIGHT, BLUE, 16));

        p.add(lbl("Your contacts.", 28, 166, 320, 34, 28, true, DARK));
        p.add(lbl("Better connected.", 28, 200, 320, 34, 28, true, DARK));
        p.add(lbl("Sign in to keep your people organized,", 28, 242, 320, 20, 13, false, GRAY));
        p.add(lbl("up to date, and always within reach.", 28, 262, 320, 20, 13, false, GRAY));

        p.add(lbl("Email / Username", 28, 308, 200, 20, 12, true, DARK));
        JTextField txtUser = inputBox(28, 334, 319, 44, false);
        p.add(txtUser);

        p.add(lbl("Password", 28, 396, 200, 20, 12, true, DARK));
        JTextField txtPass = inputBox(28, 422, 319, 44, true);
        p.add(txtPass);

        JButton btnLogin = roundBtn("Login", 28, 494, 319, 48, 14, BLUE, WHITE, null);
        btnLogin.addActionListener(e -> PhonebookController.handleLogin(this, txtUser.getText(), txtPass.getText()));
        p.add(btnLogin);

        JLabel reg = lbl("New to Smart Phonebook? Register Account", 28, 558, 319, 24, 12, true, BLUE);
        reg.setHorizontalAlignment(SwingConstants.CENTER);
        reg.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        reg.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                PhonebookController.openRegisterDialog(Fornt.this);
            }
        });
        p.add(reg);

        JLabel f1 = lbl("🛡️ Your connections, securely managed", 28, 700, 319, 20, 11, false, GRAY);
        f1.setHorizontalAlignment(SwingConstants.CENTER);
        p.add(f1);

        JLabel f2 = lbl("Forgot Password? / Reset", 28, 724, 319, 20, 12, true, BLUE);
        f2.setHorizontalAlignment(SwingConstants.CENTER);
        f2.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        f2.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                PhonebookController.openResetPasswordDialog(Fornt.this);
            }
        });
        p.add(f2);
        return p;
    }

    public void openDetail(Contact c) {
        selectedContact = c;
        root.add(DetailScreen.build(this, c), "DETAIL");
        cards.show(root, "DETAIL");
    }

    public static void addBottomNav(JPanel p, Fornt app, String active) {
        JPanel nav = new JPanel(new GridLayout(1, 3));
        nav.setBounds(0, 722, 375, 62);
        nav.setBackground(WHITE);
        nav.setBorder(new MatteBorder(1, 0, 0, 0, LINE));
        nav.add(navBtn("👥 Contacts", active.equals("CONTACTS"), () -> {
            PhonebookController.refreshAllScreens(app);
            app.cards.show(app.root, "CONTACTS");
        }));
        nav.add(navBtn("✨ Optimize", active.equals("OPTIMIZE"), () -> {
            PhonebookController.refreshAllScreens(app);
            app.cards.show(app.root, "OPTIMIZE");
        }));
        nav.add(navBtn("🗑️ Trash", false, () -> PhonebookController.openRecycleBin(app)));
        p.add(nav);
    }

    private static JButton navBtn(String t, boolean on, Runnable r) {
        JButton b = new JButton(t);
        b.setFont(new Font("SansSerif", on ? Font.BOLD : Font.PLAIN, 12));
        b.setForeground(on ? BLUE : GRAY);
        b.setBackground(WHITE);
        b.setBorderPainted(false); b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addActionListener(e -> r.run());
        return b;
    }

    public static JLabel lbl(String s, int x, int y, int w, int h, int size, boolean bold, Color c) {
        JLabel l = new JLabel(s);
        l.setBounds(x, y, w, h);
        l.setFont(new Font("SansSerif", bold ? Font.BOLD : Font.PLAIN, size));
        l.setForeground(c);
        return l;
    }

    public static JLabel roundBadge(String s, int x, int y, int w, int h, int r, Color bg, Color fg, int size) {
        JLabel l = new JLabel(s, SwingConstants.CENTER) {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bg); g2.fillRoundRect(0, 0, getWidth(), getHeight(), r, r);
                g2.dispose(); super.paintComponent(g);
            }
        };
        l.setBounds(x, y, w, h); l.setForeground(fg);
        l.setFont(new Font("SansSerif", Font.BOLD, size));
        return l;
    }

    public static JButton roundBtn(String s, int x, int y, int w, int h, int r, Color bg, Color fg, Color border) {
        JButton b = new JButton(s) {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bg); g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, r, r);
                if (border != null) { g2.setColor(border); g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, r, r); }
                g2.dispose(); super.paintComponent(g);
            }
        };
        b.setBounds(x, y, w, h); b.setForeground(fg);
        b.setFont(new Font("SansSerif", Font.BOLD, 12));
        b.setContentAreaFilled(false); b.setBorderPainted(false); b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public static JTextField inputBox(int x, int y, int w, int h, boolean pass) {
        JTextField tf = pass ? new JPasswordField() : new JTextField();
        tf.setBounds(x, y, w, h);
        tf.setBackground(WHITE);
        tf.setBorder(new CompoundBorder(new LineBorder(LINE, 1, true), new EmptyBorder(4, 12, 4, 12)));
        return tf;
    }

    public static void main(String[] args) {
        PhonebookCore.boot();
        SwingUtilities.invokeLater(() -> new Fornt().setVisible(true));
    }
}
class ContactsScreen {
    public static JPanel build(Fornt app) {
        JPanel p = new JPanel(null);
        p.setBackground(Fornt.BG);

        List<Contact> list = PhonebookController.getService().searchAndFilter(
                PhonebookController.currentGroupFilter, PhonebookController.currentKeyword);

        p.add(Fornt.lbl("Contacts", 24, 26, 200, 32, 26, true, Fornt.DARK));
        p.add(Fornt.lbl(list.size() + " people, one place", 24, 60, 200, 18, 12, false, Fornt.GRAY));

        // Nút Logout góc phải trên
        JButton btnLogout = Fornt.roundBtn("Logout", 292, 30, 58, 30, 10, Fornt.RED_LIGHT, Fornt.RED, null);
        btnLogout.addActionListener(e -> app.cards.show(app.root, "LOGIN"));
        p.add(btnLogout);

        // Ô tìm kiếm nhập từ bàn phím
        JTextField txtSearch = Fornt.inputBox(24, 92, 275, 40, false);
        txtSearch.setText(PhonebookController.currentKeyword);
        p.add(txtSearch);

        JButton btnSearch = Fornt.roundBtn("🔍", 309, 92, 40, 40, 10, Fornt.BLUE_LIGHT, Fornt.BLUE, null);
        btnSearch.addActionListener(e -> {
            PhonebookController.currentKeyword = txtSearch.getText();
            app.root.add(ContactsScreen.build(app), "CONTACTS");
            app.cards.show(app.root, "CONTACTS");
        });
        txtSearch.addActionListener(e -> btnSearch.doClick()); // Nhấn Enter để tìm
        p.add(btnSearch);

        // Các nút lọc nhóm thật
        String[] groups = {"All contacts", "Family", "Friends", "Work"};
        int[] widths = {92, 66, 70, 62};
        int gx = 24;
        for (int i = 0; i < groups.length; i++) {
            String grp = groups[i];
            boolean isSel = PhonebookController.currentGroupFilter.equals(grp);
            JButton chip = Fornt.roundBtn(grp, gx, 146, widths[i], 30, 15,
                    isSel ? Fornt.BLUE : Fornt.WHITE, isSel ? Fornt.WHITE : Fornt.GRAY, isSel ? null : Fornt.LINE);
            chip.addActionListener(e -> {
                PhonebookController.currentGroupFilter = grp;
                app.root.add(ContactsScreen.build(app), "CONTACTS");
                app.cards.show(app.root, "CONTACTS");
            });
            p.add(chip);
            gx += widths[i] + 8;
        }

        // Vùng danh sách cuộn được
        JPanel listContainer = new JPanel(null);
        listContainer.setBackground(Fornt.WHITE);
        listContainer.setBounds(0, 190, 375, 532);

        JPanel scrollContent = new JPanel();
        scrollContent.setLayout(new BoxLayout(scrollContent, BoxLayout.Y_AXIS));
        scrollContent.setBackground(Fornt.WHITE);

        if (list.isEmpty()) {
            JLabel empty = new JLabel("  Chưa có liên hệ nào. Hãy bấm dấu + bên dưới để thêm!");
            empty.setFont(new Font("SansSerif", Font.PLAIN, 12));
            empty.setForeground(Fornt.GRAY);
            empty.setBorder(new EmptyBorder(30, 20, 20, 20));
            scrollContent.add(empty);
        } else {
            for (Contact c : list) {
                JPanel row = new JPanel(null);
                row.setBackground(Fornt.WHITE);
                row.setPreferredSize(new Dimension(330, 62));
                row.setMaximumSize(new Dimension(330, 62));
                row.setBorder(new MatteBorder(0, 0, 1, 0, Fornt.LINE));
                row.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

                row.add(Fornt.lbl(c.name, 24, 8, 240, 22, 15, true, Fornt.DARK));
                row.add(Fornt.lbl(c.phone + "  •  " + c.groupName, 24, 32, 260, 18, 12, false, Fornt.GRAY));

                row.addMouseListener(new MouseAdapter() {
                    public void mouseClicked(MouseEvent e) {
                        app.openDetail(c);
                    }
                });
                scrollContent.add(row);
            }
        }

        JScrollPane scroll = new JScrollPane(scrollContent);
        scroll.setBounds(0, 0, 350, 532);
        scroll.setBorder(null);
        listContainer.add(scroll);

        // Nút FAB + mở form nhập liên hệ từ bàn phím
        JButton fab = Fornt.roundBtn("+", 295, 460, 50, 50, 25, Fornt.BLUE, Fornt.WHITE, null);
        fab.setFont(new Font("SansSerif", Font.BOLD, 24));
        fab.addActionListener(e -> PhonebookController.openContactForm(app, null));
        listContainer.add(fab);
        listContainer.setComponentZOrder(fab, 0); // Đưa nút + nổi lên trên cùng

        p.add(listContainer);
        Fornt.addBottomNav(p, app, "CONTACTS");
        return p;
    }
}
class DetailScreen {
    public static JPanel build(Fornt app, Contact c) {
        JPanel p = new JPanel(null);
        p.setBackground(Fornt.BG);

        JButton back = new JButton("←  Contact details");
        back.setBounds(12, 24, 180, 32);
        back.setFont(new Font("SansSerif", Font.BOLD, 14));
        back.setHorizontalAlignment(SwingConstants.LEFT);
        back.setBorderPainted(false); back.setContentAreaFilled(false);
        back.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        back.addActionListener(e -> app.cards.show(app.root, "CONTACTS"));
        p.add(back);

        p.add(Fornt.roundBadge(c.getInitials(), 143, 76, 88, 88, 88, Fornt.BLUE_LIGHT, Fornt.BLUE, 28));

        JLabel name = Fornt.lbl(c.name, 24, 176, 327, 30, 22, true, Fornt.DARK);
        name.setHorizontalAlignment(SwingConstants.CENTER);
        p.add(name);

        JLabel sub = Fornt.lbl("Your connections, all in one place", 24, 208, 327, 20, 12, false, Fornt.GRAY);
        sub.setHorizontalAlignment(SwingConstants.CENTER);
        p.add(sub);

        JButton btnCall = Fornt.roundBtn("📞  Call", 24, 248, 158, 44, 12, Fornt.BLUE, Fornt.WHITE, null);
        btnCall.addActionListener(e -> JOptionPane.showMessageDialog(app, "Đang gọi tới " + c.phone + "..."));
        p.add(btnCall);

        JButton btnMsg = Fornt.roundBtn("💬  Send Message", 193, 248, 158, 44, 12, Fornt.WHITE, Fornt.BLUE, Fornt.LINE);
        btnMsg.addActionListener(e -> {
            String msg = JOptionPane.showInputDialog(app, "Nhập tin nhắn gửi tới " + c.name + ":");
            if (msg != null && !msg.trim().isEmpty()) {
                JOptionPane.showMessageDialog(app, "Đã gửi tin nhắn: \"" + msg + "\"");
            }
        });
        p.add(btnMsg);

        p.add(Fornt.lbl("CONTACT INFORMATION", 24, 316, 250, 18, 11, true, Fornt.GRAY));

        JPanel card = new JPanel(null);
        card.setBackground(Fornt.WHITE);
        card.setBounds(24, 342, 327, 210);
        card.setBorder(new LineBorder(Fornt.LINE, 1, true));

        card.add(Fornt.roundBadge("📞", 16, 18, 36, 36, 10, Fornt.BG, Fornt.DARK, 14));
        card.add(Fornt.lbl("Phone Number", 64, 16, 200, 16, 11, false, Fornt.GRAY));
        card.add(Fornt.lbl(c.phone, 64, 34, 240, 20, 13, true, Fornt.DARK));

        card.add(Fornt.roundBadge("✉️", 16, 84, 36, 36, 10, Fornt.BG, Fornt.DARK, 14));
        card.add(Fornt.lbl("Email", 64, 82, 200, 16, 11, false, Fornt.GRAY));
        card.add(Fornt.lbl(c.email.isEmpty() ? "Chưa cập nhật" : c.email, 64, 100, 240, 20, 13, true, Fornt.DARK));

        card.add(Fornt.roundBadge("👥", 16, 150, 36, 36, 10, Fornt.BG, Fornt.DARK, 14));
        card.add(Fornt.lbl("Contact Group", 64, 148, 200, 16, 11, false, Fornt.GRAY));
        card.add(Fornt.roundBadge(c.groupName, 64, 168, 70, 22, 8, Fornt.BLUE_LIGHT, Fornt.BLUE, 11));
        p.add(card);

        // Nút Edit Contact mở form sửa thật
        JButton edit = Fornt.roundBtn("✏️  Edit Contact", 24, 586, 327, 46, 12, Fornt.BLUE_LIGHT, Fornt.BLUE, null);
        edit.addActionListener(e -> PhonebookController.openContactForm(app, c));
        p.add(edit);

        // Nút Delete Contact mở dialog xóa thật
        JButton del = Fornt.roundBtn("🗑️  Delete Contact", 24, 644, 327, 46, 12, Fornt.RED_LIGHT, Fornt.RED, null);
        del.addActionListener(e -> PhonebookController.confirmDeleteContact(app, c));
        p.add(del);

        return p;
    }
}

class OptimizeScreen {
    public static JPanel build(Fornt app) {
        JPanel p = new JPanel(null);
        p.setBackground(Fornt.BG);

        List<Contact> activeList = PhonebookController.getService().searchAndFilter("All contacts", "");
        List<DuplicatePair> dupPairs = PhonebookController.getService().scanDuplicates();

        p.add(Fornt.lbl("←  Optimization & Merge", 20, 26, 260, 28, 17, true, Fornt.DARK));

        JPanel stats = new JPanel(null);
        stats.setBackground(Fornt.WHITE);
        stats.setBounds(24, 70, 327, 104);
        stats.setBorder(new LineBorder(Fornt.LINE, 1, true));
        stats.add(Fornt.lbl("🛡️ A cleaner phonebook starts here", 16, 12, 280, 20, 12, true, Fornt.DARK));

        stats.add(Fornt.lbl(String.valueOf(activeList.size()), 16, 42, 85, 26, 22, true, Fornt.DARK));
        stats.add(Fornt.lbl("Contacts scanned", 16, 70, 95, 16, 10, false, Fornt.GRAY));

        stats.add(Fornt.lbl(String.valueOf(dupPairs.size()), 132, 42, 70, 26, 22, true, Fornt.BLUE));
        stats.add(Fornt.lbl("Duplicates", 132, 70, 75, 16, 10, false, Fornt.GRAY));

        stats.add(Fornt.lbl(String.valueOf(dupPairs.size() * 2), 224, 42, 85, 26, 22, true, Fornt.DARK));
        stats.add(Fornt.lbl("Records to review", 224, 70, 95, 16, 10, false, Fornt.GRAY));
        p.add(stats);

        p.add(Fornt.lbl("Potential duplicates", 24, 192, 200, 22, 15, true, Fornt.DARK));
        p.add(Fornt.lbl(dupPairs.size() + " sets found", 275, 194, 80, 18, 11, false, Fornt.GRAY));

        if (dupPairs.isEmpty()) {
            p.add(Fornt.lbl("🎉 Danh bạ của bạn rất sạch, không có liên hệ trùng!", 24, 240, 327, 24, 12, false, Fornt.GRAY));
        } else {
            DuplicatePair firstPair = dupPairs.get(0);
            JPanel dup = new JPanel(null);
            dup.setBackground(Fornt.WHITE);
            dup.setBounds(24, 222, 327, 212);
            dup.setBorder(new LineBorder(Fornt.LINE, 1, true));
            dup.add(Fornt.lbl(firstPair.reason, 16, 14, 180, 18, 12, true, Fornt.DARK));
            dup.add(Fornt.lbl("2 contacts", 252, 14, 65, 18, 11, false, Fornt.GRAY));

            dup.add(Fornt.roundBadge(firstPair.first.getInitials(), 16, 44, 34, 34, 34, Fornt.BLUE_LIGHT, Fornt.BLUE, 11));
            dup.add(Fornt.lbl(firstPair.first.name, 60, 42, 180, 18, 13, true, Fornt.DARK));
            dup.add(Fornt.lbl(firstPair.first.phone, 60, 60, 180, 16, 11, false, Fornt.GRAY));
            dup.add(Fornt.lbl(firstPair.first.groupName, 264, 50, 50, 16, 11, true, Fornt.GRAY));

            dup.add(Fornt.roundBadge(firstPair.second.getInitials(), 16, 94, 34, 34, 34, Fornt.BLUE_LIGHT, Fornt.BLUE, 11));
            dup.add(Fornt.lbl(firstPair.second.name, 60, 92, 180, 18, 13, true, Fornt.DARK));
            dup.add(Fornt.lbl(firstPair.second.phone, 60, 110, 180, 16, 11, false, Fornt.GRAY));
            dup.add(Fornt.lbl(firstPair.second.groupName, 264, 100, 50, 16, 11, true, Fornt.GRAY));

            JButton mergeBtn = Fornt.roundBtn("✨  Review merge", 16, 150, 295, 42, 12, Fornt.BLUE, Fornt.WHITE, null);
            mergeBtn.addActionListener(e -> PhonebookController.handleMergePair(app, firstPair));
            dup.add(mergeBtn);
            p.add(dup);
        }

        Fornt.addBottomNav(p, app, "OPTIMIZE");
        return p;
    }
}
