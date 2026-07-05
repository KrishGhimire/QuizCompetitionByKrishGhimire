package competition;

import javax.swing.*;
import java.awt.*;

/**
 * This is the main screen where user writes their details for logging in .
 */
public class CompetitorSetupGUI extends JFrame {

    private final JFrame  parent;
    private final Manager manager;

    private JTextField firstField, middleField, lastField, ageField;
    private JComboBox<String> levelBox;

    public CompetitorSetupGUI(JFrame parent, Manager manager) {
        this.parent  = parent;
        this.manager = manager;
        setTitle("Competitor Registration");
        setSize(450, 420);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);
        buildUI();
    }

    private void buildUI() {
        JPanel bg = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2=(Graphics2D)g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0,0,new Color(31,142,111),0,getHeight(),new Color(38,190,166)));
                g2.fillRect(0,0,getWidth(),getHeight());
            }
        };
        bg.setLayout(new BorderLayout());

        JLabel title = new JLabel("Competitor Registration", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI",Font.BOLD,24));
        title.setForeground(Color.WHITE);
        title.setBorder(BorderFactory.createEmptyBorder(26,0,10,0));
        bg.add(title, BorderLayout.NORTH);

        // Main white box for the form
        JPanel card = new JPanel(new GridBagLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0,0,getWidth(),getHeight(),22,22);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(22,32,22,32));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(9,5,9,5);
        g.fill = GridBagConstraints.HORIZONTAL;

        firstField  = field(); middleField = field();
        lastField   = field(); ageField    = field();
        levelBox    = new JComboBox<>(new String[]{"Beginner","Intermediate","Advanced"});
        levelBox.setFont(new Font("Segoe UI",Font.PLAIN,13));

        String[][] rows = {{"First Name:", null}, {"Middle Name:", null},
                           {"Last Name:", null}, {"Age:", null}, {"Difficulty:", null}};
        JComponent[] comps = {firstField, middleField, lastField, ageField, levelBox};

        for (int i=0;i<comps.length;i++) {
            g.gridx=0; g.gridy=i; g.gridwidth=1;
            JLabel l=new JLabel(rows[i][0]); l.setFont(new Font("Segoe UI",Font.BOLD,13)); card.add(l,g);
            g.gridx=1; card.add(comps[i],g);
        }

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER,15,0));
        btnRow.setOpaque(false);
        JButton start = btn("Start Quiz", new Color(35,158,113));
        JButton back  = btn("Back",        new Color(119,136,153));
        start.addActionListener(e -> startQuiz());
        back.addActionListener(e  -> goBack());
        btnRow.add(start); btnRow.add(back);
        g.gridx=0; g.gridy=5; g.gridwidth=2; card.add(btnRow,g);

        JPanel wrap = new JPanel(new GridBagLayout());
        wrap.setOpaque(false);
        wrap.add(card);
        bg.add(wrap, BorderLayout.CENTER);
        setContentPane(bg);
    }

    private void startQuiz() {
        String first  = firstField.getText().trim();
        String middle = middleField.getText().trim();
        String last   = lastField.getText().trim();
        String ageStr = ageField.getText().trim();
        String level  = (String) levelBox.getSelectedItem();

        if (first.isEmpty() || last.isEmpty() || ageStr.isEmpty()) {
            JOptionPane.showMessageDialog(this,"Please fill in First Name, Last Name, and Age.","Error",JOptionPane.ERROR_MESSAGE);
            return;
        }
        int age;
        try { age = Integer.parseInt(ageStr); if (age<=0 || age>120) throw new NumberFormatException(); }
        catch (NumberFormatException ex) { JOptionPane.showMessageDialog(this,"Enter a valid age (1-120).","Error",JOptionPane.ERROR_MESSAGE); return; }

        Name name       = new Name(first, middle, last);
        Competitor comp = new Competitor(name, level, age);
        // Already saving it so user has its own unique id displayed at the end and start
        manager.addCompetitor(comp);

        dispose();
        new QuizGUI(parent, manager, comp).setVisible(true);
    }

    private void goBack() { parent.setVisible(true); dispose(); }

    private JTextField field() {
        JTextField f = new JTextField(16);
        f.setFont(new Font("Segoe UI",Font.PLAIN,13));
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(210,220,225)),
                BorderFactory.createEmptyBorder(5,7,5,7)));
        return f;
    }
    private JButton btn(String t, Color c) {
        JButton b=new JButton(t) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? c.brighter() : c);
                g2.fillRoundRect(0,0,getWidth(),getHeight(),16,16);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setContentAreaFilled(false); b.setOpaque(false); b.setBackground(c); b.setForeground(Color.WHITE);
        b.setFocusPainted(false); b.setBorderPainted(false);
        b.setFont(new Font("Segoe UI",Font.BOLD,13));
        b.setPreferredSize(new Dimension(130,36));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }
}