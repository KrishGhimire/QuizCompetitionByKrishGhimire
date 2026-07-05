package competition;

/**
 * Represents a competitor in the quiz competition.
 * Stores personal details, difficulty level, age, and 5 quiz scores.
 */
public class Competitor {

    private int    competitorId;
    private Name   name;
    private String level;      //  there are 3 levels Beginner, Intermediate, Advanced
    private int    age;        
    private int[]  scores;     // 5 score exact in the total 1 per question

    // ── Constructors

    /**
     * Full constructor used when loading a competitor from the database.
     * @param competitorId unique numeric ID
     * @param name         Name object
     * @param level        difficulty level
     * @param age          competitor's age
     * @param scores       integer array of exactly 5 scores
     */
    public Competitor(int competitorId, Name name, String level, int age, int[] scores) {
        this.competitorId = competitorId;
        this.name         = name;
        this.level        = level;
        this.age          = age;
        this.scores       = scores.length == 5 ? scores : new int[5];
    }

    /**
     * Constructor for a new competitor before database insertion.
     * Scores default to zero.
     * @param name  Name object
     * @param level difficulty level
     * @param age   competitor's age
     */
    public Competitor(Name name, String level, int age) {
        this(0, name, level, age, new int[5]);
    }

    // ── Getters 

    /** @return unique competitor ID */
    public int  getCompetitorId() { return competitorId; }

    /** @return Name object */
    public Name getName()         { return name; }

    /** @return difficulty level string */
    public String getLevel()      { return level; }

    /** @return competitor age */
    public int  getAge()          { return age; }

    /**
     * Returns a copy of the scores array.
     * @return int array of 5 scores
     */
    public int[] getScoreArray()  { return scores.clone(); }

    // ── Setters
    /** @param id new competitor ID */
    public void setCompetitorId(int id)    { this.competitorId = id; }

    /** @param name new Name object */
    public void setName(Name name)         { this.name   = name; }

    /** @param level new difficulty level */
    public void setLevel(String level)     { this.level  = level; }

    /** @param age new age */
    public void setAge(int age)            { this.age    = age; }

    /** @param scores new scores array (must have 5 elements) */
    public void setScores(int[] scores)    { this.scores = scores; }

    /**
     * Sets an individual score at the given index.
     * @param index position (0–4)
     * @param value score value (0–5)
     */
    public void setScore(int index, int value) {
        if (index >= 0 && index < 5) scores[index] = value;
    }

    // ── Score Calculating Area ────────────────────────────────────

    /**
     * Calculates the overall score as the average of the top N scores,
     * where N depends on the level:
     *   Beginner     → top 3 scores
     *   Intermediate → top 4 scores
     *   Advanced     → top 5 scores (all)
     * This rewards higher-level competitors for consistency.
     * @return overall score rounded to 1 decimal place
     */
    public double getOverallScore() {
        int n = switch (level) {
            case "Intermediate" -> 4;
            case "Advanced"     -> 5;
            default             -> 3;   // Beginner
        };
        // Putting All time high on top and then descend as per level and type
        int[] sorted = scores.clone();
        java.util.Arrays.sort(sorted);
        double sum = 0;
        for (int i = sorted.length - 1; i >= sorted.length - n; i--) sum += sorted[i];
        double raw = sum / n;
        return Math.round(raw * 10.0) / 10.0;
    }

    // ── Report Helpers ───────────────────────────────────────

    /**
     * Returns a full-detail string about this competitor.
  
     * @return formatted full details
     */
    public String getFullDetails() {
        StringBuilder sb = new StringBuilder();
        sb.append("Competitor number ").append(competitorId)
          .append(", name ").append(name.getFullName())
          .append(", age ").append(age).append(".\n");
        sb.append(name.getFirstName()).append(" is a ").append(level)
          .append(" and received these scores: ");
        for (int i = 0; i < scores.length; i++) {
            sb.append(scores[i]);
            if (i < scores.length - 1) sb.append(", ");
        }
        sb.append(".\nThis gives ").append(name.getFirstName())
          .append(" an overall score of ").append(getOverallScore()).append(".");
        return sb.toString();
    }

    /**
     * Returns a short summary: competitor number, initials, and overall score.
     * Format: CN {id} ({initials}) has overall score {score}.
     * @return short details string
     */
    public String getShortDetails() {
        return "CN " + competitorId + " (" + name.getInitials()
             + ") has overall score " + getOverallScore() + ".";
    }

    @Override
    public String toString() {
        return getShortDetails();
    }
}