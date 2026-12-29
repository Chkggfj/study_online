package org.example.study_online.DTO;

import java.util.List;

import lombok.Data;

@Data
public class HomeworkSubmitDTO {
    private Long homeworkId;
    private List<AnswerDTO> answers;
} 