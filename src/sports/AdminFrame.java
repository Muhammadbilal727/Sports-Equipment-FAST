package sports;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class AdminFrame extends JFrame {
    private DataStore ds = DataStore.getInstance();
    private DefaultTableModel userModel;

    public AdminFrame(User user) {
        setTitle("Admin Dashboard - " + user.getFullName());
        setSize(700, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Manage Users", buildUserPanel());

        JPanel top = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        top.setBackground(new Color(30, 30, 50));
        JButton logout = new JButton("Logout");
        logout.addActionListener(e -> { dispose(); new LoginFrame(); });
        top.add(logout);

        add(top, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
        setVisible(true);
    }

    private JPanel buildUserPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        String[] cols = {"Username", "Full Name", "Role"};
        userModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(userModel);
        refreshUserTable();

        // Input
        JPanel inputPanel = new JPanel(new FlowLayout());
        JTextField unameField    = new JTextField(8);
        JTextField passField     = new JTextField(8);
        JTextField fnameField    = new JTextField(10);
        String[] roles = {"student", "teacher", "sportshead", "admin"};
        JComboBox<String> roleBox = new JComboBox<>(roles);

        inputPanel.add(new JLabel("Username:")); inputPanel.add(unameField);
        inputPanel.add(new JLabel("Password:")); inputPanel.add(passField);
        inputPanel.add(new JLabel("Full Name:")); inputPanel.add(fnameField);
        inputPanel.add(new JLabel("Role:")); inputPanel.add(roleBox);

        JButton addBtn    = new JButton("Add User");
        JButton deleteBtn = new JButton("Delete Selected");

        addBtn.addActionListener(e -> {
            String u = unameField.getText().trim();
            String p = passField.getText().trim();
            String f = fnameField.getText().trim();
            String r = (String) roleBox.getSelectedItem();
            if (u.isEmpty() || p.isEmpty() || f.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Fill all fields!"); return;
            }
            // Check duplicate
            for (User existing : ds.getUsers()) {
                if (existing.getUsername().equals(u)) {
                    JOptionPane.showMessageDialog(this, "Username already exists!", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }
            ds.addUser(new User(u, p, r, f));
            refreshUserTable();
            unameField.setText(""); passField.setText(""); fnameField.setText("");
            JOptionPane.showMessageDialog(this, "User added successfully!");
        });

        deleteBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) { JOptionPane.showMessageDialog(this, "Select a user first!"); return; }
            String uname = (String) userModel.getValueAt(row, 0);
            if (uname.equals("admin")) {
                JOptionPane.showMessageDialog(this, "Cannot delete the main admin!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            int confirm = JOptionPane.showConfirmDialog(this, "Delete user: " + uname + "?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                ds.removeUser(uname);
                refreshUserTable();
            }
        });

        JPanel btnPanel = new JPanel();
        btnPanel.add(addBtn); btnPanel.add(deleteBtn);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(inputPanel, BorderLayout.NORTH);
        bottom.add(btnPanel, BorderLayout.SOUTH);

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    private void refreshUserTable() {
        userModel.setRowCount(0);
        for (User u : ds.getUsers()) {
            userModel.addRow(new Object[]{u.getUsername(), u.getFullName(), u.getRole()});
        }
    }
}