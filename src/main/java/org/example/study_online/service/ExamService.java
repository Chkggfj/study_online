package org.example.study_online.service;

import org.example.study_online.DTO.ExamDTO;
import org.example.study_online.DTO.ExamDetailResponseDTO;
import org.example.study_online.DTO.ExamQuestionDTO;
import org.example.study_online.DTO.ExamSubmitDTO;
import org.example.study_online.DTO.ExamTeacherEditDTO;
import org.example.study_online.DTO.PublishExamDTO;
import org.example.study_online.entity.Exam;
import org.example.study_online.entity.User;

import java.util.List;
import java.util.Map;

public interface ExamService {

    List<Exam> getExamsByTeacherId(Long teacherId);

    List<Exam> getExamsByCourseId(Long courseId);

    List<Exam> listStudentExams(User student);

    Exam getExamById(Long examId);

    List<ExamQuestionDTO> saveExam(PublishExamDTO dto);

    void deleteExam(Long examId);

    void publishExam(PublishExamDTO dto);

    void updateExamSchedule(PublishExamDTO dto);

    Map<Long, String> getExamClassNamesByCourseId(Long courseId);

    ExamTeacherEditDTO getExamForTeacherEdit(Long examId, Long teacherId);

    List<Long> getClassIdsByExamId(Long examId);

    List<ExamDTO>  listStudentExamsByCourse(Long courseId, String studentAccount);

    ExamDetailResponseDTO getExamDetailForStudent(Long examId, String studentAccount);

    void submitExam(ExamSubmitDTO dto, String studentAccount);

    Map<String, Object> getExamSubmissionStatus(Long examId);

    List<Map<String, Object>> getExamSubmissions(Long examId);

    Map<String, Object> getExamSubmissionById(Long submissionId);

    void gradeExam(Long submissionId, Map<Long, Double> scores, Double totalScore);

    Map<Integer, Map<String, Object>> getExamStatistics(Long examId);

}