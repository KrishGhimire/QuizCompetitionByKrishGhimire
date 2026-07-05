package competition;

/**
 * Represents a single quiz question with 4 answer options.
 */
public class Question {

    private int    id;
    private String question;
    private String optionA, optionB, optionC, optionD;
    private String answer;      // "A", "B", "C", or "D"
    private String difficulty;  // Beginner / Intermediate / Advanced

    /**
     * Full constructor (used when reading from DB).
     * @param id         database ID
     * @param question   question text
     * @param a          option A text
     * @param b          option B text
     * @param c          option C text
     * @param d          option D text
     * @param answer     correct option letter
     * @param difficulty difficulty level
     */
    public Question(int id, String question,
                    String a, String b, String c, String d,
                    String answer, String difficulty) {
        this.id = id; this.question = question;
        this.optionA = a; this.optionB = b;
        this.optionC = c; this.optionD = d;
        this.answer = answer; this.difficulty = difficulty;
    }

    /** Constructor without id — for adding new questions. */
    public Question(String question, String a, String b, String c, String d,
                    String answer, String difficulty) {
        this(0, question, a, b, c, d, answer, difficulty);
    }

    // ── Getters ──────────────────────────────────────────────
    public int    getId()         { return id; }
    public String getQuestion()   { return question; }
    public String getOptionA()    { return optionA; }
    public String getOptionB()    { return optionB; }
    public String getOptionC()    { return optionC; }
    public String getOptionD()    { return optionD; }
    public String getAnswer()     { return answer; }
    public String getDifficulty() { return difficulty; }

    // ── Setters ──────────────────────────────────────────────
    public void setQuestion(String q)   { this.question   = q; }
    public void setOptionA(String a)    { this.optionA    = a; }
    public void setOptionB(String b)    { this.optionB    = b; }
    public void setOptionC(String c)    { this.optionC    = c; }
    public void setOptionD(String d)    { this.optionD    = d; }
    public void setAnswer(String ans)   { this.answer     = ans; }
    public void setDifficulty(String d) { this.difficulty = d; }

    @Override
    public String toString() {
        return "[" + id + "] " + question + " (" + difficulty + ")";
    }
}