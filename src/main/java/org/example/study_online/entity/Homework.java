package org.example.study_online.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import java.time.LocalDateTime;
import java.util.List;
import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "homework")
public class Homework {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    private String description;

    private Long teacherId;

    private Long courseId;

    private LocalDateTime createTime;

    private LocalDateTime publishTime;

    private LocalDateTime deadline;

    @Enumerated(EnumType.STRING)
    private HomeworkStatus status = HomeworkStatus.DRAFT; // 默认草稿状态

    // 作业题目关联
    @OneToMany(mappedBy = "homework", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<HomeworkQuestion> homeworkQuestions;

    @PrePersist
    public void prePersist() {
        this.createTime = LocalDateTime.now();
    }

    // 内部枚举
    public enum HomeworkStatus {
        DRAFT,      // 草稿（刚创建）
        PUBLISHED,  // 已发布
        CLOSED      // 已截止
    }

    // 手动添加setter方法
    public void setStatus(HomeworkStatus status) {
        this.status = status;
    }

}