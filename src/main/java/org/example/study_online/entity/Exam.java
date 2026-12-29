package org.example.study_online.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Entity
@Table(name = "exam")
public class Exam {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title; // 考试名称

    private Double totalScore; // 总分

    // 考试开始和结束时间
    private LocalDateTime startTime;
    private LocalDateTime endTime;

    // 考试状态：在service里计算（未开始/进行中/已结束）
    @Transient
    private String status;

    @PostLoad
    public void calculateStatus() {
        LocalDateTime now = LocalDateTime.now();
        if (startTime == null || endTime == null) {
            this.status = "未发布";
        } else if (now.isBefore(startTime)) {
            this.status = "未开始";
        } else if (now.isAfter(endTime)) {
            this.status = "已结束";
        } else {
            this.status = "进行中";
        }
    }

    // 题目关联
    @OneToMany(mappedBy = "exam", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<ExamQuestion> examQuestions;

    // 创建时间
    private LocalDateTime createTime;

    // 创建者（教师）
    private Long teacherId;

    // 关联课程ID
    private Long courseId; // 关联课程ID
   
}