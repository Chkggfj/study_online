package org.example.study_online.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "exam_submission")
public class ExamSubmission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "exam_id")
    @JsonIgnore
    private Exam exam;

    private String studentAccount;

    private LocalDateTime submitTime;

    private Boolean graded;   // 是否已批阅

    private Double score;     // 总分

    @PrePersist
    public void prePersist() {
        this.submitTime = LocalDateTime.now();
        this.graded = false;
    }
}