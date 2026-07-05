package competition;

import javax.swing.*;
import java.awt.*;

/**
 * Dialog for adding or editing a quiz question.
 * Pass null as existing to open in "add" mode.
 */
public class QuestionFormGUI extends JDialog {

    private final AdminPanelGUI admin;
    private final Manager       manager;
    private final Question      existing;

    private JTextArea   questionArea;
    private JTextField  aF, bF, cF, dF;
    private JComboBox<String> ansBox, diffBox;

    public QuestionFormGUI(AdminPanelGUI parent, Manager manager, Question existing) {
        super(parent, existing == null ? "Add Question" : "Edit Question", true);
        this.admin    = parent;
        this.manager  = manager;
        this.existing = existing;
        setSize(510, 430);
        setLocationRelativeTo(parent);
        setResizable(false);
        buildUI();
        if (existing != null) populate();
    }

    private void buildUI() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(BorderFactory.createEmptyBorder(15,20,15,20));
        p.setBackground(new Color(245,245,250));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6,5,6,5);
        g.fill   = GridBagConstraints.HORIZONTAL;

        // Question text
        g.gridx=0; g.gridy=0; g.gridwidth=1; p.add(bold("Question:"), g);
        questionArea = new JTextArea(3,30);
        questionArea.setLineWrap(true); questionArea.setWrapStyleWord(true);
        questionArea.setFont(new Font("Segoe UI",Font.PLAIN,13));
        g.gridx=1; g.gridwidth=3; p.add(new JScrollPane(questionArea), g);

        // Options
        String[] lbl = {"Option A:","Option B:","Option C:","Option D:"};
        aF = new JTextField(26); bF = new JTextField(26);
        cF = new JTextField(26); dF = new JTextField(26);
        JTextField[] flds = {aF,bF,cF,dF};
        for (int i=0;i<4;i++) {
            g.gridx=0; g.gridy=i+1; g.gridwidth=1; p.add(bold(lbl[i]),g);
            flds[i].setFont(new Font("Segoe UI",Font.PLAIN,13));
            g.gridx=1; g.gridwidth=3; p.add(flds[i],g);
        }

        // Answer / difficulty
        g.gridx=0; g.gridy=5; g.gridwidth=1; p.add(bold("Answer:"),g);
        ansBox = new JComboBox<>(new String[]{"A","B","C","D"});
        g.gridx=1; g.gridwidth=1; p.add(ansBox,g);
        g.gridx=2; p.add(bold("Level:"),g);
        diffBox = new JComboBox<>(new String[]{"Beginner","Intermediate","Advanced"});
        g.gridx=3; p.add(diffBox,g);

        // Buttons
        JPanel row = new JPanel(new FlowLayout(FlowLayout.CENTER,15,0));
        row.setOpaque(false);
        JButton save   = btn("💾 Save",  new Color(39,174,96));
        JButton cancel = btn("Cancel",   new Color(149,165,166));
        save.addActionListener(e   -> save());
        cancel.addActionListener(e -> dispose());
        row.add(save); row.add(cancel);
        g.gridx=0; g.gridy=6; g.gridwidth=4; p.add(row,g);
        setContentPane(p);
    }

    private void populate() {
        questionArea.setText(existing.getQuestion());
        aF.setText(existing.getOptionA()); bF.setText(existing.getOptionB());
        cF.setText(existing.getOptionC()); dF.setText(existing.getOptionD());
        ansBox.setSelectedItem(existing.getAnswer());
        diffBox.setSelectedItem(existing.getDifficulty());
    }

    private void save() {
        String q=questionArea.getText().trim(), a=aF.getText().trim(),
               b=bF.getText().trim(), c=cF.getText().trim(), d=dF.getText().trim();
        if (q.isEmpty()||a.isEmpty()||b.isEmpty()||c.isEmpty()||d.isEmpty()) {
            JOptionPane.showMessageDialog(this,"All fields are required.","Error",JOptionPane.ERROR_MESSAGE);
            return;
        }
        String ans=(String)ansBox.getSelectedItem(), diff=(String)diffBox.getSelectedItem();
        boolean ok;
        if (existing==null) ok = manager.addQuestion(new Question(q,a,b,c,d,ans,diff));
        else {
            existing.setQuestion(q); existing.setOptionA(a); existing.setOptionB(b);
            existing.setOptionC(c);  existing.setOptionD(d);
            existing.setAnswer(ans); existing.setDifficulty(diff);
            ok = manager.updateQuestion(existing);
        }
        if (ok) { admin.loadQTable(); JOptionPane.showMessageDialog(this,"Saved!"); dispose(); }
        else JOptionPane.showMessageDialog(this,"Save failed.","Error",JOptionPane.ERROR_MESSAGE);
    }

    private JLabel bold(String t) { JLabel l=new JLabel(t); l.setFont(new Font("Segoe UI",Font.BOLD,12)); return l; }
    private JButton btn(String t, Color c) {
        JButton b=new JButton(t); b.setBackground(c); b.setForeground(Color.WHITE);
        b.setFocusPainted(false); b.setBorderPainted(false);
        b.setFont(new Font("Segoe UI",Font.BOLD,13));
        b.setPreferredSize(new Dimension(100,34));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }
}