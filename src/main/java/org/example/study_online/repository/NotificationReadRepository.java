package org.example.study_online.repository;

import org.example.study_online.entity.NotificationRead;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationReadRepository extends JpaRepository<NotificationRead, Long> {
    long countByNotificationId(Long notificationId);

    boolean existsByNotificationIdAndStudentAccount(
            Long notificationId,
            String studentAccount
    );
}
