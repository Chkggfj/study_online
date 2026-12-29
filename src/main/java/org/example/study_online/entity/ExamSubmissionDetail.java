package org.example.study_online.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "exam_submission_detail")
public class ExamSubmissionDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "submission_id")
    @JsonIgnore
    private ExamSubmission submission;

    @ManyToOne
    @JoinColumn(name = "question_id")
    @JsonIgnore
    private Question question;

    private String answer;  // 学生答案
    private Boolean correct; // 是否正确
    private Double score; // 得分
}