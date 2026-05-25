package com.ecopulse.backend.repository;

import com.ecopulse.backend.model.Dataset;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DatasetRepository extends JpaRepository<Dataset, Long> {
}
