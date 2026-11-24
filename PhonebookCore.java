import javax.swing.*;
import java.io.*;
import java.util.*;

public class PhonebookCore {
    public static void boot() {
        LocalStorage.loadData();
    }

    public static void main(String[] args) {
        boot();
        SwingUtilities.invokeLater(() -> new Fornt().setVisible(true));
    }
}

// ==================== 1. ENTITY ====================
class Contact implements Serializable {
    private static final long serialVersionUID = 1L;
    public int id;
    public int userId;
    public String name;
    public String phone;
    public String email;
    public String groupName;
    public boolean isDeleted;
    public long deletedAt;

    public Contact(int id, String name, String phone, String email, String groupName, boolean isDeleted, long deletedAt) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.groupName = groupName;
        this.isDeleted = isDeleted;
        this.deletedAt = deletedAt;
    }

    public String getInitials() {
        if (name == null || name.trim().isEmpty()) return "??";
        String clean = name.trim();
        int spaceIdx = clean.indexOf(' ');
        if (spaceIdx > 0 && spaceIdx < clean.length() - 1) {
            return ("" + clean.charAt(0) + clean.charAt(spaceIdx + 1)).toUpperCase();
        }
        return clean.substring(0, Math.min(2, clean.length())).toUpperCase();
    }
}

class DuplicatePair {
    public Contact first;
    public Contact second;
    public String reason;

    public DuplicatePair(Contact first, Contact second, String reason) {
        this.first = first;
        this.second = second;
        this.reason = reason;
    }
}

// ==================== 2. LƯU TRỮ DỮ LIỆU VĨNH VIỄN (KHÔNG LỖI DRIVER) ====================
class LocalStorage {
    private static final String FILE_DB = System.getProperty("user.home") + "/smart_phonebook_data.dat";
    public static Map<String, String> users = new LinkedHashMap<>();
    public static List<Contact> contacts = new ArrayList<>();
    public static int nextContactId = 1;

    @SuppressWarnings("unchecked")
    public static void loadData() {
        File f = new File(FILE_DB);
        if (!f.exists()) return;
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(f))) {
            users = (Map<String, String>) ois.readObject();
            contacts = (List<Contact>) ois.readObject();
            nextContactId = ois.readInt();
        } catch (Exception e) {
            users = new LinkedHashMap<>();
            contacts = new ArrayList<>();
        }
    }

    public static void saveData() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE_DB))) {
            oos.writeObject(users);
            oos.writeObject(contacts);
            oos.writeInt(nextContactId);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
// ==================== 3. TRUY XUẤT DỮ LIỆU (DAO) ====================
class ContactDAO {
    public String registerUserWithDetail(String username, String password) {
        if (LocalStorage.users.containsKey(username)) {
            return "Username '" + username + "' is already taken!";
        }
        LocalStorage.users.put(username, password);
        LocalStorage.saveData();
        return "OK";
    }

    public int loginAndGetUserId(String username, String password) {
        if (!LocalStorage.users.containsKey(username)) return -1;
        if (!LocalStorage.users.get(username).equals(password)) return -1;
        int idx = 1;
        for (String key : LocalStorage.users.keySet()) {
            if (key.equals(username)) return idx;
            idx++;
        }
        return -1;
    }

    public boolean resetPassword(String username, String newPassword) {
        if (!LocalStorage.users.containsKey(username)) return false;
        LocalStorage.users.put(username, newPassword);
        LocalStorage.saveData();
        return true;
    }

    public List<Contact> fetchContacts(int userId, boolean isTrash) {
        List<Contact> list = new ArrayList<>();
        for (Contact c : LocalStorage.contacts) {
            if (c.userId == userId && c.isDeleted == isTrash) {
                list.add(c);
            }
        }
        list.sort((a, b) -> a.name.compareToIgnoreCase(b.name));
        return list;
    }

    public void insert(int userId, Contact c) {
        c.id = LocalStorage.nextContactId++;
        c.userId = userId;
        LocalStorage.contacts.add(c);
        LocalStorage.saveData();
    }

    public void update(Contact c) {
        LocalStorage.saveData();
    }

    public void updateTrashStatus(int contactId, boolean toTrash) {
        for (Contact c : LocalStorage.contacts) {
            if (c.id == contactId) {
                c.isDeleted = toTrash;
                c.deletedAt = toTrash ? System.currentTimeMillis() : 0;
                break;
            }
        }
        LocalStorage.saveData();
    }

    public void deletePermanent(int contactId) {
        LocalStorage.contacts.removeIf(c -> c.id == contactId);
        LocalStorage.saveData();
    }
}

// ==================== 4. XỬ LÝ NGHIỆP VỤ (SERVICE) ====================
class ContactService {
    private final ContactDAO dao = new ContactDAO();
    private int currentUserId = -1;

    public boolean login(String username, String password) {
        int uid = dao.loginAndGetUserId(username, password);
        if (uid > 0) {
            this.currentUserId = uid;
            return true;
        }
        return false;
    }

    public int getCurrentUserId() { return currentUserId; }

    public String validateContact(String name, String phone, String email) {
        if (name == null || name.trim().isEmpty()) return "Contact name cannot be empty.";
        if (phone == null || !phone.matches("^[+0-9\\s()-]{7,20}$")) return "Phone number must be 7-20 digits.";
        if (email != null && !email.trim().isEmpty() && !email.contains("@")) return "Invalid email format.";
        return null;
    }

    public List<Contact> searchAndFilter(String groupFilter, String keyword) {
        List<Contact> all = dao.fetchContacts(currentUserId, false);
        List<Contact> result = new ArrayList<>();
        String kw = keyword == null ? "" : keyword.trim().toLowerCase();

        for (Contact c : all) {
            boolean matchGroup = groupFilter.equals("All contacts") || c.groupName.equalsIgnoreCase(groupFilter);
            boolean matchKw = kw.isEmpty() || c.name.toLowerCase().contains(kw) || c.phone.contains(kw);
            if (matchGroup && matchKw) result.add(c);
        }
        return result;
    }

    public List<DuplicatePair> scanDuplicates() {
        List<Contact> active = dao.fetchContacts(currentUserId, false);
        List<DuplicatePair> pairs = new ArrayList<>();
        Set<Integer> pairedIds = new HashSet<>();

        for (int i = 0; i < active.size(); i++) {
            for (int j = i + 1; j < active.size(); j++) {
                Contact c1 = active.get(i);
                Contact c2 = active.get(j);
                if (pairedIds.contains(c1.id) || pairedIds.contains(c2.id)) continue;

                String p1 = c1.phone.replaceAll("[^0-9]", "");
                String p2 = c2.phone.replaceAll("[^0-9]", "");

                if (!p1.isEmpty() && p1.equals(p2)) {
                    pairs.add(new DuplicatePair(c1, c2, "Same phone number"));
                    pairedIds.add(c1.id); pairedIds.add(c2.id);
                } else if (!c1.email.isEmpty() && c1.email.equalsIgnoreCase(c2.email)) {
                    pairs.add(new DuplicatePair(c1, c2, "Same email address"));
                    pairedIds.add(c1.id); pairedIds.add(c2.id);
                }
            }
        }
        return pairs;
    }

    public void mergeRecords(Contact primary, Contact secondary) {
        primary.name = secondary.name.length() > primary.name.length() ? secondary.name : primary.name;
        primary.phone = primary.phone.isEmpty() ? secondary.phone : primary.phone;
        primary.email = primary.email.isEmpty() ? secondary.email : primary.email;
        dao.update(primary);
        dao.deletePermanent(secondary.id);
    }

    public List<Contact> getValidTrash() {
        List<Contact> trash = dao.fetchContacts(currentUserId, true);
        long limit30Days = 30L * 24 * 60 * 60 * 1000;
        long now = System.currentTimeMillis();

        Iterator<Contact> it = trash.iterator();
        while (it.hasNext()) {
            Contact c = it.next();
            if (now - c.deletedAt > limit30Days) {
                dao.deletePermanent(c.id);
                it.remove();
            }
        }
        return trash;
    }

    public ContactDAO getDao() { return dao; }
}
// ==================== 5. CONTROLLER ĐIỀU PHỐI GIAO DIỆN ====================
class PhonebookController {
    private static final ContactService service = new ContactService();
    public static String currentGroupFilter = "All contacts";
    public static String currentKeyword = "";

    public static void handleLogin(Fornt app, String username, String password) {
        if (username.trim().isEmpty() || password.trim().isEmpty()) {
            JOptionPane.showMessageDialog(app, "Please enter both Email/Username and Password!", "Missing Information", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (service.login(username.trim(), password.trim())) {
            refreshAllScreens(app);
            app.cards.show(app.root, "CONTACTS");
        } else {
            JOptionPane.showMessageDialog(app, "Invalid username or password!\nPlease click 'Register Account' if you don't have one.", "Login Failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void openRegisterDialog(Fornt app) {
        JDialog dlg = new JDialog(app, "Register Account", true);
        dlg.setSize(330, 310);
        dlg.setLocationRelativeTo(app);

        JPanel p = new JPanel(null);
        p.setBackground(Fornt.WHITE);
        p.add(Fornt.lbl("Create Account", 20, 16, 250, 26, 18, true, Fornt.DARK));
        p.add(Fornt.lbl("Enter your new account details below", 20, 42, 280, 18, 12, false, Fornt.GRAY));

        p.add(Fornt.lbl("Email / Username *", 20, 74, 200, 18, 12, true, Fornt.DARK));
        JTextField txtUser = Fornt.inputBox(20, 94, 290, 38, false);
        p.add(txtUser);

        p.add(Fornt.lbl("Password (min 4 chars) *", 20, 144, 240, 18, 12, true, Fornt.DARK));
        JTextField txtPass = Fornt.inputBox(20, 164, 290, 38, true);
        p.add(txtPass);

        JButton btnCreate = Fornt.roundBtn("Create Account", 20, 222, 290, 42, 10, Fornt.BLUE, Fornt.WHITE, null);
        btnCreate.addActionListener(e -> {
            String u = txtUser.getText().trim();
            String pw = txtPass.getText().trim();
            if (u.isEmpty() || pw.length() < 4) {
                JOptionPane.showMessageDialog(dlg, "Username cannot be empty and password must be at least 4 characters!", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String res = service.getDao().registerUserWithDetail(u, pw);
            if ("OK".equals(res)) {
                JOptionPane.showMessageDialog(dlg, "Account created successfully! You can now log in.", "Success", JOptionPane.INFORMATION_MESSAGE);
                dlg.dispose();
            } else {
                JOptionPane.showMessageDialog(dlg, res, "Registration Failed", JOptionPane.ERROR_MESSAGE);
            }
        });
        p.add(btnCreate);

        dlg.add(p);
        dlg.setVisible(true);
    }

    public static void openResetPasswordDialog(Fornt app) {
        String user = JOptionPane.showInputDialog(app, "Enter your registered Email / Username:");
        if (user == null || user.trim().isEmpty()) return;
        String newPass = JOptionPane.showInputDialog(app, "Enter new password (min 4 characters):");
        if (newPass == null || newPass.trim().length() < 4) {
            JOptionPane.showMessageDialog(app, "New password must be at least 4 characters!");
            return;
        }
        if (service.getDao().resetPassword(user.trim(), newPass.trim())) {
            JOptionPane.showMessageDialog(app, "Password has been reset successfully!");
        } else {
            JOptionPane.showMessageDialog(app, "Account not found!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void openContactForm(Fornt app, Contact existing) {
        boolean isEdit = (existing != null);
        JDialog dlg = new JDialog(app, isEdit ? "Edit Contact" : "New Contact", true);
        dlg.setSize(330, 370);
        dlg.setLocationRelativeTo(app);

        JPanel p = new JPanel(null);
        p.setBackground(Fornt.WHITE);
        p.add(Fornt.lbl(isEdit ? "Edit Contact" : "Add New Contact", 20, 16, 250, 24, 17, true, Fornt.DARK));

        p.add(Fornt.lbl("Full Name *", 20, 52, 200, 18, 12, true, Fornt.DARK));
        JTextField txtName = Fornt.inputBox(20, 72, 290, 38, false);
        if (isEdit) txtName.setText(existing.name);
        p.add(txtName);

        p.add(Fornt.lbl("Phone Number *", 20, 120, 200, 18, 12, true, Fornt.DARK));
        JTextField txtPhone = Fornt.inputBox(20, 140, 290, 38, false);
        if (isEdit) txtPhone.setText(existing.phone);
        p.add(txtPhone);

        p.add(Fornt.lbl("Email Address", 20, 188, 200, 18, 12, true, Fornt.DARK));
        JTextField txtEmail = Fornt.inputBox(20, 208, 290, 38, false);
        if (isEdit) txtEmail.setText(existing.email);
        p.add(txtEmail);

        String[] groups = {"Family", "Friends", "Work"};
        JComboBox<String> cbGroup = new JComboBox<>(groups);
        cbGroup.setBounds(20, 258, 130, 36);
        if (isEdit) cbGroup.setSelectedItem(existing.groupName);
        p.add(cbGroup);

        JButton btnSave = Fornt.roundBtn("Save Contact", 165, 258, 145, 38, 10, Fornt.BLUE, Fornt.WHITE, null);
        btnSave.addActionListener(e -> {
            String err = service.validateContact(txtName.getText(), txtPhone.getText(), txtEmail.getText());
            if (err != null) {
                JOptionPane.showMessageDialog(dlg, err, "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (isEdit) {
                existing.name = txtName.getText().trim();
                existing.phone = txtPhone.getText().trim();
                existing.email = txtEmail.getText().trim();
                existing.groupName = (String) cbGroup.getSelectedItem();
                service.getDao().update(existing);
            } else {
                service.getDao().insert(service.getCurrentUserId(), new Contact(0, txtName.getText().trim(),
                        txtPhone.getText().trim(), txtEmail.getText().trim(), (String) cbGroup.getSelectedItem(), false, 0));
            }
            dlg.dispose();
            refreshAllScreens(app);
            app.cards.show(app.root, "CONTACTS");
        });
        p.add(btnSave);

        dlg.add(p);
        dlg.setVisible(true);
    }

    public static void confirmDeleteContact(Fornt app, Contact target) {
        JDialog d = new JDialog(app, "Confirm Delete", true);
        d.setSize(325, 285);
        d.setLocationRelativeTo(app);
        d.setUndecorated(true);

        JPanel box = new JPanel(null);
        box.setBackground(Fornt.WHITE);
        box.setBorder(new javax.swing.border.LineBorder(Fornt.LINE, 2, true));

        box.add(Fornt.roundBadge("🗑️", 22, 22, 42, 42, 12, Fornt.RED_LIGHT, Fornt.RED, 16));
        box.add(Fornt.lbl("Are you sure you want to delete", 22, 76, 280, 22, 16, true, Fornt.DARK));
        box.add(Fornt.lbl("this contact?", 22, 98, 280, 22, 16, true, Fornt.DARK));
        box.add(Fornt.lbl("Moved to Recycle Bin for 30 days.", 22, 132, 280, 18, 12, false, Fornt.GRAY));
        box.add(Fornt.roundBadge("👤  " + target.name, 22, 166, 280, 36, 10, Fornt.BG, Fornt.DARK, 13));

        JButton cancel = Fornt.roundBtn("Cancel", 22, 220, 134, 40, 10, Fornt.BG, Fornt.DARK, null);
        cancel.addActionListener(e -> d.dispose());

        JButton confirm = Fornt.roundBtn("Confirm Delete", 168, 220, 134, 40, 10, Fornt.RED, Fornt.WHITE, null);
        confirm.addActionListener(e -> {
            service.getDao().updateTrashStatus(target.id, true);
            d.dispose();
            refreshAllScreens(app);
            app.cards.show(app.root, "CONTACTS");
        });

        box.add(cancel);
        box.add(confirm);
        d.add(box);
        d.setVisible(true);
    }

    public static void handleMergePair(Fornt app, DuplicatePair pair) {
        int opt = JOptionPane.showConfirmDialog(app,
                "Merge '" + pair.second.name + "' into '" + pair.first.name + "'?\n(" + pair.reason + ")",
                "Review Merge", JOptionPane.YES_NO_OPTION);
        if (opt == JOptionPane.YES_OPTION) {
            service.mergeRecords(pair.first, pair.second);
            refreshAllScreens(app);
            app.cards.show(app.root, "OPTIMIZE");
            JOptionPane.showMessageDialog(app, "Contacts merged successfully!");
        }
    }

    public static void openRecycleBin(Fornt app) {
        List<Contact> trash = service.getValidTrash();
        if (trash.isEmpty()) {
            JOptionPane.showMessageDialog(app, "Recycle Bin is currently empty.");
            return;
        }
        String[] options = new String[trash.size()];
        for (int i = 0; i < trash.size(); i++) {
            options[i] = trash.get(i).name + " (" + trash.get(i).phone + ")";
        }
        String chosen = (String) JOptionPane.showInputDialog(app, "Select a contact to restore:",
                "Recycle Bin (" + trash.size() + ")", JOptionPane.PLAIN_MESSAGE, null, options, options);
        if (chosen != null) {
            for (int i = 0; i < options.length; i++) {
                if (options[i].equals(chosen)) {
                    service.getDao().updateTrashStatus(trash.get(i).id, false);
                    refreshAllScreens(app);
                    app.cards.show(app.root, "CONTACTS");
                    JOptionPane.showMessageDialog(app, "Contact restored successfully!");
                    break;
                }
            }
        }
    }

    public static void refreshAllScreens(Fornt app) {
        app.root.add(ContactsScreen.build(app), "CONTACTS");
        app.root.add(OptimizeScreen.build(app), "OPTIMIZE");
    }

    public static ContactService getService() { return service; }
}
