package com.realestate.valuation.repository;

import com.realestate.valuation.model.PredictionRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface PredictionRepository extends JpaRepository<PredictionRecord, Long> {

    @Query("""
        SELECT p FROM PredictionRecord p
        WHERE LOWER(p.property.location) = LOWER(:location)
          AND p.createdAt >= :fromDate
        ORDER BY p.createdAt ASC
    """)
    List<PredictionRecord> findByLocationSince(
        @Param("location") String location,
        @Param("fromDate") LocalDateTime fromDate
    );
}
