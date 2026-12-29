package org.example.study_online.DTO;

import lombok.Data;
import java.util.List;

@Data
public class ExamSubmitDTO {
    private Long examId;
    private List<AnswerDTO> answers;
}