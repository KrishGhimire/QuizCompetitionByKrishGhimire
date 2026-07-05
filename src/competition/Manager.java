package competition;

import java.util.List;

/**
 * Coordinates the main application logic.
 * Acts as the bridge between the GUI and the data layer (CompetitorList, QuestionDAO).

 */
public class Manager {

    private final CompetitorList competitorList = new CompetitorList();
    private final QuestionDAO    questionDAO    = new QuestionDAO();

    /**
     * Loads all competitor data from the database.
     * Should be called once on application start-up.
     */
    public void init() {
        competitorList.loadFromDB();
    }

    // ── Competitor operations ─────────────────────────────────

    /**
     * Adds a new competitor to the system.
     * @param c Competitor to add
     * @return true if successfully saved to DB
     */
    public boolean addCompetitor(Competitor c) {
        return competitorList.addCompetitor(c);
    }

    /**
     * Updates a competitor's scores after a quiz.
     * @param c Competitor with updated scores
     * @return true if DB update succeeded
     */
    public boolean updateCompetitorScores(Competitor c) {
        return competitorList.updateScores(c);
    }

    /**
     * Removes a competitor from the system.
     * @param competitorId ID to remove
     * @return true if deletion succeeded
     */
    public boolean removeCompetitor(int competitorId) {
        return competitorList.deleteCompetitor(competitorId);
    }

    /**
     * Finds a competitor by their ID.
     * @param id competitor ID
     * @return Competitor or null
     */
    public Competitor findCompetitor(int id) {
        return competitorList.findById(id);
    }

    /**
     * Returns all competitors.
     * @return unmodifiable list
     */
    public List<Competitor> getAllCompetitors() {
        return competitorList.getAllCompetitors();
    }

    /**
     * Returns competitors filtered by difficulty level.
     * @param level Beginner / Intermediate / Advanced
     * @return filtered list
     */
    public List<Competitor> getCompetitorsByLevel(String level) {
        return competitorList.getByLevel(level);
    }

    /**
     * Returns the top-scoring competitor overall.
     * @return top Competitor or null
     */
    public Competitor getTopCompetitor() {
        return competitorList.getTopCompetitor();
    }

    /**
     * Generates the full competition report.
     * @return formatted report string
     */
    public String generateReport() {
        return competitorList.generateReport();
    }

    /**
     * Reloads competitor data from the database.
     */
    public void refresh() {
        competitorList.loadFromDB();
    }

    // ── Question operations ───────────────────────────────────

    /**
     * Returns all quiz questions.
     * @return list of Question objects
     */
    public List<Question> getAllQuestions() {
        return questionDAO.getAllQuestions();
    }

    /**
     * Returns shuffled questions for a given level.
     * @param level difficulty level
     * @return shuffled question list
     */
    public List<Question> getQuestionsByLevel(String level) {
        return questionDAO.getByDifficulty(level);
    }

    /**
     * Adds a new question to the question bank.
     * @param q Question to add
     * @return true if saved successfully
     */
    public boolean addQuestion(Question q) {
        return questionDAO.addQuestion(q);
    }

    /**
     * Updates an existing question.
     * @param q updated Question
     * @return true if saved successfully
     */
    public boolean updateQuestion(Question q) {
        return questionDAO.updateQuestion(q);
    }

    /**
     * Deletes a question by ID.
     * @param id question ID
     * @return true if deleted
     */
    public boolean deleteQuestion(int id) {
        return questionDAO.deleteQuestion(id);
    }
}