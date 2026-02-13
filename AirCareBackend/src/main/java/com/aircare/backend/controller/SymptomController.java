package com.aircare.backend.controller;

import com.aircare.backend.entity.SymptomReport;
import com.aircare.backend.repository.SymptomReportRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;

@RestController
@RequestMapping("/api/symptoms")
public class SymptomController {

    private final SymptomReportRepository symptomReportRepository;

    public SymptomController(SymptomReportRepository symptomReportRepository) {
        this.symptomReportRepository = symptomReportRepository;
    }

    @PostMapping("/report")
    public ResponseEntity<String> report(@RequestBody SymptomReport symptomReport) {
        Instant now = Instant.now();

        // Server-controlled: default reportedAt to now if null
        if (symptomReport.getReportedAt() == null) {
            symptomReport.setReportedAt(now);
        }

        // Reject future timestamps
        if (symptomReport.getReportedAt().isAfter(now)) {
            return ResponseEntity.badRequest().body("reportedAt cannot be in the future");
        }

        symptomReportRepository.save(symptomReport);
        return ResponseEntity.ok("Symptom report saved");
    }
}
