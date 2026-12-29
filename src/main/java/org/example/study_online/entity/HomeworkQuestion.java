package org.example.study_online.entity;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "homework_question")
public class HomeworkQuestion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 所属作业
    @ManyToOne
    @JoinColumn(name = "homework_id")
    private Homework homework;

    // 题目
    @ManyToOne
    @JoinColumn(name = "question_id")
    private Question question;

    // 题目顺序
    private Integer orderIndex;

    // 可选：每题分值
    private Double score;
}