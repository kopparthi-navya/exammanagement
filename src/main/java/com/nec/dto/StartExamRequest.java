package com.nec.dto;

import lombok.Data;

@Data
public class StartExamRequest {
    private Long userId;
    private Long examId;
}
