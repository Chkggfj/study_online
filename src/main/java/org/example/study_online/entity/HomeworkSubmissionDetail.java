package org.example.study_online.entity;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "homework_submission_detail")
public class HomeworkSubmissionDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "submission_id")
    private HomeworkSubmission submission;

    @ManyToOne
    @JoinColumn(name = "question_id")
    private Question question;

    private String answer; // 学生答案
    private Boolean correct; // 是否正确
}