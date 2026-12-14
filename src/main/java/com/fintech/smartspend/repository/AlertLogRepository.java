package com.fintech.smartspend.repository;

import com.fintech.smartspend.model.AlertLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AlertLogRepository extends JpaRepository<AlertLog, Long> {
    List<AlertLog> findTop20ByOrderByCreatedAtDesc();
}
