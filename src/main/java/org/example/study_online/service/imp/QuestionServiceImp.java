package org.example.study_online.service.imp;

import org.example.study_online.entity.Homework;
import org.example.study_online.entity.Option;
import org.example.study_online.entity.Question;
import org.example.study_online.entity.QuestionType;
import org.example.study_online.repository.HomeworkQuestionRepository;
import org.example.study_online.repository.HomeworkRepository;
import org.example.study_online.repository.OptionRepository;
import org.example.study_online.repository.QuestionRepository;
import org.example.study_online.service.QuestionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor
@Service
public class QuestionServiceImp implements QuestionService {

    private final QuestionRepository questionRepository;
    private final OptionRepository optionRepository;
    private final HomeworkQuestionRepository homeworkQuestionRepository;

    /**
     * 1. 保存题目（新增或更新）
     * 2. 如果是选择题，处理选项（删除旧选项，保存新选项）
     * 3. 正确答案信息存储在 question.correctAnswer 中（单选/多选存选项标签，填空/判断存答案文本）
     */
    @Override
    @Transactional
    public void saveQuestion(Question question,List<String> optionContents) { 

        // 1. 保存题目
        questionRepository.save(question);

        // 2. 如果是选择题，处理选项
        if (question.getType() == QuestionType.SINGLE || question.getType() == QuestionType.MULTI) {
            // 删除旧选项
            if (question.getId() != null) {
                optionRepository.deleteByQuestionId(question.getId());
            }

            if (optionContents != null) {
                for (int i = 0; i < optionContents.size(); i++) {
                    Option opt = new Option();
                    opt.setQuestion(question);           // 关联 question
                    opt.setContent(optionContents.get(i));
                    String label = String.valueOf((char) (65 + i)); // A/B/C/D
                    opt.setLabel(label);
                    optionRepository.save(opt);
                }
            }

            // 3. 正确答案信息存储在 question.correctAnswer 中
            if (question.getCorrectAnswer() == null || question.getCorrectAnswer().isEmpty()) {
                throw new RuntimeException("正确答案不能为空");
            }
        }

        // 4. 填空/判断题答案保护
        if (question.getType() == QuestionType.FILL || question.getType() == QuestionType.TRUE_FALSE) {
            if (question.getCorrectAnswer() == null || question.getCorrectAnswer().isEmpty()) {
                throw new RuntimeException("答案不能为空");
            }
        }

        // 5. 主观题无需处理
    }

    /**
     * 根据作业 ID 查询题目列表（包含选项）
     */
    @Override
    public List<Question> findByHomeworkId(Long homeworkId) {
        return homeworkQuestionRepository.findQuestionsByHomeworkId(homeworkId);
    }

    @Override
    public void deleteById(Long id) {
        optionRepository.deleteByQuestionId(id);
        questionRepository.deleteById(id);
    }
}