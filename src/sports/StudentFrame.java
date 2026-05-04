package sports;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

public class StudentFrame extends JFrame {
    private User currentUser;
    private DataStore ds = DataStore.getInstance();
    private DefaultTableModel equipModel, borrowModel;

    public StudentFrame(User user) {
        this.currentUser = user;
        setTitle("Welcome, " + user.getFullName() + " [" + user.getRole() + "]");
        setSize(800, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("View Equipment", buildEquipmentPanel());
        tabs.addTab("My Borrowed Items", buildBorrowPanel());
        tabs.addTab("Report Damage", buildDamagePanel());

        JPanel top = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        top.setBackground(new Color(30, 30, 50));
        JButton logout = new JButton("Logout");
        logout.addActionListener(e -> { dispose(); new LoginFrame(); });
        top.add(logout);

        add(top, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
        setVisible(true);
    }

    private JPanel buildEquipmentPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        String[] cols = {"ID", "Name", "Category", "Available", "Condition"};
        equipModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(equipModel);
        refreshEquipmentTable();

        JPanel btnPanel = new JPanel();
        JButton borrowBtn = new JButton("Borrow Selected");
        JButton refreshBtn = new JButton("Refresh");

        borrowBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) { JOptionPane.showMessageDialog(this, "Select an equipment first!"); return; }
            int id = (int) equipModel.getValueAt(row, 0);
            Equipment eq = ds.findEquipmentById(id);
            if (eq == null || !eq.isAvailable()) {
                JOptionPane.showMessageDialog(this, "Equipment not available!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            List<BorrowRecord> active = ds.getActiveRecordsByUser(currentUser.getUsername());
            if (active.size() >= 3) {
                JOptionPane.showMessageDialog(this, "You cannot borrow more than 3 items!", "Limit Reached", JOptionPane.WARNING_MESSAGE);
                return;
            }
            eq.setAvailableQuantity(eq.getAvailableQuantity() - 1);
            ds.addBorrowRecord(new BorrowRecord(currentUser.getUsername(), eq.getId(), eq.getName()));
            JOptionPane.showMessageDialog(this, eq.getName() + " borrowed successfully!");
            refreshEquipmentTable();
        });

        refreshBtn.addActionListener(e -> refreshEquipmentTable());

        btnPanel.add(borrowBtn);
        btnPanel.add(refreshBtn);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildBorrowPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        String[] cols = {"Record ID", "Equipment", "Borrow Date", "Status"};
        borrowModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(borrowModel);
        refreshBorrowTable();

        JPanel btnPanel = new JPanel();
        JButton returnBtn = new JButton("Return Selected");
        JButton refreshBtn = new JButton("Refresh");

        returnBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) { JOptionPane.showMessageDialog(this, "Select a record first!"); return; }
            int recId = (int) borrowModel.getValueAt(row, 0);
            for (BorrowRecord r : ds.getBorrowRecords()) {
                if (r.getId() == recId && !r.isReturned()) {
                    r.setReturned(true);
                    r.setReturnDate(LocalDate.now());
                    Equipment eq = ds.findEquipmentById(r.getEquipmentId());
                    if (eq != null) eq.setAvailableQuantity(eq.getAvailableQuantity() + 1);
                    JOptionPane.showMessageDialog(this, r.getEquipmentName() + " returned successfully!");
                    refreshBorrowTable();
                    return;
                }
            }
        });

        refreshBtn.addActionListener(e -> refreshBorrowTable());
        btnPanel.add(returnBtn);
        btnPanel.add(refreshBtn);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildDamagePanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(10, 10, 10, 10);

        JLabel label = new JLabel("Select your borrowed item and describe the damage:");
        JComboBox<String> itemBox = new JComboBox<>();
        JTextArea desc = new JTextArea(4, 25);
        desc.setLineWrap(true);
        JButton submit = new JButton("Submit Damage Report");

        // populate combo
        for (BorrowRecord r : ds.getActiveRecordsByUser(currentUser.getUsername())) {
            itemBox.addItem(r.getId() + " - " + r.getEquipmentName());
        }

        submit.addActionListener(e -> {
            if (itemBox.getItemCount() == 0) { JOptionPane.showMessageDialog(this, "No active borrowed items."); return; }
            String selected = (String) itemBox.getSelectedItem();
            int recId = Integer.parseInt(selected.split(" - ")[0]);
            for (BorrowRecord r : ds.getBorrowRecords()) {
                if (r.getId() == recId) {
                    r.setDamaged(true);
                    Equipment eq = ds.findEquipmentById(r.getEquipmentId());
                    if (eq != null) eq.setCondition("Damaged");
                    JOptionPane.showMessageDialog(this, "Damage report submitted! Sports Head has been notified.");
                    return;
                }
            }
        });

        g.gridx = 0; g.gridy = 0; g.gridwidth = 2; panel.add(label, g);
        g.gridy = 1; panel.add(itemBox, g);
        g.gridy = 2; panel.add(new JScrollPane(desc), g);
        g.gridy = 3; panel.add(submit, g);
        return panel;
    }

    private void refreshEquipmentTable() {
        equipModel.setRowCount(0);
        for (Equipment e : ds.getEquipmentList()) {
            equipModel.addRow(new Object[]{e.getId(), e.getName(), e.getCategory(), e.getAvailableQuantity(), e.getCondition()});
        }
    }

    private void refreshBorrowTable() {
        borrowModel.setRowCount(0);
        for (BorrowRecord r : ds.getBorrowRecords()) {
            if (r.getUsername().equals(currentUser.getUsername())) {
                borrowModel.addRow(new Object[]{r.getId(), r.getEquipmentName(), r.getBorrowDate(), r.isReturned() ? "Returned" : "Active"});
            }
        }
    }
}