package org.example.study_online.repository;

import org.example.study_online.entity.Exam;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExamRepository extends JpaRepository<Exam, Long> {

    List<Exam> findByTeacherId(Long teacherId);
    
    List<Exam> findByCourseId(Long courseId);
    
    // 根据课程ID和班级ID列表查询已发布（有时间）的考试
    @Query("SELECT DISTINCT e FROM Exam e " +
           "JOIN ExamClass ec ON ec.exam.id = e.id " +
           "WHERE e.courseId = :courseId " +
           "AND ec.courseClass.id IN :classIds " +
           "AND e.startTime IS NOT NULL " +
           "AND e.endTime IS NOT NULL")
    List<Exam> findPublishedByCourseAndClasses(@Param("courseId") Long courseId,
                                               @Param("classIds") List<Long> classIds);

}