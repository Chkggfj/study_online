package org.example.study_online.repository;

import org.example.study_online.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository
        extends JpaRepository<Notification, Long> {

    List<Notification> findByCourseId(Long courseId);

    @Query("SELECT DISTINCT n FROM Notification n " +
           "JOIN NotificationClass nc ON nc.notification = n " +
           "WHERE nc.courseClass.id IN :classIds " +
           "ORDER BY n.createTime DESC")
    List<Notification> findNotificationsByClassIds(@Param("classIds") List<Long> classIds);

    @Query("SELECT DISTINCT n FROM Notification n JOIN n.classList c WHERE c.id IN :classIds ORDER BY n.createTime DESC")
    List<Notification> findDistinctByClassListIn(@Param("classIds") List<Long> classIds);

}
