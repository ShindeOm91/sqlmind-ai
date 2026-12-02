
package com.sqlmind.ai.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sqlmind.entity.QueryHistory;
import com.sqlmind.repository.QueryHistoryRepository;
import com.sqlmind.repository.UserRepository;

import org.springframework.security.core.Authentication;

@RestController
@RequestMapping("/api/v1/queries")
public class QueryHistoryController {

    private final QueryHistoryRepository queryHistoryRepository;
    private final UserRepository userRepository;

    public QueryHistoryController(
            QueryHistoryRepository queryHistoryRepository,
            UserRepository userRepository) {
        this.queryHistoryRepository = queryHistoryRepository;
        this.userRepository = userRepository;
    }

    @GetMapping("/history")
    public ResponseEntity<List<QueryHistory>> getQueryHistory(
            Authentication authentication) {

        String email = authentication.getName();

        Long userId = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"))
                .getId();

        List<QueryHistory> history =
                queryHistoryRepository.findByUserIdOrderByCreatedAtDesc(userId);

        return ResponseEntity.ok(history);
    }
}
