package org.example.study_online.repository;

import org.example.study_online.entity.HomeworkSubmission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
// HomeworkSubmissionRepository.java
public interface HomeworkSubmissionRepository extends JpaRepository<HomeworkSubmission, Long> {
    Optional<HomeworkSubmission> findByHomeworkIdAndStudentAccount(Long homeworkId, String studentAccount);
    boolean existsByHomeworkIdAndStudentAccount(Long homeworkId, String studentAccount);
    @Query("SELECT DISTINCT h.homework.id FROM HomeworkSubmission h WHERE h.studentAccount = :studentAccount")
    List<Long> findSubmittedHomeworkIdsByStudentAccount(@Param("studentAccount") String studentAccount);

    @Query("SELECT DISTINCT h.studentAccount FROM HomeworkSubmission h WHERE h.homework.id = :homeworkId")
    List<String> findSubmittedStudentAccountsByHomeworkId(@Param("homeworkId") Long homeworkId);

    // 根据作业ID查询所有提交记录
    List<HomeworkSubmission> findByHomeworkId(Long homeworkId);

    void deleteByHomeworkId(Long homeworkId);
}