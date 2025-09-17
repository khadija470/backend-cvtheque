package com.aconids.cvtheque.medical.repo;

import com.aconids.cvtheque.medical.model.StatutCondition;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StatutConditionRepository extends JpaRepository<StatutCondition, Long> {
    boolean existsByCodeIgnoreCase(String code);
    Optional<StatutCondition> findByCodeIgnoreCase(String code);
}
