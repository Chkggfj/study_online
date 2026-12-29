package org.example.study_online.DTO;

import java.util.List;

import org.example.study_online.entity.ExamQuestion;

import lombok.Data;

@Data
public class PublishExamDTO {
    private Long examId;               // 考试ID（发布时）
    private List<Long> classIds;       // 发布到的班级
    private Long courseId;          // 课程ID（发布时）
    private String startTime;          // 开始时间
    private String endTime;            // 结束时间

    // 保存考试时用
    private String title;
    private Double totalScore;
    private Long teacherId;        // 创建者ID（教师ID）
    // 题目信息
    private List<ExamQuestion> questions;
}