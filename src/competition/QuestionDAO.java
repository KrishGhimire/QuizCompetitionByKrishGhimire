package competition;

import java.sql.*;
import java.util.*;

/**
 * Handles all database operations (CRUD) for the Questions table.
 */
public class QuestionDAO {

    /**
     * Returns all questions from the database.
     * @return list of Question objects
     */
    public List<Question> getAllQuestions() {
        List<Question> list = new ArrayList<>();
        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM Questions")) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) { System.err.println("getAllQuestions: " + e.getMessage()); }
        return list;
    }

    /**
     * Returns shuffled questions for a given difficulty.
     * @param level Beginner / Intermediate / Advanced
     * @return shuffled list
     */
    public List<Question> getByDifficulty(String level) {
        List<Question> list = new ArrayList<>();
        String sql = "SELECT * FROM Questions WHERE difficulty=?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, level);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) { System.err.println("getByDifficulty: " + e.getMessage()); }
        Collections.shuffle(list);
        return list;
    }

    /**
     * Inserts a new question into the database.
     * @param q Question to insert
     * @return true if successful
     */
    public boolean addQuestion(Question q) {
        String sql = "INSERT INTO Questions (question,option_a,option_b,option_c,option_d,answer,difficulty) VALUES(?,?,?,?,?,?,?)";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, q.getQuestion()); ps.setString(2, q.getOptionA());
            ps.setString(3, q.getOptionB());  ps.setString(4, q.getOptionC());
            ps.setString(5, q.getOptionD());  ps.setString(6, q.getAnswer());
            ps.setString(7, q.getDifficulty());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { System.err.println("addQuestion: " + e.getMessage()); return false; }
    }

    /**
     * Updates an existing question.
     * @param q Question with updated values and valid id
     * @return true if successful
     */
    public boolean updateQuestion(Question q) {
        String sql = "UPDATE Questions SET question=?,option_a=?,option_b=?,option_c=?,option_d=?,answer=?,difficulty=? WHERE id=?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, q.getQuestion()); ps.setString(2, q.getOptionA());
            ps.setString(3, q.getOptionB());  ps.setString(4, q.getOptionC());
            ps.setString(5, q.getOptionD());  ps.setString(6, q.getAnswer());
            ps.setString(7, q.getDifficulty()); ps.setInt(8, q.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { System.err.println("updateQuestion: " + e.getMessage()); return false; }
    }

    /**
     * Deletes a question by ID.
     * @param id question ID to delete
     * @return true if successful
     */
    public boolean deleteQuestion(int id) {
        try (PreparedStatement ps = DatabaseConnection.getConnection()
                .prepareStatement("DELETE FROM Questions WHERE id=?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { System.err.println("deleteQuestion: " + e.getMessage()); return false; }
    }

    private Question map(ResultSet rs) throws SQLException {
        return new Question(rs.getInt("id"), rs.getString("question"),
            rs.getString("option_a"), rs.getString("option_b"),
            rs.getString("option_c"), rs.getString("option_d"),
            rs.getString("answer"),   rs.getString("difficulty"));
    }
}