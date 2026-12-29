package org.example.study_online.service;

import org.example.study_online.entity.Notification;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

public interface NotificationService {

    void createNotification(Long courseId, @RequestParam List<Long> classIds, String title, String content, String teacherAccount);

    List<Notification> listByCourse(Long courseId);

    void markAsRead(Long notificationId,String studentAccount);

    long getReadCount(Long notificationId);

    Notification getNotificationById(Long id);
}
