package org.example.study_online.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Entity
@Table(name = "question")
public class Question {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // // 关联作业
    // @ManyToOne
    // @JoinColumn(name = "homework_id")
    // private Homework homework;

    // 题型：SUBJECTIVE, SINGLE, MULTI, FILL, TRUE_FALSE
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private QuestionType type;

    // 题干
    @Column(nullable = false, columnDefinition = "TEXT")
    private String content; 

    // 选择题选项
    @OneToMany(mappedBy = "question", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Option> options;

    // 正确答案（统一存储）
    // 单选：A
    // 多选：A,B
    // 判断：true / false
    // 填空/主观：文本
    @Column(columnDefinition = "TEXT")
    private String correctAnswer;

   // 题目创建者（为以后题库做准备）
    private Long creatorId;

    // 来源：homework / exam
    private String source;

    // 创建时间
    private LocalDateTime createTime;
}