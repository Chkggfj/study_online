package org.example.study_online.service;


import org.example.study_online.DTO.StudentNoticeDTO;
import org.example.study_online.entity.Notification;
import java.util.List;

public interface StudentNoticeService {
    List<StudentNoticeDTO> getStudentNotices(String studentAccount);
    List<StudentNoticeDTO> getStudentNoticesByCourse(Long courseId, String studentAccount);
    void markAsRead(Long notificationId, String studentAccount);
    Notification getNotificationDetail(Long id);
}