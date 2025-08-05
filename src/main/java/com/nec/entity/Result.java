package com.nec.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Result {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long resultId;

    @OneToOne
    @JoinColumn(name = "attempt_id") // optional for clarity
    private StudentExam attempt;
   

    private int score;
    private double percentage;
    private String grade;

    private LocalDateTime generatedAt;

    // ✅ This will store "4 min 10 sec" etc.
    private String timeTaken;
}
