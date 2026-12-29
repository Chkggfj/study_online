package org.example.study_online.service;

import org.example.study_online.entity.Question;

import java.util.List;

public interface QuestionService {

    List<Question> findByHomeworkId(Long homeworkId);

    void deleteById(Long id);

    void saveQuestion(Question question,List<String> optionContents);
}