package org.example.study_online.DTO;

import lombok.Data;

import java.util.List;

@Data
public class ExamTeacherEditDTO {

    private Long examId;
    private String title;
    private Double totalScore;
    private Long courseId;
    private List<QuestionRow> questions;

    @Data
    public static class QuestionRow {
        private Long questionId;
        private String type;
        private String content;
        private List<String> optionContents;
        private String correctAnswer;
        private Double score;
        private Integer orderIndex;
    }
}
