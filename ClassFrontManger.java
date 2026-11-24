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
