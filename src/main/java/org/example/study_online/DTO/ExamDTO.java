package org.example.study_online.DTO;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class ExamDTO {
    private Long id;
    private String title;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Boolean submitted;   // 当前学生是否已提交
    private String status;       // 未开始/进行中/已结束（前端也可计算，但后端返回更统一）
}