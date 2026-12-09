
package com.smartbank.smartbank;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FraudPredictionRepository
        extends JpaRepository<FraudPrediction, Long> {

    List<FraudPrediction> findAllByOrderByTimestampDesc();
}
