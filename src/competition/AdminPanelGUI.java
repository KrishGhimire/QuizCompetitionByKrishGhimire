package competition;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * There are two tabs in the Admin Panel first is the Question_Manager and 2nd is the Competitor_Report.
 */
public class AdminPanelGUI extends JFrame {

    private final JFrame   parent;
    private final Manager  manager;
    private DefaultTableModel qModel;
    private JTable qTable;

    public AdminPanelGUI(JFrame parent, Manager manager) {
        this.parent  = parent;
        this.manager = manager;
        setTitle("Admin Panel");
        setSize(860, 540);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        buildUI();
    }

    private void buildUI() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabs.addTab("  Question Manager", buildQuestionTab());
        tabs.addTab("  Competitor Report", buildReportTab());
        tabs.addTab("  Competitors",       buildCompetitorTab());

        JPanel outer = new JPanel(new BorderLayout());
        outer.add(tabs, BorderLayout.CENTER);

        // Logout button
        JButton logout = new JButton("🚪 Logout");
        logout.setBackground(new Color(149,165,166)); logout.setForeground(Color.WHITE);
        logout.setFocusPainted(false); logout.setBorderPainted(false);
        logout.setFont(new Font("Segoe UI",Font.BOLD,12));
        logout.addActionListener(e -> { parent.setVisible(true); dispose(); });
        JPanel bot = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bot.add(logout);
        outer.add(bot, BorderLayout.SOUTH);
        setContentPane(outer);
    }

    // ── Question Manager Tab ──────────────────────────────────
    private JPanel buildQuestionTab() {
        JPanel p = new JPanel(new BorderLayout(5,5));
        p.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        String[] cols = {"ID","Question","A","B","C","D","Ans","Level"};
        qModel = new DefaultTableModel(cols,0) {
            @Override public boolean isCellEditable(int r,int c) { return false; }
        };
        qTable = new JTable(qModel);
        qTable.setRowHeight(24);
        qTable.setFont(new Font("Segoe UI",Font.PLAIN,12));
        qTable.getTableHeader().setFont(new Font("Segoe UI",Font.BOLD,12));
        qTable.getColumnModel().getColumn(1).setPreferredWidth(240);
        p.add(new JScrollPane(qTable), BorderLayout.CENTER);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT,10,5));
        JButton add    = btn("+ Add",    new Color(39,174,96));
        JButton edit   = btn(" Edit",   new Color(41,128,185));
        JButton delete = btn(" Delete", new Color(231,76,60));
        add.addActionListener(e    -> openQForm(null));
        edit.addActionListener(e   -> editQ());
        delete.addActionListener(e -> deleteQ());
        btns.add(add); btns.add(edit); btns.add(delete);
        p.add(btns, BorderLayout.SOUTH);

        loadQTable();
        return p;
    }

    void loadQTable() {
        qModel.setRowCount(0);
        for (Question q : manager.getAllQuestions()) {
            qModel.addRow(new Object[]{q.getId(), q.getQuestion(),
                q.getOptionA(), q.getOptionB(), q.getOptionC(), q.getOptionD(),
                q.getAnswer(), q.getDifficulty()});
        }
    }

    private void editQ() {
        int row = qTable.getSelectedRow();
        if (row < 0) { warn("Select a question first."); return; }
        int id = (int) qModel.getValueAt(row, 0);
        manager.getAllQuestions().stream().filter(q->q.getId()==id).findFirst()
               .ifPresent(q -> new QuestionFormGUI(this, manager, q).setVisible(true));
    }

    private void deleteQ() {
        int row = qTable.getSelectedRow();
        if (row < 0) { warn("Select a question first."); return; }
        int id = (int) qModel.getValueAt(row, 0);
        if (JOptionPane.showConfirmDialog(this,"Delete question "+id+"?","Confirm",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            if (manager.deleteQuestion(id)) { loadQTable(); info("Deleted."); }
            else warn("Delete failed.");
        }
    }

    private void openQForm(Question q) { new QuestionFormGUI(this, manager, q).setVisible(true); }

    // ── Reports Tab Area ────────────────────────────────────────────
    private JPanel buildReportTab() {
        JPanel p = new JPanel(new BorderLayout(5,5));
        p.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        JTextArea area = new JTextArea();
        area.setFont(new Font("Courier New", Font.PLAIN, 12));
        area.setEditable(false);
        area.setBackground(new Color(245,248,252));
        JScrollPane scroll = new JScrollPane(area);
        p.add(scroll, BorderLayout.CENTER);

        JButton refresh = btn("🔄 Refresh Report", new Color(142,68,173));
        refresh.addActionListener(e -> {
            manager.refresh();
            area.setText(manager.generateReport());
        });
        JPanel bot = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bot.add(refresh);
        p.add(bot, BorderLayout.SOUTH);

        // Loading at the very start
        manager.refresh();
        area.setText(manager.generateReport());
        return p;
    }

    // ── Competitor Tab ────────────────────────────────────────
    private JPanel buildCompetitorTab() {
        JPanel p = new JPanel(new BorderLayout(5,5));
        p.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        String[] cols = {"ID","Name","Level","Age","S1","S2","S3","S4","S5","Overall"};
        DefaultTableModel model = new DefaultTableModel(cols,0){
            @Override public boolean isCellEditable(int r,int c){return false;}
        };
        JTable table = new JTable(model);
        table.setRowHeight(24);
        table.setFont(new Font("Segoe UI",Font.PLAIN,12));
        table.getTableHeader().setFont(new Font("Segoe UI",Font.BOLD,12));
        table.getColumnModel().getColumn(1).setPreferredWidth(160);

        // To Search by ID
        JTextField idField = new JTextField(8);
        JButton searchBtn  = btn("🔍 Find by ID", new Color(41,128,185));
        JButton allBtn     = btn("Show All",       new Color(149,165,166));

        Runnable loadAll = () -> {
            model.setRowCount(0);
            manager.refresh();
            for (Competitor c : manager.getAllCompetitors()) {
                int[] sc = c.getScoreArray();
                model.addRow(new Object[]{c.getCompetitorId(), c.getName().getFullName(),
                    c.getLevel(), c.getAge(), sc[0],sc[1],sc[2],sc[3],sc[4], c.getOverallScore()});
            }
        };
        loadAll.run();

        searchBtn.addActionListener(e -> {
            try {
                int id = Integer.parseInt(idField.getText().trim());
                Competitor c = manager.findCompetitor(id);
                if (c == null) { warn("Competitor "+id+" not found."); return; }
                JOptionPane.showMessageDialog(this, c.getFullDetails()+"\n\n"+c.getShortDetails(),
                        "Competitor Details", JOptionPane.INFORMATION_MESSAGE);
            } catch (NumberFormatException ex) { warn("Enter a valid numeric ID."); }
        });
        allBtn.addActionListener(e -> loadAll.run());

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT,8,5));
        top.add(new JLabel("Competitor ID:")); top.add(idField);
        top.add(searchBtn); top.add(allBtn);

        p.add(top, BorderLayout.NORTH);
        p.add(new JScrollPane(table), BorderLayout.CENTER);
        return p;
    }

    // ── Helpers ───────────────────────────────────────────────
    private JButton btn(String t, Color c) {
        JButton b=new JButton(t); b.setBackground(c); b.setForeground(Color.WHITE);
        b.setFocusPainted(false); b.setBorderPainted(false);
        b.setFont(new Font("Segoe UI",Font.BOLD,12));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }
    private void warn(String m){ JOptionPane.showMessageDialog(this,m,"Warning",JOptionPane.WARNING_MESSAGE); }
    private void info(String m){ JOptionPane.showMessageDialog(this,m,"Info",JOptionPane.INFORMATION_MESSAGE); }
}