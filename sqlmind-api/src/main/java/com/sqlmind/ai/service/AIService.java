package com.sqlmind.ai.service;

import java.util.Locale;

import org.springframework.stereotype.Service;

import com.sqlmind.ai.provider.AIProvider;
import com.sqlmind.entity.QueryHistory;
import com.sqlmind.entity.User;
import com.sqlmind.repository.QueryHistoryRepository;
import com.sqlmind.repository.UserRepository;

@Service
public class AIService {

	private final AIProvider aiProvider;
	private final UserRepository userRepository;
	private final QueryHistoryRepository queryHistoryRepository;

    public AIService(AIProvider aiProvider,
    		UserRepository userRepository,
            QueryHistoryRepository queryHistoryRepository) {
        this.aiProvider = aiProvider;
        this.userRepository = userRepository;
        this.queryHistoryRepository = queryHistoryRepository;

    }

    public String generateSQL(String userPrompt, String userEmail) {

        String prompt = """
            You are SQLMind AI, an expert SQL developer.
            Convert the user's natural language request into SQL.
            Return only one SQL SELECT query.
            Do not include markdown or explanations.
            Never generate INSERT, UPDATE, DELETE, DROP,
            ALTER, CREATE or TRUNCATE statements.

            User Request:
            """ + userPrompt;

        String generatedSQL = aiProvider.generateSQL(prompt);

        String cleanSQL = validateAndCleanSQL(generatedSQL);

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        QueryHistory history = new QueryHistory();
        history.setPrompt(userPrompt);
        history.setGeneratedSql(cleanSQL);
        history.setUser(user);

        queryHistoryRepository.save(history);

        return cleanSQL;
    }

    private String validateAndCleanSQL(String sql) {

        if (sql == null || sql.isBlank()) {
            throw new IllegalArgumentException("Generated SQL is empty");
        }

        sql = sql.trim()
                .replaceAll("(?i)^```sql\\s*", "")
                .replaceAll("^```\\s*", "")
                .replaceAll("\\s*```$", "")
                .trim();

        String normalizedSQL = sql.toUpperCase(Locale.ROOT);

        if (!normalizedSQL.startsWith("SELECT ")) {
            throw new IllegalArgumentException(
                    "Only SELECT queries are allowed"
            );
        }

        String queryWithoutEndingSemicolon = sql.replaceFirst(";\\s*$", "");

        if (queryWithoutEndingSemicolon.contains(";")) {
            throw new IllegalArgumentException(
                    "Multiple SQL statements are not allowed"
            );
        }

        return sql;
    }
}
