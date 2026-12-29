package org.example.study_online.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Id;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.PrePersist;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.JoinColumn;
import lombok.Data;

@Entity
@Table(name = "homework_submission")
@Data
public class HomeworkSubmission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "homework_id")
    private Homework homework;

    private String studentAccount;

    // 提交内容（可以是文本/JSON/路径）
    private String content;

    // 提交时间
    private LocalDateTime submitTime;

    // 分数
    private Double score;

    // 是否批改
    private Boolean graded;

    @PrePersist
    public void prePersist() {
        this.submitTime = LocalDateTime.now();
        this.graded = false;
    }

     
    
}
