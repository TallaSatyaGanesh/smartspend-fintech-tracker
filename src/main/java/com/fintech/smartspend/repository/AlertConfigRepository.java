package com.fintech.smartspend.repository;

import com.fintech.smartspend.model.AlertConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AlertConfigRepository extends JpaRepository<AlertConfig, Long> {
}
