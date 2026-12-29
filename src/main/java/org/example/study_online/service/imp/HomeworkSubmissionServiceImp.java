package org.example.study_online.service.imp;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.example.study_online.DTO.AnswerDTO;
import org.example.study_online.DTO.HomeworkSubmitDTO;
import org.example.study_online.entity.Homework;
import org.example.study_online.entity.HomeworkSubmission;
import org.example.study_online.entity.HomeworkSubmissionDetail;
import org.example.study_online.entity.Question;
import org.example.study_online.repository.HomeworkRepository;
import org.example.study_online.repository.HomeworkSubmissionDetailRepository;
import org.example.study_online.repository.HomeworkSubmissionRepository;
import org.example.study_online.repository.QuestionRepository;
import org.example.study_online.service.HomeworkSubmissionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class HomeworkSubmissionServiceImp implements HomeworkSubmissionService {

    private final HomeworkSubmissionRepository submissionRepository;
    private final HomeworkSubmissionDetailRepository detailRepository;
    private final HomeworkRepository homeworkRepository;
    private final QuestionRepository questionRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    @Transactional
    public void submitHomework(HomeworkSubmitDTO dto, String studentAccount) {
        // 1. 检查作业是否存在
        Homework homework = homeworkRepository.findById(dto.getHomeworkId())
                .orElseThrow(() -> new RuntimeException("作业不存在"));

        // 2. 检查是否已经提交过
        if (submissionRepository.existsByHomeworkIdAndStudentAccount(dto.getHomeworkId(), studentAccount)) {
            throw new RuntimeException("您已经提交过该作业，不可重复提交");
        }

        // 3. 创建提交主记录
        HomeworkSubmission submission = new HomeworkSubmission();
        submission.setHomework(homework);
        submission.setStudentAccount(studentAccount);
        submission.setContent(""); // 如果需要整体提交内容，可以存储 JSON
        // submitTime 和 graded 由 @PrePersist 自动设置
        submission = submissionRepository.save(submission);

        // 4. 保存每个题目的答案
        for (AnswerDTO answerDTO : dto.getAnswers()) {
            Question question = questionRepository.findById(answerDTO.getQuestionId())
                    .orElseThrow(() -> new RuntimeException("题目不存在: " + answerDTO.getQuestionId()));

            HomeworkSubmissionDetail detail = new HomeworkSubmissionDetail();
            detail.setSubmission(submission);
            detail.setQuestion(question);
            detail.setAnswer(answerDTO.getAnswer());
            detailRepository.save(detail);
        }
    }
}