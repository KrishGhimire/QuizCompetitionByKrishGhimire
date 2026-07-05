package competition;

import javax.swing.*;
import java.awt.*;

/**
 * Application entry point.
 * Shows the main menu where user picks Admin or Competitor mode.
 */
public class MainMenuGUI extends JFrame {

    private final Manager manager;

    // Fields to help WindowBuilder parse better
    private JLabel title;
    private JLabel sub;
    private JLabel footer;

    public MainMenuGUI() {
        manager = new Manager();
        manager.init();
        setTitle("Competition Quiz System");
        setSize(500, 360);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        buildUI();
    }

    private void buildUI() {
        JPanel bg = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, new Color(30, 45, 70), 0, getHeight(), new Color(52, 122, 184)));
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        bg.setLayout(new BorderLayout());

        // Header
        JPanel hdr = new JPanel(new GridLayout(2, 1));
        hdr.setOpaque(false);
        hdr.setBorder(BorderFactory.createEmptyBorder(34, 0, 12, 0));

        // Inlined creation (this fixes the "l component" warning)
        title = new JLabel("Competition Quiz System", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(Color.WHITE);

        sub = new JLabel("Powered by CompetitionDB", SwingConstants.CENTER);
        sub.setFont(new Font("Segoe UI", Font.ITALIC, 14));
        sub.setForeground(new Color(205, 225, 245));

        hdr.add(title);
        hdr.add(sub);
        bg.add(hdr, BorderLayout.NORTH);

        // Role buttons
        JPanel cards = new JPanel(new GridLayout(1, 2, 22, 0));
        cards.setOpaque(false);
        cards.setBorder(BorderFactory.createEmptyBorder(18, 52, 22, 52));

        JButton adminBtn = roleBtn("", "Admin", "Manage questions\n& view reports", new Color(190, 70, 58));
        JButton compBtn = roleBtn("", "Competitor", "Take a quiz &\nearn scores", new Color(45, 155, 105));

        adminBtn.addActionListener(e -> openAdminLogin());
        compBtn.addActionListener(e -> openCompetitorSetup());

        cards.add(adminBtn);
        cards.add(compBtn);
        bg.add(cards, BorderLayout.CENTER);

        // Footer
        footer = new JLabel("", SwingConstants.CENTER);
        footer.setFont(new Font("Segoe UI", Font.ITALIC, 10));
        footer.setForeground(new Color(185, 215, 238));
        footer.setBorder(BorderFactory.createEmptyBorder(0, 0, 14, 0));
        bg.add(footer, BorderLayout.SOUTH);

        setContentPane(bg);
    }

    private JButton roleBtn(String icon, String role, String desc, Color col) {
        JButton b = new JButton("<html><center><span style='font-size:22px'>"
                + icon + "</span><br><b>" + role + "</b><br><small>"
                + desc.replace("\n", "<br>") + "</small></center></html>") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? col.brighter() : col);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setContentAreaFilled(false);
        b.setOpaque(false);
        b.setBackground(col);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        b.setBorder(BorderFactory.createEmptyBorder(18, 14, 18, 14));
        return b;
    }

    private void openAdminLogin() {
        new AdminLoginGUI(this, manager).setVisible(true);
        setVisible(false);
    }

    private void openCompetitorSetup() {
        new CompetitorSetupGUI(this, manager).setVisible(true);
        setVisible(false);
    }

    /** Application entry point */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainMenuGUI().setVisible(true));
    }
}
