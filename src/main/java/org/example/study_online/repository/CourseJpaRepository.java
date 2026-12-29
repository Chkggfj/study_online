package org.example.study_online.repository;

import org.example.study_online.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CourseJpaRepository extends JpaRepository<Course, Long> {
    List<Course> findByTeacherAccount(String teacherAccount);
}
