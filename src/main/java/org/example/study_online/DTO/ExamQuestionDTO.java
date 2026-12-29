package org.example.study_online.DTO;

import lombok.Data;

@Data
public class ExamQuestionDTO {
    private Long questionId;
    private Double score;
    private Integer orderIndex;
}