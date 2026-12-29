package org.example.study_online.DTO;

import lombok.Data;

@Data
public class HomeworkDTO {
    private Long id;
    private String title;
    private String deadline;
    private String status;      // 作业状态（PUBLISHED等）
    private Boolean submitted;  // 是否已提交
    private Boolean graded;     // 是否已批阅
    private Double score;       // 总分（批阅后才有）
}