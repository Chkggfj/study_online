package org.example.study_online.repository;

import org.example.study_online.entity.ExamSubmissionDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ExamSubmissionDetailRepository extends JpaRepository<ExamSubmissionDetail, Long> {
    List<ExamSubmissionDetail> findBySubmissionId(Long submissionId);

    void deleteBySubmissionExamId(Long examId);
}