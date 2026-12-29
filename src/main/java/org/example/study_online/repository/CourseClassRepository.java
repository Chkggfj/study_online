package org.example.study_online.repository;

import org.example.study_online.entity.CourseClass;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CourseClassRepository extends JpaRepository<CourseClass, Long> {
    List<CourseClass> findByCourseId(Long courseId);
    Optional<CourseClass> findByCourseIdAndClassName(Long courseId, String className);

    @Modifying
    @Query("DELETE FROM CourseClass cc WHERE cc.courseId = :courseId")
    void deleteByCourseId(@Param("courseId") Long courseId);
}
