package com.nec.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StudentExam {
    public enum Status { IN_PROGRESS, SUBMITTED }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long attemptId;

    @ManyToOne
    private User user;

    @ManyToOne
    private Exam exam;

    private LocalDateTime startTime;
    private LocalDateTime endTime;

    private int score;

    @Enumerated(EnumType.STRING)
    private Status status;

    // ✅ Add this field
    @Column(nullable = false)
    private boolean submitted = false;
}
