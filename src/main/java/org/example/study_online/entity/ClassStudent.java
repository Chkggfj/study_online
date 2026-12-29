package org.example.study_online.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "class_student")
@Data
public class ClassStudent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "class_id")
    private Long classId;

    @Column(name = "student_account")
    private String studentAccount;

    @CreationTimestamp
    @Column(name = "join_time")
    private LocalDateTime joinTime;
}
