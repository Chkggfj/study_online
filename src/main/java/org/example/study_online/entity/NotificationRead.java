package org.example.study_online.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "notification_read")
@Data
public class NotificationRead {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String studentAccount;

    private LocalDateTime readTime;

    @ManyToOne
    @JoinColumn(name = "notification_id")
    private Notification notification;

    // 手动添加setter方法
    public void setStudentAccount(String studentAccount) {
        this.studentAccount = studentAccount;
    }

    public void setReadTime(LocalDateTime readTime) {
        this.readTime = readTime;
    }

    public void setNotification(Notification notification) {
        this.notification = notification;
    }

}

