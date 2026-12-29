package org.example.study_online.DTO;

import java.util.List;

import org.example.study_online.entity.HomeworkQuestion;

import lombok.Data;

@Data
public class PublishHomeworkDTO {
    private Long homeworkId;               // 作业ID（发布时）
    private List<Long> classIds;           // 发布到的班级
    private String deadline;               // 截止时间

    // 保存作业时用
    private String title;
    private String description;
    private Long teacherId;
    private Long courseId;

    // 题目信息
    private List<HomeworkQuestion> questions;
}