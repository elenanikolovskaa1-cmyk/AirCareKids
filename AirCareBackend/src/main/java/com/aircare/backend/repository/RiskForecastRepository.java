package com.aircare.backend.repository;

import com.aircare.backend.entity.RiskForecast;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RiskForecastRepository extends JpaRepository<RiskForecast, Long> {
}
