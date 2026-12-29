package org.example.study_online.repository;

import org.example.study_online.entity.ExamClass;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExamClassRepository extends JpaRepository<ExamClass, Long> {

    List<ExamClass> findByExamId(Long examId);

    List<ExamClass> findByCourseClassId(Long courseClassId);

    void deleteByExamId(Long examId);

    @Modifying
    @Query("DELETE FROM ExamClass ec WHERE ec.courseClass.id = :classId")
    void deleteByCourseClassId(@Param("classId") Long classId);

}