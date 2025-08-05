package com.nec.repository;

import com.nec.entity.StudentExam;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface StudentExamRepository extends JpaRepository<StudentExam, Long> {
    List<StudentExam> findByUser_UserId(Long userId);
    List<StudentExam> findByExam_ExamId(Long examId);
}
