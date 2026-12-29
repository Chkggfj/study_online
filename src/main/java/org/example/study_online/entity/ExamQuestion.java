package org.example.study_online.entity;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "exam_question")
public class ExamQuestion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 所属考试
    @ManyToOne
    @JoinColumn(name = "exam_id")
    private Exam exam;

    // 题目
    @ManyToOne
    @JoinColumn(name = "question_id")
    private Question question;

    // 分值
    private Double score;

    // 题目顺序
    private Integer orderIndex;
}