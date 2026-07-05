package competition;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Result screen shown after a competitor finishes the quiz.
 * Shows score summary, competitor details, leaderboard, and full report.
 */
public class ResultGUI extends JFrame {

    private final JFrame      parent;
    private final Manager     manager;
    private final Competitor  competitor;
    private final List<Question> questions;
    private final int[]       scoreArr;

    public ResultGUI(JFrame parent, Manager manager, Competitor competitor,
                     List<Question> questions, int[] scoreArr) {
        this.parent     = parent;
        this.manager    = manager;
        this.competitor = competitor;
        this.questions  = questions;
        this.scoreArr   = scoreArr;
        setTitle("Quiz Result – " + competitor.getName().getFullName());
        setSize(650, 520);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        buildUI();
    }

    private void buildUI() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI",Font.BOLD,13));
        tabs.addTab("📋  Your Result",   buildResultTab());
        tabs.addTab("🏆  Leaderboard",   buildLeaderTab());
        tabs.addTab("📊  Full Report",   buildReportTab());
        add(tabs);
    }

    // ── Result Tab ────────────────────────────────────────────
    private JPanel buildResultTab() {
        JPanel p = new JPanel(new BorderLayout(10,10));
        p.setBorder(BorderFactory.createEmptyBorder(18,20,18,20));
        p.setBackground(Color.WHITE);

        int correct = 0; for (int s:scoreArr) correct+=s;
        int total   = questions.size();
        int pct     = total==0?0:(int)Math.round(correct*100.0/total);
        String grade= pct>=80?"A":pct>=60?"B":pct>=40?"C":"F";
        Color  gcol = pct>=80?new Color(39,174,96):pct>=60?new Color(41,128,185)
                    : pct>=40?new Color(243,156,18):new Color(231,76,60);

        // Summary card
        JPanel card = new JPanel(new GridLayout(6,1,0,6));
        card.setBackground(new Color(245,248,252));
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200,215,230),1,true),
            BorderFactory.createEmptyBorder(14,24,14,24)));
        addRow(card,"Competitor", competitor.getName().getFullName()+" (ID: "+competitor.getCompetitorId()+")");
        addRow(card,"Level",      competitor.getLevel());
        addRow(card,"Age",        String.valueOf(competitor.getAge()));
        addRow(card,"Score",      correct+" / "+total);
        addRow(card,"Percentage", pct+"%");
        JLabel gl=new JLabel("Grade:   "+grade); gl.setFont(new Font("Segoe UI",Font.BOLD,20)); gl.setForeground(gcol);
        card.add(gl);
        p.add(card, BorderLayout.NORTH);

        // Progress bar
        JProgressBar bar=new JProgressBar(0,100); bar.setValue(pct);
        bar.setStringPainted(true); bar.setString(pct+"%");
        bar.setForeground(gcol); bar.setBorderPainted(false);
        bar.setFont(new Font("Segoe UI",Font.BOLD,12));
        bar.setPreferredSize(new Dimension(0,26));
        JPanel barWrap=new JPanel(new BorderLayout());
        barWrap.setOpaque(false); barWrap.setBorder(BorderFactory.createEmptyBorder(10,0,10,0));
        barWrap.add(bar);
        p.add(barWrap, BorderLayout.CENTER);

        // Short details box
        JTextArea det=new JTextArea(competitor.getShortDetails()+"\n\n"+competitor.getFullDetails());
        det.setFont(new Font("Courier New",Font.PLAIN,12));
        det.setEditable(false); det.setBackground(new Color(248,252,255));
        det.setBorder(BorderFactory.createEmptyBorder(8,10,8,10));
        p.add(new JScrollPane(det), BorderLayout.SOUTH);

        // Buttons
        JPanel btns=new JPanel(new FlowLayout(FlowLayout.CENTER,15,8));
        btns.setOpaque(false);
        JButton retry=btn("🔄 Play Again",new Color(41,128,185));
        JButton menu =btn("🏠 Main Menu", new Color(39,174,96));
        retry.addActionListener(e->retry()); menu.addActionListener(e->goMenu());
        btns.add(retry); btns.add(menu);

        JPanel south=new JPanel(new BorderLayout());
        south.setOpaque(false); south.add(btns);
        p.add(south, BorderLayout.SOUTH);
        return p;
    }

    // ── Leaderboard Tab ───────────────────────────────────────
    private JPanel buildLeaderTab() {
        JPanel p=new JPanel(new BorderLayout(5,5));
        p.setBorder(BorderFactory.createEmptyBorder(12,12,12,12));
        p.setBackground(Color.WHITE);

        String[] cols={"Rank","ID","Name","Level","Age","S1","S2","S3","S4","S5","Overall"};
        DefaultTableModel m=new DefaultTableModel(cols,0){ @Override public boolean isCellEditable(int r,int c){return false;} };
        JTable t=new JTable(m);
        t.setRowHeight(24); t.setFont(new Font("Segoe UI",Font.PLAIN,12));
        t.getTableHeader().setFont(new Font("Segoe UI",Font.BOLD,12));
        t.getColumnModel().getColumn(2).setPreferredWidth(160);

        List<Competitor> all = new java.util.ArrayList<>(manager.getAllCompetitors());
        all.sort((a,b)->Double.compare(b.getOverallScore(),a.getOverallScore()));
        int rank=1;
        for(Competitor c:all){
            int[] sc=c.getScoreArray();
            m.addRow(new Object[]{rank++,c.getCompetitorId(),c.getName().getFullName(),
                c.getLevel(),c.getAge(),sc[0],sc[1],sc[2],sc[3],sc[4],c.getOverallScore()});
        }
        p.add(new JScrollPane(t), BorderLayout.CENTER);
        return p;
    }

    // ── Report Tab ────────────────────────────────────────────
    private JPanel buildReportTab() {
        JPanel p=new JPanel(new BorderLayout(5,5));
        p.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        JTextArea area=new JTextArea(manager.generateReport());
        area.setFont(new Font("Courier New",Font.PLAIN,11));
        area.setEditable(false); area.setBackground(new Color(245,248,252));
        p.add(new JScrollPane(area), BorderLayout.CENTER);
        return p;
    }

    // ── Helpers ───────────────────────────────────────────────
    private void addRow(JPanel p, String label, String value) {
        JLabel l=new JLabel(label+":   "+value);
        l.setFont(new Font("Segoe UI",Font.PLAIN,13));
        l.setForeground(new Color(50,60,80));
        p.add(l);
    }

    private void retry() {
        dispose();
        Name name2=new Name(competitor.getName().getFirstName(),
                            competitor.getName().getMiddleName(),
                            competitor.getName().getLastName());
        Competitor fresh=new Competitor(name2, competitor.getLevel(), competitor.getAge());
        manager.addCompetitor(fresh);
        new QuizGUI(parent, manager, fresh).setVisible(true);
    }

    private void goMenu() { parent.setVisible(true); dispose(); }

    private JButton btn(String t,Color c){
        JButton b=new JButton(t); b.setBackground(c); b.setForeground(Color.WHITE);
        b.setFocusPainted(false); b.setBorderPainted(false);
        b.setFont(new Font("Segoe UI",Font.BOLD,13));
        b.setPreferredSize(new Dimension(140,36));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }
}