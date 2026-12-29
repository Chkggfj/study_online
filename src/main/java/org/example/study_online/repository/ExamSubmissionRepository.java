package org.example.study_online.repository;

import org.example.study_online.entity.ExamSubmission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface ExamSubmissionRepository extends JpaRepository<ExamSubmission, Long> {
    Optional<ExamSubmission> findByExamIdAndStudentAccount(Long examId, String studentAccount);
    boolean existsByExamIdAndStudentAccount(Long examId, String studentAccount);

    @Query("SELECT DISTINCT e.exam.id FROM ExamSubmission e WHERE e.studentAccount = :studentAccount")
    List<Long> findSubmittedExamIdsByStudentAccount(@Param("studentAccount") String studentAccount);

    @Query("SELECT DISTINCT e.studentAccount FROM ExamSubmission e WHERE e.exam.id = :examId")
    List<String> findSubmittedStudentAccountsByExamId(@Param("examId") Long examId);

    List<ExamSubmission> findByExamId(Long examId);

    void deleteByExamId(Long examId);
}