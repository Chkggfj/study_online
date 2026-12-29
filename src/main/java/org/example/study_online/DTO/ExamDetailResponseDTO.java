package org.example.study_online.DTO;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class ExamDetailResponseDTO {
    private Long id;
    private String title;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private List<ExamQuestionDetailDTO> questions;
    private Boolean submitted;
    private Boolean graded;
    private Double score;
    private List<AnswerDTO> myAnswers;   // 学生已提交的答案
}

