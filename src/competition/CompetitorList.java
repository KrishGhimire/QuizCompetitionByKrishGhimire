package competition;

import java.sql.*;
import java.util.*;
import java.util.stream.Collectors;

/**
 * This Sorts many collection of Competitor objects loaded from CompetitionDB file.
 * It gives methods to add, retrieve, search, and generate all the statistical reports.
 *
 *
 *
 * @author Student
 * @version 1.0
 */
public class CompetitorList {

    /** Internal list of all competitors */
    private final List<Competitor> competitors = new ArrayList<>();

    // ── CRUD Based ─────────────────────────────────────────────────

    /**
     * Loads all competitors from the database into the internal list.
     * Clears any previously loaded data before loading.
     */
    public void loadFromDB() {
        competitors.clear();
        String sql = "SELECT * FROM Competitors ORDER BY competitor_id";
        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Name name = new Name(
                    rs.getString("first_name"),
                    rs.getString("middle_name"),
                    rs.getString("last_name")
                );
                int[] sc = {
                    rs.getInt("score1"), rs.getInt("score2"),
                    rs.getInt("score3"), rs.getInt("score4"),
                    rs.getInt("score5")
                };
                competitors.add(new Competitor(
                    rs.getInt("competitor_id"), name,
                    rs.getString("level"), rs.getInt("age"), sc
                ));
            }
        } catch (SQLException e) {
            System.err.println("loadFromDB error: " + e.getMessage());
        }
    }

    /**
     * Inserts a new competitor into the database and then adds to the list.
     * @param c Competitor to add (competitorId will be set after insert)
     * @return true if the insert succeeds in execution
     */
    public boolean addCompetitor(Competitor c) {
        String sql = "INSERT INTO Competitors "
                   + "(first_name,middle_name,last_name,level,age,score1,score2,score3,score4,score5) "
                   + "VALUES (?,?,?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = DatabaseConnection.getConnection()
                .prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getName().getFirstName());
            ps.setString(2, c.getName().getMiddleName());
            ps.setString(3, c.getName().getLastName());
            ps.setString(4, c.getLevel());
            ps.setInt(5, c.getAge());
            int[] sc = c.getScoreArray();
            for (int i = 0; i < 5; i++) ps.setInt(6 + i, sc[i]);
            int rows = ps.executeUpdate();
            if (rows > 0) {
                ResultSet keys = ps.getGeneratedKeys();
                if (keys.next()) c.setCompetitorId(keys.getInt(1));
                competitors.add(c);
                return true;
            }
        } catch (SQLException e) {
            System.err.println("addCompetitor error: " + e.getMessage());
        }
        return false;
    }

    /**
     * Updates already existing competitor's scores in the database.
     * @param c Competitor with updated scores (must have valid competitorId)
     * @return true if the update succeeded
     */
    public boolean updateScores(Competitor c) {
        String sql = "UPDATE Competitors SET score1=?,score2=?,score3=?,score4=?,score5=? "
                   + "WHERE competitor_id=?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            int[] sc = c.getScoreArray();
            for (int i = 0; i < 5; i++) ps.setInt(i + 1, sc[i]);
            ps.setInt(6, c.getCompetitorId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("updateScores error: " + e.getMessage());
        }
        return false;
    }

    /**
     * Deletes a competitor from the database by using their ID.
     * @param competitorId the ID to delete
     * @return true if deletion succeeded
     */
    public boolean deleteCompetitor(int competitorId) {
        String sql = "DELETE FROM Competitors WHERE competitor_id=?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, competitorId);
            boolean ok = ps.executeUpdate() > 0;
            if (ok) competitors.removeIf(c -> c.getCompetitorId() == competitorId);
            return ok;
        } catch (SQLException e) {
            System.err.println("deleteCompetitor error: " + e.getMessage());
        }
        return false;
    }

    // ── Retrieval ────────────────────────────────────────────

    /**
     * Returns all competitors currently loaded in memory.
     * @return unmodifiable list of competitors
     */
    public List<Competitor> getAllCompetitors() {
        return Collections.unmodifiableList(competitors);
    }

    /**
     * Finds a competitor by their Unique ID.
     * @param id competitor ID to search
     * @return matching Competitor, or null if not found
     */
    public Competitor findById(int id) {
        return competitors.stream()
                .filter(c -> c.getCompetitorId() == id)
                .findFirst().orElse(null);
    }

    /**
     * Sends all the competitors at a given difficulty level.
     * @param level Beginner / Intermediate / Advanced
     * @return filtered list
     */
    public List<Competitor> getByLevel(String level) {
        return competitors.stream()
                .filter(c -> c.getLevel().equalsIgnoreCase(level))
                .collect(Collectors.toList());
    }

    // ── Statistics ───────────────────────────────────────────

    /**
     * Returns the competitor with the highest overall score.
     * If two competitors are tied, the first come first served tactic is applied.
     * @return top Competitor, or null if list is empty
     */
    public Competitor getTopCompetitor() {
        return competitors.stream()
                .max(Comparator.comparingDouble(Competitor::getOverallScore))
                .orElse(null);
    }

    /**
     * Calculates the average overall score across all competitors.
     * @return average score rounded to 2 decimal places, or 0.0 if empty
     */
    public double getAverageScore() {
        if (competitors.isEmpty()) return 0.0;
        double sum = competitors.stream().mapToDouble(Competitor::getOverallScore).sum();
        return Math.round((sum / competitors.size()) * 100.0) / 100.0;
    }

    /**
     * Builds a frequency map of individual score values which is upto 5
     * across all competitors and all score slots.
     * @return Map where key = score value, value = frequency count
     */
    public Map<Integer, Integer> getScoreFrequency() {
        Map<Integer, Integer> freq = new TreeMap<>();
        for (Competitor c : competitors) {
            for (int s : c.getScoreArray()) {
                freq.merge(s, 1, Integer::sum);
            }
        }
        return freq;
    }

    /**
     * Returns the total number of competitors in the list.
     * @return count of competitors
     */
    public int getTotalCompetitors() { return competitors.size(); }

    // ── Report Generation ────────────────────────────────────

    /**
     * Generates a full text report including:
     * <ul>
     *   <li>Table of all competitors with scores and overall</li>
     *   <li>Full and short details for each competitor</li>
     *   <li>Statistical summary with frequency table</li>
     * </ul>
     * @return formatted report string
     */
    public String generateReport() {
        StringBuilder sb = new StringBuilder();
        sb.append("=".repeat(75)).append("\n");
        sb.append("                   COMPETITION REPORT\n");
        sb.append("=".repeat(75)).append("\n\n");

        // Competitor table
        sb.append(String.format("%-8s %-22s %-14s %-20s %s%n",
                "ID", "Name", "Level", "Scores", "Overall"));
        sb.append("-".repeat(75)).append("\n");
        for (Competitor c : competitors) {
            int[] sc = c.getScoreArray();
            String scores = sc[0]+" "+sc[1]+" "+sc[2]+" "+sc[3]+" "+sc[4];
            sb.append(String.format("%-8d %-22s %-14s %-20s %.1f%n",
                c.getCompetitorId(), c.getName().getFullName(),
                c.getLevel(), scores, c.getOverallScore()));
        }

        // Full and short details
        sb.append("\n").append("─".repeat(75)).append("\n");
        sb.append("INDIVIDUAL DETAILS\n").append("─".repeat(75)).append("\n\n");
        for (Competitor c : competitors) {
            sb.append(c.getFullDetails()).append("\n");
            sb.append(c.getShortDetails()).append("\n\n");
        }

        // Top competitor
        Competitor top = getTopCompetitor();
        sb.append("─".repeat(75)).append("\n");
        sb.append("TOP COMPETITOR\n").append("─".repeat(75)).append("\n");
        if (top != null) sb.append(top.getFullDetails()).append("\n");

        // Statistics
        sb.append("\n").append("─".repeat(75)).append("\n");
        sb.append("STATISTICAL SUMMARY\n").append("─".repeat(75)).append("\n");
        sb.append("Total competitors : ").append(getTotalCompetitors()).append("\n");
        sb.append("Average score     : ").append(getAverageScore()).append("\n");
        if (top != null) sb.append("Highest score     : ")
            .append(top.getName().getFullName()).append(" (").append(top.getOverallScore()).append(")\n");

        // Frequency table
        sb.append("\nScore Frequency:\n");
        Map<Integer, Integer> freq = getScoreFrequency();
        sb.append(String.format("%-10s", "Score:"));
        freq.keySet().forEach(k -> sb.append(String.format("%-6d", k)));
        sb.append("\n");
        sb.append(String.format("%-10s", "Frequency:"));
        freq.values().forEach(v -> sb.append(String.format("%-6d", v)));
        sb.append("\n").append("=".repeat(75)).append("\n");
        return sb.toString();
    }
}