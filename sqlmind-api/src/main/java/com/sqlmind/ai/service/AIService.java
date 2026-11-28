package com.sqlmind.ai.service;

import java.util.Locale;

import org.springframework.stereotype.Service;

import com.sqlmind.ai.provider.AIProvider;

@Service
public class AIService {

	private final AIProvider aiProvider;

    public AIService(AIProvider aiProvider) {
        this.aiProvider = aiProvider;
    }

    public String generateSQL(String userPrompt) {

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

        return validateAndCleanSQL(generatedSQL);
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
