package com.nec.repository;

import com.nec.entity.Result;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ResultRepository extends JpaRepository<Result, Long> {
    Result findByAttempt_AttemptId(Long attemptId);
    
}
