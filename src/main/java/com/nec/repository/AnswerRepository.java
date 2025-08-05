package com.nec.repository;

import com.nec.entity.Answer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AnswerRepository extends JpaRepository<Answer, Long> {

    // Find all answers for a given attempt
    List<Answer> findByAttempt_AttemptId(Long attemptId);

    // ✅ Find specific answer by attempt + question
    Optional<Answer> findByAttempt_AttemptIdAndQuestion_QuestionId(Long attemptId, Long questionId);

    // Optional: Delete all answers for an attempt (if needed)
    void deleteByAttempt_AttemptId(Long attemptId);
}
