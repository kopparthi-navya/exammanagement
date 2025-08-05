package com.nec.service;

import com.nec.dto.AnswerDto;
import com.nec.entity.*;
import com.nec.repository.*;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.DecimalFormat;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class ExamService {

    @Autowired
    private ExamRepository examRepository;

    @Autowired
    private QuestionRepository questionRepository;

    @Autowired
    private StudentExamRepository studentExamRepository;

    @Autowired
    private AnswerRepository answerRepository;

    @Autowired
    private ResultRepository resultRepository;

    @Autowired
    private UserRepository userRepository;

    // ------------------ Exam Management ------------------

    public List<Exam> getAllExams() {
        return examRepository.findAll();
    }

    public Optional<Exam> getExamById(Long examId) {
        return examRepository.findById(examId);
    }

    public Exam createExam(Exam exam) {
        return examRepository.save(exam);
    }

    public Exam updateExam(Long examId, Exam updatedExam) {
        Exam existing = examRepository.findById(examId)
                .orElseThrow(() -> new RuntimeException("Exam not found"));
        existing.setTitle(updatedExam.getTitle());
        existing.setTotalMarks(updatedExam.getTotalMarks());
        existing.setDurationMinutes(updatedExam.getDurationMinutes());
        return examRepository.save(existing);
    }

    public void deleteExam(Long examId) {
        examRepository.deleteById(examId);
    }

    // ------------------ Question Management ------------------

    public List<Question> getQuestionsForExam(Long examId) {
        return questionRepository.findByExam_ExamId(examId);
    }

    public List<Question> addBulkQuestions(Long examId, List<Question> questions) {
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new RuntimeException("Exam not found"));
        for (Question q : questions) {
            q.setExam(exam);
        }
        return questionRepository.saveAll(questions);
    }

    // ------------------ Start Exam ------------------

    public StudentExam startExam(Long userId, Long examId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new RuntimeException("Exam not found"));

        StudentExam attempt = new StudentExam();
        attempt.setUser(user);
        attempt.setExam(exam);
        attempt.setStartTime(LocalDateTime.now());
        attempt.setStatus(StudentExam.Status.IN_PROGRESS);
        studentExamRepository.save(attempt);

        List<Question> questions = questionRepository.findByExam_ExamId(examId);
        List<Answer> answers = new ArrayList<>();

        for (Question question : questions) {
            Answer answer = new Answer();
            answer.setAttempt(attempt);
            answer.setQuestion(question);
            answer.setSelectedOption(""); // default empty
            answers.add(answer);
        }

        answerRepository.saveAll(answers);
        return attempt;
    }

    // ------------------ Submit Exam ------------------

    @Transactional
    public StudentExam submitExam(Long attemptId, List<AnswerDto> answerDtos) {
        StudentExam attempt = studentExamRepository.findById(attemptId)
                .orElseThrow(() -> new RuntimeException("Attempt not found"));

        int score = 0;
        List<Answer> updatedAnswers = new ArrayList<>();

        for (AnswerDto dto : answerDtos) {
            Question question = questionRepository.findById(dto.getQuestionId())
                    .orElseThrow(() -> new RuntimeException("Question not found"));

            Answer answer = answerRepository.findByAttempt_AttemptId(attemptId).stream()
                    .filter(a -> a.getQuestion().getQuestionId().equals(dto.getQuestionId()))
                    .findFirst()
                    .orElseThrow(() -> new RuntimeException("Answer not found"));

            answer.setSelectedOption(dto.getSelectedOption());

            if (question.getCorrectOption().equalsIgnoreCase(dto.getSelectedOption())) {
                answer.setCorrect(true);
                answer.setMarksAwarded(question.getMarks());
                score += question.getMarks();
            } else {
                answer.setCorrect(false);
                answer.setMarksAwarded(0);
            }

            updatedAnswers.add(answer);
        }

        answerRepository.saveAll(updatedAnswers);

        attempt.setEndTime(LocalDateTime.now());
        attempt.setStatus(StudentExam.Status.SUBMITTED);
        attempt.setScore(score);
        studentExamRepository.save(attempt);

        // Save result if not already created
        if (resultRepository.findByAttempt_AttemptId(attemptId) == null) {
            Duration duration = Duration.between(attempt.getStartTime(), attempt.getEndTime());
            String timeTaken = duration.toMinutes() + " min " + (duration.getSeconds() % 60) + " sec";

            double percentage = ((double) score / attempt.getExam().getTotalMarks()) * 100;
            DecimalFormat df = new DecimalFormat("0.00");

            Result result = new Result();
            result.setAttempt(attempt);
            result.setScore(score);
            result.setPercentage(Double.parseDouble(df.format(percentage)));
            result.setGrade(calculateGrade(percentage));
            result.setTimeTaken(timeTaken);
            result.setGeneratedAt(LocalDateTime.now());

            resultRepository.save(result);
        }

        return attempt;
    }

    // ------------------ Result Management ------------------

    public Result getResultByAttemptId(Long attemptId) {
        return resultRepository.findByAttempt_AttemptId(attemptId);
    }

    public StudentExam getAttemptById(Long attemptId) {
        return studentExamRepository.findById(attemptId).orElse(null);
    }

    public List<Answer> getAnswersForAttempt(Long attemptId) {
        return answerRepository.findByAttempt_AttemptId(attemptId);
    }

    // ------------------ Helper Method ------------------

    private String calculateGrade(double percentage) {
        if (percentage >= 90) return "A+";
        else if (percentage >= 80) return "A";
        else if (percentage >= 70) return "B+";
        else if (percentage >= 60) return "B";
        else if (percentage >= 50) return "C";
        else return "F";
    }
}
