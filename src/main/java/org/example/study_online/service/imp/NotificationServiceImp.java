package org.example.study_online.service.imp;

import jakarta.transaction.Transactional;
import org.example.study_online.entity.CourseClass;
import org.example.study_online.entity.Notification;
import org.example.study_online.entity.NotificationClass;
import org.example.study_online.entity.NotificationRead;
import org.example.study_online.repository.ClassStudentRepository;
import org.example.study_online.repository.NotificationClassRepository;
import org.example.study_online.repository.NotificationReadRepository;
import org.example.study_online.repository.NotificationRepository;
import org.example.study_online.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class NotificationServiceImp implements NotificationService {

    @Autowired
    private NotificationRepository notificationRepository;
    @Autowired
    private NotificationReadRepository notificationReadRepository;
    @Autowired
    private NotificationClassRepository notificationClassRepository;
    @Autowired
    private ClassStudentRepository classStudentRepository;

    @Override
    @Transactional
    public void createNotification(Long courseId,
                                   @RequestParam List<Long> classIds,
                                   String title,
                                   String content,String teacherAccount){
        Notification n = new Notification();

        n.setCourseId(courseId);
        n.setTitle(title);
        n.setContent(content);
        n.setCreateTime(LocalDateTime.now());
        n.setTeacherAccount(teacherAccount);

        notificationRepository.save(n);

        // 保存发送班级
        if(classIds != null && !classIds.isEmpty()){
            for(Long classId : classIds){

                NotificationClass nc = new NotificationClass();
                
                Notification notification = new Notification();
                notification.setId(n.getId());
                nc.setNotification(notification);
                
                CourseClass courseClass = new CourseClass();
                courseClass.setId(classId);
                nc.setCourseClass(courseClass);

                notificationClassRepository.save(nc);
            }
        }
    }

    @Override
    public List<Notification> listByCourse(Long courseId){
        List<Notification> notifications = notificationRepository.findByCourseId(courseId);
        
        for(Notification n : notifications){
            if(n.getClassList() != null && !n.getClassList().isEmpty()){
                String classNames = n.getClassList().stream()
                        .map(CourseClass::getClassName)
                        .reduce((a, b) -> a + ", " + b)
                        .orElse("");
                n.setClassNames(classNames);
                
                List<Long> classIds = n.getClassList().stream()
                        .map(CourseClass::getId)
                        .collect(Collectors.toList());
                
                List<String> studentAccounts = classStudentRepository.findStudentAccountsByClassIds(classIds);
                Set<String> uniqueStudents = new HashSet<>(studentAccounts);
                n.setTotalCount((long) uniqueStudents.size());
            } else {
                n.setClassNames("全部班级");
                n.setTotalCount(0L);
            }
            
            long readCount = getReadCount(n.getId());
            n.setReadCount(readCount);
        }
        
        return notifications;
    }

    @Override
    public void markAsRead(Long notificationId, String studentAccount) {

        if(notificationReadRepository
                .existsByNotificationIdAndStudentAccount(notificationId, studentAccount)) {
            return;
        }

        Notification notification =
                notificationRepository.findById(notificationId).orElseThrow();

        NotificationRead read = new NotificationRead();

        read.setNotification(notification);
        read.setStudentAccount(studentAccount);
        read.setReadTime(LocalDateTime.now());

        notificationReadRepository.save(read);
    }

    @Override
    public long getReadCount(Long notificationId) {
        return notificationReadRepository.countByNotificationId(notificationId);
    }

    @Override
    public Notification getNotificationById(Long id) {
        Notification notification = notificationRepository.findById(id).orElse(null);
        if (notification != null) {
            if(notification.getClassList() != null && !notification.getClassList().isEmpty()){
                String classNames = notification.getClassList().stream()
                        .map(CourseClass::getClassName)
                        .reduce((a, b) -> a + ", " + b)
                        .orElse("");
                notification.setClassNames(classNames);
                
                List<Long> classIds = notification.getClassList().stream()
                        .map(CourseClass::getId)
                        .collect(Collectors.toList());
                
                List<String> studentAccounts = classStudentRepository.findStudentAccountsByClassIds(classIds);
                Set<String> uniqueStudents = new HashSet<>(studentAccounts);
                notification.setTotalCount((long) uniqueStudents.size());
            } else {
                notification.setClassNames("全部班级");
                notification.setTotalCount(0L);
            }
            
            long readCount = getReadCount(notification.getId());
            notification.setReadCount(readCount);
        }
        return notification;
    }

}
