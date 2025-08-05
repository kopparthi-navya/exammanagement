package com.nec.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Answer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long answerId;

    @ManyToOne
    private StudentExam attempt;

    @ManyToOne
    private Question question;

    private String selectedOption;
    private boolean isCorrect;
    private int marksAwarded;
}
