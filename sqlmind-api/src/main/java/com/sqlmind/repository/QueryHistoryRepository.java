package com.sqlmind.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.sqlmind.entity.QueryHistory;

public interface QueryHistoryRepository extends JpaRepository<QueryHistory, Long> {
	
    List<QueryHistory> findByUserIdOrderByCreatedAtDesc(Long userId);

}
