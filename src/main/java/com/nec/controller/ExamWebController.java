package com.nec.controller;

import com.nec.dto.AnswerDto;
import com.nec.entity.*;
import com.nec.repository.UserRepository;
import com.nec.service.ExamService;
import com.nec.wrapper.AnswerFormWrapper;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Controller
public class ExamWebController {

    @Autowired
    private ExamService examService;

    @Autowired
    private UserRepository userRepository;

    // ✅ Home page: Registration form
    @GetMapping("/")
    public String showRegistrationForm(Model model) {
        model.addAttribute("user", new User());
        return "register"; // register.html
    }

    // ✅ GET /register fallback
    @GetMapping("/register")
    public String showRegisterFallback(Model model) {
        model.addAttribute("user", new User());
        return "register";
    }

    // ✅ POST /register: Save user and show index
    @PostMapping("/register")
    public String registerUser(@ModelAttribute("user") User user, Model model) {
        User savedUser = userRepository.save(user);
        model.addAttribute("user", savedUser);
        return "index"; // index.html after registration
    }

    // ✅ Show list of exams
    @GetMapping("/exams")
    public String showAllExams(@RequestParam Long userId, Model model) {
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isEmpty()) {
            return "redirect:/";
        }
        model.addAttribute("user", userOpt.get());
        model.addAttribute("userId", userId);
        model.addAttribute("exams", examService.getAllExams());
        return "exam"; // exam.html
    }

    // ❌ [REMOVED] exam_details endpoint
    // ✅ Replaced it with redirection to startExam below

    // ✅ Direct Exam Start when View Details is clicked
    @GetMapping("/exam/details/{examId}")
    public String redirectToStartExam(@PathVariable Long examId,
                                      @RequestParam Long userId) {
        return "redirect:/exam/start/" + examId + "/user/" + userId;
    }

    // ✅ Start Exam and show questions
    @GetMapping("/exam/start/{examId}/user/{userId}")
    public String startExam(@PathVariable Long examId,
                            @PathVariable Long userId,
                            Model model) {

        StudentExam attempt = examService.startExam(userId, examId);
        List<Answer> answers = examService.getAnswersForAttempt(attempt.getAttemptId());

        AnswerFormWrapper wrapper = new AnswerFormWrapper();
        wrapper.setAnswers(answers);
        wrapper.setAttemptId(attempt.getAttemptId());

        model.addAttribute("answers", wrapper);
        return "attempt-exam"; // attempt-exam.html
    }

    // ✅ Submit answers
    @PostMapping("/submit")
    public String submitExam(@ModelAttribute("answers") AnswerFormWrapper wrapper, Model model) {
        List<AnswerDto> answerDtos = wrapper.getAnswers().stream()
                .map(answer -> new AnswerDto(
                        answer.getQuestion().getQuestionId(),
                        answer.getSelectedOption()))
                .collect(Collectors.toList());

        examService.submitExam(wrapper.getAttemptId(), answerDtos);
        Result result = examService.getResultByAttemptId(wrapper.getAttemptId());
        model.addAttribute("result", result);
        return "result"; // result.html
    }
}
