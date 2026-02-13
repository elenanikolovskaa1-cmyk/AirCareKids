package com.aircare.backend.repository;

import com.aircare.backend.entity.SymptomReport;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SymptomReportRepository extends JpaRepository<SymptomReport, Long> {
}
