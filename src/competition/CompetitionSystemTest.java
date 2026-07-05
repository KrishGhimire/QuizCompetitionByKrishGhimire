package competition;

import org.junit.jupiter.api.Test;
import java.sql.Connection;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class CompetitionSystemTest {

    // This is for the Database Testing
   
    @Test
    public void testDatabaseConnection() throws Exception {
        Connection conn = DatabaseConnection.getConnection();
        assertNotNull(conn, "Database connection should not be null");
        assertFalse(conn.isClosed(), "Database connection should be open");
    }


    // Admin Module Questions part area

    @Test
    public void testAddAndRetrieveQuestion() {
        QuestionDAO dao = new QuestionDAO();

        Question q = new Question(0,
                "JUnit combined test question?",
                "A", "B", "C", "D",
                "A", "Beginner");

        assertTrue(dao.addQuestion(q), "Question should be inserted");

        List<Question> list = dao.getAllQuestions();
        assertNotNull(list, "Question list should not be null");
        assertTrue(list.size() >= 0);
    }

    @Test
    public void testGetQuestionsByLevel() {
        QuestionDAO dao = new QuestionDAO();
        List<Question> list = dao.getByDifficulty("Beginner");
        assertNotNull(list);
    }


    // Player module : Competitor Logic testing field

    @Test
    public void testCompetitorOverallScoreBeginner() {
        Name name = new Name("John", "", "Doe");
        int[] scores = {5,4,3,2,1};

        Competitor c = new Competitor(1, name, "Beginner", 20, scores);

        
        assertEquals(4.0, c.getOverallScore());
    }

    @Test
    public void testCompetitorOverallScoreAdvanced() {
        Name name = new Name("Anna", "", "Smith");
        int[] scores = {5,5,5,5,5};

        Competitor c = new Competitor(2, name, "Advanced", 22, scores);

        assertEquals(5.0, c.getOverallScore());
    }


    // $ MANAGER TESTS
   
    @Test
    public void testManagerGenerateReport() {
        Manager manager = new Manager();
        manager.init(); // load competitors from DB

        String report = manager.generateReport();

        assertNotNull(report);
        assertTrue(report.contains("COMPETITION REPORT"));
    }

    @Test
    public void testManagerAddQuestion() {
        Manager manager = new Manager();

        Question q = new Question(0,
                "Manager test question?",
                "A", "B", "C", "D",
                "A", "Beginner");

        assertTrue(manager.addQuestion(q));
    }

    // basic test of competetor list

    @Test
    public void testEmptyAverageScore() {
        CompetitorList list = new CompetitorList();
        assertEquals(0.0, list.getAverageScore());
    }
}

