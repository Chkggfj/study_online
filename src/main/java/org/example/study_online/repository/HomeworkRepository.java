package org.example.study_online.repository;

import org.example.study_online.entity.Homework;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HomeworkRepository extends JpaRepository<Homework, Long> {

    // 根据教师ID查询作业
    List<Homework> findByTeacherId(Long teacherId);

    // 根据课程ID查询作业
    List<Homework> findByCourseId(Long courseId);

    // 根据课程ID和班级ID列表查询已发布的作业
    @Query("SELECT h FROM Homework h " +
           "JOIN HomeworkClass hc ON hc.homework.id = h.id " +
           "WHERE h.courseId = :courseId " +
           "AND hc.courseClass.id IN :classIds " +
           "AND h.status = 'PUBLISHED'")
    List<Homework> findPublishedByCourseAndClasses(@Param("courseId") Long courseId,
                                                   @Param("classIds") List<Long> classIds);
}