package org.example.study_online.DTO;

import lombok.Data;

@Data
public class ExamQuestionDetailDTO {
    private QuestionDTO question;
    private Double score;
    private Integer orderIndex;
}