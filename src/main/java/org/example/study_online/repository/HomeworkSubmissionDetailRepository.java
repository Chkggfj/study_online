package org.example.study_online.repository;

import org.example.study_online.entity.HomeworkSubmissionDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HomeworkSubmissionDetailRepository extends JpaRepository<HomeworkSubmissionDetail, Long> {

    List<HomeworkSubmissionDetail> findBySubmissionIdAndQuestionId(Long submissionId, Long questionId);

    List<HomeworkSubmissionDetail> findBySubmissionId(Long submissionId);

    void deleteBySubmissionHomeworkId(Long homeworkId);
}