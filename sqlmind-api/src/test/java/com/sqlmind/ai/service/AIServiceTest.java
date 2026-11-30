
package com.sqlmind.ai.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.sqlmind.ai.provider.AIProvider;
import com.sqlmind.entity.User;
import com.sqlmind.entity.QueryHistory;
import com.sqlmind.repository.UserRepository;
import com.sqlmind.repository.QueryHistoryRepository;

public class AIServiceTest {

    @Mock
    private AIProvider aiProvider;

    @Mock
    private UserRepository userRepository;

    @Mock
    private QueryHistoryRepository queryHistoryRepository;

    @InjectMocks
    private AIService aiService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    private void mockUser() {
        User user = new User();

        when(userRepository.findByEmail("test@gmail.com"))
                .thenReturn(Optional.of(user));
    }

    @Test
    void shouldAllowSelectQuery() {

        mockUser();

        when(aiProvider.generateSQL(
                org.mockito.ArgumentMatchers.anyString()))
                .thenReturn("SELECT * FROM employees;");

        String result = aiService.generateSQL(
                "Show all employees", "test@gmail.com");

        assertEquals("SELECT * FROM employees;", result);

        verify(queryHistoryRepository).save(
                org.mockito.ArgumentMatchers.any(QueryHistory.class));
    }

    @Test
    void shouldRejectDeleteQuery() {

        when(aiProvider.generateSQL(
                org.mockito.ArgumentMatchers.anyString()))
                .thenReturn("DELETE FROM employees;");

        assertThrows(IllegalArgumentException.class,
                () -> aiService.generateSQL(
                        "Delete employees", "test@gmail.com"));
    }

    @Test
    void shouldRejectDropQuery() {

        when(aiProvider.generateSQL(
                org.mockito.ArgumentMatchers.anyString()))
                .thenReturn("DROP TABLE employees;");

        assertThrows(IllegalArgumentException.class,
                () -> aiService.generateSQL(
                        "Drop employees", "test@gmail.com"));
    }

    @Test
    void shouldRejectUpdateQuery() {

        when(aiProvider.generateSQL(
                org.mockito.ArgumentMatchers.anyString()))
                .thenReturn("UPDATE employees SET salary=0;");

        assertThrows(IllegalArgumentException.class,
                () -> aiService.generateSQL(
                        "Update salary", "test@gmail.com"));
    }

    @Test
    void shouldCleanMarkdownSQL() {

        mockUser();

        when(aiProvider.generateSQL(
                org.mockito.ArgumentMatchers.anyString()))
                .thenReturn("```sql\nSELECT * FROM employees;\n```");

        String result = aiService.generateSQL(
                "Show employees", "test@gmail.com");

        assertEquals("SELECT * FROM employees;", result);
    }

    @Test
    void shouldRejectEmptySQL() {

        when(aiProvider.generateSQL(
                org.mockito.ArgumentMatchers.anyString()))
                .thenReturn("");

        assertThrows(IllegalArgumentException.class,
                () -> aiService.generateSQL(
                        "Show employees", "test@gmail.com"));
    }
}
