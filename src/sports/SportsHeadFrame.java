package sports;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class SportsHeadFrame extends JFrame {
    private DataStore ds = DataStore.getInstance();
    private DefaultTableModel equipModel, recordModel;

    public SportsHeadFrame(User user) {
        setTitle("Sports Head Dashboard - " + user.getFullName());
        setSize(850, 570);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Manage Equipment", buildManagePanel());
        tabs.addTab("Borrow Records", buildRecordsPanel());
        tabs.addTab("Damage Reports", buildDamagePanel());

        JPanel top = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        top.setBackground(new Color(30, 30, 50));
        JButton logout = new JButton("Logout");
        logout.addActionListener(e -> { dispose(); new LoginFrame(); });
        top.add(logout);

        add(top, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
        setVisible(true);
    }

    private JPanel buildManagePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        String[] cols = {"ID", "Name", "Category", "Total", "Available", "Condition"};
        equipModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(equipModel);
        refreshEquipTable();

        // Input fields
        JPanel inputPanel = new JPanel(new FlowLayout());
        JTextField nameField = new JTextField(10);
        JTextField catField  = new JTextField(8);
        JTextField qtyField  = new JTextField(4);
        inputPanel.add(new JLabel("Name:")); inputPanel.add(nameField);
        inputPanel.add(new JLabel("Category:")); inputPanel.add(catField);
        inputPanel.add(new JLabel("Qty:")); inputPanel.add(qtyField);

        JButton addBtn    = new JButton("Add");
        JButton deleteBtn = new JButton("Delete Selected");
        JButton refreshBtn = new JButton("Refresh");

        addBtn.addActionListener(e -> {
            String name = nameField.getText().trim();
            String cat  = catField.getText().trim();
            String qty  = qtyField.getText().trim();
            if (name.isEmpty() || cat.isEmpty() || qty.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Fill all fields!"); return;
            }
            try {
                int q = Integer.parseInt(qty);
                ds.addEquipment(new Equipment(name, cat, q));
                refreshEquipTable();
                nameField.setText(""); catField.setText(""); qtyField.setText("");
                JOptionPane.showMessageDialog(this, "Equipment added!");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Quantity must be a number!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        deleteBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) { JOptionPane.showMessageDialog(this, "Select a row first!"); return; }
            int id = (int) equipModel.getValueAt(row, 0);
            int confirm = JOptionPane.showConfirmDialog(this, "Delete this equipment?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                ds.removeEquipment(id);
                refreshEquipTable();
            }
        });

        refreshBtn.addActionListener(e -> refreshEquipTable());

        JPanel btnPanel = new JPanel();
        btnPanel.add(addBtn); btnPanel.add(deleteBtn); btnPanel.add(refreshBtn);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(inputPanel, BorderLayout.NORTH);
        bottom.add(btnPanel, BorderLayout.SOUTH);

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildRecordsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        String[] cols = {"Record ID", "User", "Equipment", "Borrow Date", "Return Date", "Status", "Damaged"};
        recordModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(recordModel);
        refreshRecordTable();

        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> refreshRecordTable());
        JPanel btnPanel = new JPanel();
        btnPanel.add(refreshBtn);

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildDamagePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        String[] cols = {"Record ID", "User", "Equipment", "Borrow Date"};
        DefaultTableModel dmgModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(dmgModel);

        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> {
            dmgModel.setRowCount(0);
            for (BorrowRecord r : ds.getBorrowRecords()) {
                if (r.isDamaged()) {
                    dmgModel.addRow(new Object[]{r.getId(), r.getUsername(), r.getEquipmentName(), r.getBorrowDate()});
                }
            }
        });
        refreshBtn.doClick();

        JPanel btnPanel = new JPanel();
        btnPanel.add(refreshBtn);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);
        return panel;
    }

    private void refreshEquipTable() {
        equipModel.setRowCount(0);
        for (Equipment e : ds.getEquipmentList()) {
            equipModel.addRow(new Object[]{e.getId(), e.getName(), e.getCategory(), e.getTotalQuantity(), e.getAvailableQuantity(), e.getCondition()});
        }
    }

    private void refreshRecordTable() {
        recordModel.setRowCount(0);
        for (BorrowRecord r : ds.getBorrowRecords()) {
            recordModel.addRow(new Object[]{r.getId(), r.getUsername(), r.getEquipmentName(), r.getBorrowDate(),
                    r.getReturnDate() != null ? r.getReturnDate() : "-",
                    r.isReturned() ? "Returned" : "Active",
                    r.isDamaged() ? "Yes" : "No"});
        }
    }
}