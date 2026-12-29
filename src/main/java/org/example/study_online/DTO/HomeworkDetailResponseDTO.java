package org.example.study_online.DTO;

import java.util.List;

import lombok.Data;

@Data
public class HomeworkDetailResponseDTO {
    private Long id;
    private String title;
    private String deadline;
    private String status;
    private List<HomeworkQuestionDetailDTO> questions;
    private Boolean submitted;   // 当前学生是否已提交
    private Boolean graded;      // 是否已批阅
    private Double score;        // 得分
    private List<AnswerDTO> myAnswers;  // 学生已提交的答案列表
}