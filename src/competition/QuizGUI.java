package competition;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * This is the quiz screen. It shows one question at a time with 4 options.
 * Correct answer gives 1 point.
 */
public class QuizGUI extends JFrame {

    private final JFrame      parent;
    private final Manager     manager;
    private final Competitor  competitor;
    private final List<Question> questions;
    private final int[]       scoreArr = new int[5]; // keeps the marks for each question
    private int currIdx = 0;

    private JLabel       progressLabel, questionLabel, feedbackLabel;
    private JRadioButton optA, optB, optC, optD;
    private ButtonGroup  group;
    private JButton      nextBtn;
    private JProgressBar progressBar;

    public QuizGUI(JFrame parent, Manager manager, Competitor competitor) {
        this.parent     = parent;
        this.manager    = manager;
        this.competitor = competitor;
        this.questions  = manager.getQuestionsByLevel(competitor.getLevel());
        setTitle("Quiz" + competitor.getLevel() + "  |  " + competitor.getName().getFullName());
        setSize(640, 430);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);

        if (questions.isEmpty()) {
            JOptionPane.showMessageDialog(null,
                "No questions available for " + competitor.getLevel() + ".\nAsk admin to add questions.",
                "No Questions", JOptionPane.WARNING_MESSAGE);
            parent.setVisible(true);
            dispose();
            return;
        }
        // Only taking 5 questions because the score array has 5 spots
        while (questions.size() > 5) questions.remove(questions.size()-1);

        buildUI();
        load(0);
    }

    private void buildUI() {
        JPanel main = new JPanel(new BorderLayout(12,12));
        main.setBackground(new Color(235,242,248));
        main.setBorder(BorderFactory.createEmptyBorder(18,22,18,22));

        // Top part with question number and progress
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        progressLabel = new JLabel("Question 1 of " + questions.size());
        progressLabel.setFont(new Font("Segoe UI",Font.BOLD,14));
        progressLabel.setForeground(new Color(31,105,160));
        JLabel infoLbl = new JLabel(competitor.getName().getFirstName() + "  " + competitor.getLevel());
        infoLbl.setFont(new Font("Segoe UI",Font.PLAIN,12));
        infoLbl.setForeground(new Color(85,95,105));
        top.add(progressLabel, BorderLayout.WEST);
        top.add(infoLbl, BorderLayout.EAST);
        progressBar = new JProgressBar(0, questions.size());
        progressBar.setForeground(new Color(35,158,113));
        progressBar.setBackground(new Color(205,220,235));
        progressBar.setBorderPainted(false);
        progressBar.setPreferredSize(new Dimension(0,9));
        JPanel topWrap = new JPanel(new BorderLayout(0,6));
        topWrap.setOpaque(false);
        topWrap.add(top, BorderLayout.NORTH);
        topWrap.add(progressBar, BorderLayout.SOUTH);
        main.add(topWrap, BorderLayout.NORTH);

        // Main question box
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(190,210,225),1,true),
            BorderFactory.createEmptyBorder(17,22,17,22)));
        GridBagConstraints g = new GridBagConstraints();
        g.insets=new Insets(8,5,8,5); g.fill=GridBagConstraints.HORIZONTAL; g.weightx=1.0;

        questionLabel = new JLabel("<html>Question</html>");
        questionLabel.setFont(new Font("Segoe UI",Font.BOLD,15));
        questionLabel.setForeground(new Color(25,35,55));
        g.gridx=0; g.gridy=0; g.gridwidth=2; card.add(questionLabel,g);

        group = new ButtonGroup();
        optA=radio(); optB=radio(); optC=radio(); optD=radio();
        JRadioButton[] opts={optA,optB,optC,optD};
        for(int i=0;i<4;i++){ g.gridy=i+1; g.gridwidth=2; card.add(opts[i],g); }

        feedbackLabel = new JLabel(" ", SwingConstants.CENTER);
        feedbackLabel.setFont(new Font("Segoe UI",Font.BOLD,13));
        g.gridy=5; card.add(feedbackLabel,g);
        main.add(card, BorderLayout.CENTER);

        // Bottom button
        JPanel bot = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bot.setOpaque(false);
        nextBtn = new JButton("Next âžœ");
        nextBtn.setBackground(new Color(31,105,160)); nextBtn.setForeground(Color.WHITE);
        nextBtn.setFocusPainted(false); nextBtn.setBorderPainted(false);
        nextBtn.setFont(new Font("Segoe UI",Font.BOLD,14));
        nextBtn.setPreferredSize(new Dimension(130,38));
        nextBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        nextBtn.addActionListener(e -> handleNext());
        bot.add(nextBtn);
        main.add(bot, BorderLayout.SOUTH);
        setContentPane(main);
    }

    private void load(int idx) {
        Question q = questions.get(idx);
        progressLabel.setText("Question " + (idx+1) + " of " + questions.size());
        progressBar.setValue(idx+1);
        questionLabel.setText("<html><body style='width:450px'>"+(idx+1)+". "+q.getQuestion()+"</body></html>");
        optA.setText("A.  "+q.getOptionA()); optB.setText("B.  "+q.getOptionB());
        optC.setText("C.  "+q.getOptionC()); optD.setText("D.  "+q.getOptionD());
        for(JRadioButton r:new JRadioButton[]{optA,optB,optC,optD}){
            r.setForeground(new Color(30,40,60)); r.setEnabled(true);
        }
        group.clearSelection();
        feedbackLabel.setText(" ");
        nextBtn.setText(idx==questions.size()-1 ? "Finish“" : "Next");
        nextBtn.setEnabled(true);
    }

    private void handleNext() {
        JRadioButton sel = selected();
        if (sel==null){ JOptionPane.showMessageDialog(this,"Please choose an answer."); return; }
        String chosen  = sel==optA?"A":sel==optB?"B":sel==optC?"C":"D";
        String correct = questions.get(currIdx).getAnswer();
        boolean right  = chosen.equals(correct);
        // 1 if correct, 0 if wrong
        scoreArr[currIdx] = right ? 1 : 0;
        if (right){ feedbackLabel.setForeground(new Color(35,158,113)); feedbackLabel.setText("Correct!"); }
        else      { feedbackLabel.setForeground(new Color(220,70,60));
                    feedbackLabel.setText("Wrong! Correct: "+correct); }
        optA.setEnabled(false); optB.setEnabled(false);
        optC.setEnabled(false); optD.setEnabled(false);
        nextBtn.setEnabled(false);
        new Timer(900, e -> {
            currIdx++;
            if (currIdx < questions.size()) load(currIdx);
            else finish();
        }) {{ setRepeats(false); start(); }};
    }

    private void finish() {
        // Saving the final scores for this competitor
        competitor.setScores(scoreArr);
        manager.updateCompetitorScores(competitor);
        manager.refresh();
        dispose();
        new ResultGUI(parent, manager, competitor, questions, scoreArr).setVisible(true);
    }

    private JRadioButton selected() {
        for(JRadioButton r:new JRadioButton[]{optA,optB,optC,optD}) if(r.isSelected()) return r;
        return null;
    }
    private JRadioButton radio() {
        JRadioButton r=new JRadioButton(); r.setFont(new Font("Segoe UI",Font.PLAIN,13));
        r.setOpaque(false); group.add(r); return r;
    }
}