package org.example.study_online.repository;

import org.example.study_online.entity.ExamQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExamQuestionRepository extends JpaRepository<ExamQuestion, Long> {

    List<ExamQuestion> findByExamId(Long examId);

    void deleteByExamId(Long examId);

    @Query("SELECT eq FROM ExamQuestion eq JOIN FETCH eq.question q LEFT JOIN FETCH q.options WHERE eq.exam.id = :examId ORDER BY eq.orderIndex")
    List<ExamQuestion> findByExamIdWithQuestionAndOptions(@Param("examId") Long examId);

}