package org.example.study_online.entity;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "homework_class")
public class HomeworkClass {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "homework_id")
    private Homework homework;

    @ManyToOne
    @JoinColumn(name = "class_id")
    private CourseClass courseClass;

}