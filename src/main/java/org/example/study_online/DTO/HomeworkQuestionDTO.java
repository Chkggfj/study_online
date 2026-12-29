package org.example.study_online.DTO;

import lombok.Data;

@Data
public class HomeworkQuestionDTO {
    private Long questionId;
    private Double score;         // 每题分值
    private Integer orderIndex;   // 显示顺序
}