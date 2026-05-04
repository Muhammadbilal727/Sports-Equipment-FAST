package sports;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {

    public LoginFrame() {
        setTitle("Sports Equipment Management System - Login");
        setSize(420, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(new Color(30, 30, 50));

        // Title
        JLabel title = new JLabel("Sports Equipment System", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 18));
        title.setForeground(Color.WHITE);
        title.setBorder(BorderFactory.createEmptyBorder(20, 0, 10, 0));
        main.add(title, BorderLayout.NORTH);

        // Form
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(new Color(30, 30, 50));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(8, 10, 8, 10);

        JLabel userLabel = new JLabel("Username:");
        userLabel.setForeground(Color.WHITE);
        JTextField userField = new JTextField(15);

        JLabel passLabel = new JLabel("Password:");
        passLabel.setForeground(Color.WHITE);
        JPasswordField passField = new JPasswordField(15);

        JButton loginBtn = new JButton("Login");
        loginBtn.setBackground(new Color(0, 120, 215));
        loginBtn.setForeground(Color.WHITE);
        loginBtn.setFocusPainted(false);

        g.gridx = 0; g.gridy = 0; form.add(userLabel, g);
        g.gridx = 1; g.gridy = 0; form.add(userField, g);
        g.gridx = 0; g.gridy = 1; form.add(passLabel, g);
        g.gridx = 1; g.gridy = 1; form.add(passField, g);
        g.gridx = 0; g.gridy = 2; g.gridwidth = 2; form.add(loginBtn, g);

        main.add(form, BorderLayout.CENTER);

        // Hint
        JLabel hint = new JLabel("Hint: admin/admin123 | sportshead/head123 | student1/stu123", SwingConstants.CENTER);
        hint.setForeground(Color.GRAY);
        hint.setFont(new Font("Arial", Font.PLAIN, 10));
        hint.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        main.add(hint, BorderLayout.SOUTH);

        add(main);

        loginBtn.addActionListener(e -> {
            String username = userField.getText().trim();
            String password = new String(passField.getPassword()).trim();
            User user = DataStore.getInstance().authenticate(username, password);
            if (user == null) {
                JOptionPane.showMessageDialog(this, "Invalid username or password!", "Login Failed", JOptionPane.ERROR_MESSAGE);
            } else {
                dispose();
                openDashboard(user);
            }
        });

        setVisible(true);
    }

    private void openDashboard(User user) {
        switch (user.getRole()) {
            case "admin":       new AdminFrame(user); break;
            case "sportshead":  new SportsHeadFrame(user); break;
            default:            new StudentFrame(user); break;
        }
    }
}