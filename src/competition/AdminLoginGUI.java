package competition;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

/**
 * Admin login screen. Validates username and password against the Admin table.
 */
public class AdminLoginGUI extends JFrame {

    private final JFrame   parent;
    private final Manager  manager;
    private JTextField     userField;
    private JPasswordField passField;
    private JLabel         statusLabel;

    public AdminLoginGUI(JFrame parent, Manager manager) {
        this.parent  = parent;
        this.manager = manager;
        setTitle("Admin Login");
        setSize(380, 280);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);
        buildUI();
    }

    private void buildUI() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(new Color(245, 245, 250));
        p.setBorder(BorderFactory.createEmptyBorder(20, 35, 20, 35));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(8,5,8,5);
        g.fill   = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("Admin Login", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(new Color(44, 62, 80));
        g.gridx=0; g.gridy=0; g.gridwidth=2; p.add(title, g);

        g.gridwidth=1;
        g.gridx=0; g.gridy=1; p.add(bold("Username:"), g);
        userField = new JTextField(15);
        g.gridx=1; p.add(userField, g);

        g.gridx=0; g.gridy=2; p.add(bold("Password:"), g);
        passField = new JPasswordField(15);
        g.gridx=1; p.add(passField, g);

        statusLabel = new JLabel("", SwingConstants.CENTER);
        statusLabel.setForeground(Color.RED);
        g.gridx=0; g.gridy=3; g.gridwidth=2; p.add(statusLabel, g);

        JPanel row = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        row.setOpaque(false);
        JButton login = btn("Login", new Color(39,174,96));
        JButton back  = btn("Back",  new Color(149,165,166));
        login.addActionListener(e -> attempt());
        back.addActionListener(e  -> goBack());
        row.add(login); row.add(back);
        g.gridy=4; p.add(row, g);

        passField.addActionListener(e -> attempt());
        setContentPane(p);
    }

    private void attempt() {
        String u = userField.getText().trim();
        String pw = new String(passField.getPassword()).trim();
        if (u.isEmpty() || pw.isEmpty()) { statusLabel.setText("Fill in all fields."); return; }
        try {
            PreparedStatement ps = DatabaseConnection.getConnection()
                    .prepareStatement("SELECT * FROM Admin WHERE username=? AND password=?");
            ps.setString(1, u); ps.setString(2, pw);
            if (ps.executeQuery().next()) {
                dispose();
                new AdminPanelGUI(parent, manager).setVisible(true);
            } else {
                statusLabel.setText("Invalid credentials.");
                passField.setText("");
            }
        } catch (SQLException e) { statusLabel.setText("DB Error: " + e.getMessage()); }
    }

    private void goBack() { parent.setVisible(true); dispose(); }
    private JLabel bold(String t) { JLabel l=new JLabel(t); l.setFont(new Font("Segoe UI",Font.BOLD,12)); return l; }
    private JButton btn(String t, Color c) {
        JButton b=new JButton(t); b.setBackground(c); b.setForeground(Color.WHITE);
        b.setFocusPainted(false); b.setBorderPainted(false);
        b.setFont(new Font("Segoe UI",Font.BOLD,13));
        b.setPreferredSize(new Dimension(90,34));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }
}