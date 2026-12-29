package org.example.study_online.service;

import org.example.study_online.DTO.HomeworkSubmitDTO;

public interface HomeworkSubmissionService {
    void submitHomework(HomeworkSubmitDTO dto, String studentAccount);
}