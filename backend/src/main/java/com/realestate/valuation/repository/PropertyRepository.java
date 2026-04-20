package com.realestate.valuation.repository;

import com.realestate.valuation.model.PropertyRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PropertyRepository extends JpaRepository<PropertyRecord, Long> {
    List<PropertyRecord> findTop50ByLocationIgnoreCaseOrderByCreatedAtDesc(String location);
}
