package com.nec.controller;

import com.nec.dto.AnswerDto;
import com.nec.dto.StartExamRequest;
import com.nec.entity.Exam;
import com.nec.entity.Question;
import com.nec.entity.Result;
import com.nec.entity.StudentExam;
import com.nec.service.ExamService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/exams")
@CrossOrigin(origins = "*") // Allow all origins; change in production
public class ExamController {

    @Autowired
    private ExamService examService;

    // ---------------------- Exams ----------------------

    @GetMapping
    public List<Exam> getAllExams() {
        return examService.getAllExams();
    }

    @GetMapping("/{examId}")
    public Optional<Exam> getExamById(@PathVariable Long examId) {
        return examService.getExamById(examId);
    }

    @PostMapping
    public Exam createExam(@RequestBody Exam exam) {
        return examService.createExam(exam);
    }

    @PutMapping("/{examId}")
    public Exam updateExam(@PathVariable Long examId, @RequestBody Exam exam) {
        return examService.updateExam(examId, exam);
    }

    @DeleteMapping("/{examId}")
    public String deleteExam(@PathVariable Long examId) {
        examService.deleteExam(examId);
        return "Exam deleted successfully";
    }

    // ---------------------- Questions ----------------------

    @GetMapping("/{examId}/questions")
    public List<Question> getQuestionsByExam(@PathVariable Long examId) {
        return examService.getQuestionsForExam(examId);
    }

    @PostMapping("/{examId}/questions/bulk")
    public List<Question> addBulkQuestions(@PathVariable Long examId, @RequestBody List<Question> questions) {
        return examService.addBulkQuestions(examId, questions);
    }

    // ---------------------- Exam Attempt ----------------------

    @PostMapping("/start")
    public StudentExam startExam(@RequestBody StartExamRequest request) {
        return examService.startExam(request.getUserId(), request.getExamId());
    }

    @PostMapping("/submit/{attemptId}")
    public StudentExam submitExam(@PathVariable Long attemptId, @RequestBody List<AnswerDto> answers) {
        return examService.submitExam(attemptId, answers);
    }

    @GetMapping("/result/{attemptId}")
    public Result getResult(@PathVariable Long attemptId) {
        return examService.getResultByAttemptId(attemptId);
    }
}
