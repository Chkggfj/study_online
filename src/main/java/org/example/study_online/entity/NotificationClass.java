package org.example.study_online.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "notification_class")
@Data
public class NotificationClass {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "notification_id")
    private Notification notification;

    @ManyToOne
    @JoinColumn(name = "class_id")
    private CourseClass courseClass;
}

