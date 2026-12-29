package org.example.study_online.repository;

import org.example.study_online.entity.NotificationClass;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface NotificationClassRepository extends JpaRepository<NotificationClass, Long> {
    List<NotificationClass> findByNotificationId(Long notificationId);

    @Modifying
    @Query("DELETE FROM NotificationClass nc WHERE nc.courseClass.id = :classId")
    void deleteByCourseClassId(@Param("classId") Long classId);
}
