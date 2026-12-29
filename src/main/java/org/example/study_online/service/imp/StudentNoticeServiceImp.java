// StudentNoticeServiceImpl.java
package org.example.study_online.service.imp;

import lombok.RequiredArgsConstructor;
import org.example.study_online.DTO.StudentNoticeDTO;
import org.example.study_online.entity.CourseClass;
import org.example.study_online.entity.Notification;
import org.example.study_online.entity.NotificationRead;
import org.example.study_online.entity.User;
import org.example.study_online.repository.NotificationClassRepository;
import org.example.study_online.repository.NotificationReadRepository;
import org.example.study_online.repository.NotificationRepository;
import org.example.study_online.repository.UserRepository;
import org.example.study_online.service.ClassStudentService;
import org.example.study_online.service.StudentNoticeService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StudentNoticeServiceImp implements StudentNoticeService {

    private final NotificationRepository notificationRepository;
    private final NotificationClassRepository notificationClassRepository;
    private final NotificationReadRepository notificationReadRepository;
    private final ClassStudentService classStudentService;
    private final UserRepository userRepository;

    @Override
    public List<StudentNoticeDTO> getStudentNotices(String studentAccount) {
        // 1. 获取学生所在班级ID列表
        List<Long> classIds = classStudentService.getClassIdsByStudentAccount(studentAccount);
        if (classIds.isEmpty()) return List.of();

        // 2. 通过班级ID查询通知（使用 JPQL，因为 Notification 中 classList 是 ManyToMany）
        List<Notification> notifications = notificationRepository.findDistinctByClassListIn(classIds);
        // 需要在 NotificationRepository 中添加该方法（见下方）

        // 3. 转换为 DTO，并判断是否已读
        return notifications.stream().map(n -> {
            StudentNoticeDTO dto = new StudentNoticeDTO();
            dto.setId(n.getId());
            dto.setTitle(n.getTitle());
            String content = n.getContent();
            if (content != null && content.length() > 100) {
                content = content.substring(0, 100) + "...";
            }
            dto.setContent(content);
            dto.setCreateTime(n.getCreateTime());
            // 通过teacherAccount查询教师姓名
            if (n.getTeacherAccount() != null) {
                User teacher = userRepository.findByAccount(n.getTeacherAccount());
                if (teacher != null) {
                    dto.setTeacherName(teacher.getName());
                } else {
                    dto.setTeacherName(n.getTeacherAccount());
                }
            }
            boolean isRead = notificationReadRepository.existsByNotificationIdAndStudentAccount(n.getId(), studentAccount);
            dto.setIsRead(isRead);
            return dto;
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void markAsRead(Long notificationId, String studentAccount) {
        if (!notificationReadRepository.existsByNotificationIdAndStudentAccount(notificationId, studentAccount)) {
            Notification notification = notificationRepository.findById(notificationId)
                    .orElseThrow(() -> new RuntimeException("通知不存在"));
            NotificationRead read = new NotificationRead();
            read.setNotification(notification);
            read.setStudentAccount(studentAccount);
            read.setReadTime(LocalDateTime.now());
            notificationReadRepository.save(read);
        }
    }

    @Override
    public Notification getNotificationDetail(Long id) {
        return notificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("通知不存在"));
    }

    @Override
    public List<StudentNoticeDTO> getStudentNoticesByCourse(Long courseId, String studentAccount) {
        // 1. 获取学生所在班级ID列表
        List<Long> classIds = classStudentService.getClassIdsByStudentAccount(studentAccount);
        if (classIds.isEmpty()) return List.of();

        // 2. 通过班级ID查询通知
        List<Notification> notifications = notificationRepository.findDistinctByClassListIn(classIds);

        // 3. 过滤出与指定课程相关的通知
        List<Notification> courseNotifications = notifications.stream()
                .filter(notification -> {
                    // 检查通知是否与指定课程相关
                    // 通过班级关联到课程
                    return notification.getClassList().stream()
                            .anyMatch(nc -> {
                                // 获取班级所属的课程ID
                                return nc != null && nc.getCourseId() != null && nc.getCourseId().equals(courseId);
                            });
                })
                .collect(Collectors.toList());

        // 4. 转换为 DTO，并判断是否已读
        return courseNotifications.stream().map(n -> {
            StudentNoticeDTO dto = new StudentNoticeDTO();
            dto.setId(n.getId());
            dto.setTitle(n.getTitle());
            String content = n.getContent();
            if (content != null && content.length() > 100) {
                content = content.substring(0, 100) + "...";
            }
            dto.setContent(content);
            dto.setPublishTime(n.getCreateTime());
            // 通过teacherAccount查询教师姓名
            if (n.getTeacherAccount() != null) {
                User teacher = userRepository.findByAccount(n.getTeacherAccount());
                if (teacher != null) {
                    dto.setTeacherName(teacher.getName());
                } else {
                    dto.setTeacherName(n.getTeacherAccount());
                }
            }
            boolean isRead = notificationReadRepository.existsByNotificationIdAndStudentAccount(n.getId(), studentAccount);
            dto.setIsRead(isRead);
            return dto;
        }).collect(Collectors.toList());
    }
}