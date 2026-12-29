package org.example.study_online.repository;

import java.util.List;

import org.example.study_online.entity.HomeworkQuestion;
import org.example.study_online.entity.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.transaction.Transactional;

public interface HomeworkQuestionRepository extends JpaRepository<HomeworkQuestion, Long> {
    List<HomeworkQuestion> findByHomeworkId(Long homeworkId);

    @Query("SELECT hq.question FROM HomeworkQuestion hq WHERE hq.homework.id = :homeworkId ORDER BY hq.orderIndex ASC")
    List<Question> findQuestionsByHomeworkId(@Param("homeworkId") Long homeworkId);

    @Modifying
    @Transactional
    @Query("DELETE FROM HomeworkQuestion hq WHERE hq.homework.id = :homeworkId")
    void deleteByHomeworkId(@Param("homeworkId") Long homeworkId);

    @Query("SELECT hq FROM HomeworkQuestion hq JOIN FETCH hq.question q LEFT JOIN FETCH q.options WHERE hq.homework.id = :homeworkId ORDER BY hq.orderIndex")
    List<HomeworkQuestion> findByHomeworkIdWithQuestionAndOptions(@Param("homeworkId") Long homeworkId);
    
}