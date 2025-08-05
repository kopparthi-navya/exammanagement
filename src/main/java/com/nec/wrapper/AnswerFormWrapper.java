package com.nec.wrapper;

import com.nec.entity.Answer;
import lombok.Data;

import java.util.List;

@Data
public class AnswerFormWrapper {
    private Long attemptId;
    private List<Answer> answers;
}
