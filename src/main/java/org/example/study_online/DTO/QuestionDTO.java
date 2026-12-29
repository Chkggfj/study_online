package org.example.study_online.DTO;

import java.util.List;
import org.example.study_online.entity.QuestionType;

import lombok.Data;

@Data
public class QuestionDTO {
    private Long id;
    private String content;
    private QuestionType type;
    private List<String> optionContents; // 选项文本
    private String correctAnswer;        // 选择题/填空题答案
    private Long creatorId;
    private String source;

}