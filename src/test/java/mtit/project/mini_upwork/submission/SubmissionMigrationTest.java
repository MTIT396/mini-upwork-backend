package mtit.project.mini_upwork.submission;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import java.nio.file.*;
import java.sql.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

/** Runs all SQL migrations in an isolated schema and rolls everything back. */
@EnabledIfEnvironmentVariable(named = "RUN_SUBMISSION_DB_TEST", matches = "true")
class SubmissionMigrationTest {
    @Test
    void migrationsAndSubmissionConstraintsWorkInPostgres() throws Exception {
        var properties = new Properties();
        try (var input = Files.newInputStream(Path.of("src/main/resources/application.properties"))) {
            properties.load(input);
        }
        try (var connection = DriverManager.getConnection(
                properties.getProperty("spring.datasource.url"),
                properties.getProperty("spring.datasource.username"),
                properties.getProperty("spring.datasource.password"))) {
            connection.setAutoCommit(false);
            try (var statement = connection.createStatement()) {
                var schema = "submission_test_" + UUID.randomUUID().toString().replace("-", "");
                statement.execute("CREATE SCHEMA " + schema);
                statement.execute("SET LOCAL search_path TO " + schema);
                try (var paths = Files.list(Path.of("src/main/resources/db/migration"))) {
                    var migrations = paths.filter(p -> p.getFileName().toString().endsWith(".sql"))
                            .sorted(Comparator.comparingInt(p -> Integer.parseInt(
                                    p.getFileName().toString().split("__")[0].substring(1)))).toList();
                    for (var migration : migrations) statement.execute(Files.readString(migration));
                }
                try (var result = statement.executeQuery("SELECT count(*) FROM information_schema.tables WHERE table_schema = current_schema() AND table_name IN ('submissions','submission_files')")) {
                    assertTrue(result.next());
                    assertEquals(2, result.getInt(1));
                }
                // Minimal fixture uses real migrated foreign keys and check constraints.
                statement.execute("INSERT INTO users(id,email,password,username) VALUES (1,'client@test.invalid','unused','client'),(2,'freelancer@test.invalid','unused','freelancer')");
                // Existing category migrations may seed rows; use an explicit unused identifier.
                statement.execute("INSERT INTO job_categories(id,name) VALUES (9999,'Submission test')");
                statement.execute("INSERT INTO jobs(id,client_user_id,category_id,title,description,budget_type,budget_min,budget_max,currency_code,status) VALUES (9999,1,9999,'Delivery','Test','FIXED',100,100,'USD','IN_PROGRESS')");
                statement.execute("INSERT INTO proposals(id,job_id,freelancer_user_id,cover_letter,proposed_amount,currency_code,proposed_duration_days,status) VALUES (9999,9999,2,'Delivery',100,'USD',10,'ACCEPTED')");
                statement.execute("INSERT INTO contracts(id,proposal_id,job_id,client_user_id,freelancer_user_id,title,total_amount,currency_code,status) VALUES (9999,9999,9999,1,2,'Delivery',100,'USD','ACTIVE')");
                statement.execute("INSERT INTO milestones(id,contract_id,sequence_no,title,amount) VALUES (9999,9999,1,'Delivery',100)");
                statement.execute("INSERT INTO submissions(id,milestone_id,contract_id,version,submitted_by_user_id,note) VALUES (9999,9999,9999,1,2,'Original work')");
                expectFailure(connection, statement, "UPDATE submissions SET note='Changed work' WHERE id=9999");
                expectFailure(connection, statement, "INSERT INTO submissions(milestone_id,contract_id,version,submitted_by_user_id) VALUES (9999,9999,2,2)");
                expectFailure(connection, statement, "UPDATE submissions SET status='APPROVED' WHERE id=9999");
                statement.execute("UPDATE submissions SET status='REVISION_REQUESTED',reviewer_user_id=1,review_feedback='Fix tests',reviewed_at=CURRENT_TIMESTAMP WHERE id=9999");
                expectFailure(connection, statement, "UPDATE submissions SET review_feedback='Overwrite review' WHERE id=9999");
                statement.execute("INSERT INTO submissions(milestone_id,contract_id,version,submitted_by_user_id) VALUES (9999,9999,2,2)");
            } finally {
                connection.rollback();
            }
        }
    }

    private void expectFailure(Connection connection, Statement statement, String sql) throws SQLException {
        var savepoint = connection.setSavepoint();
        assertThrows(SQLException.class, () -> statement.execute(sql));
        connection.rollback(savepoint);
        connection.releaseSavepoint(savepoint);
    }
}
