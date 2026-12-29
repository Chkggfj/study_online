package org.example.study_online.repository;

import org.example.study_online.entity.Courseware;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CoursewareRepository extends JpaRepository<Courseware, Long> {

    List<Courseware> findByCourseIdOrderByUploadTimeDesc(Long courseId);

}
