package org.example.study_online.service;

import org.example.study_online.DTO.HomeworkDTO;
import org.example.study_online.DTO.HomeworkDetailResponseDTO;
import org.example.study_online.DTO.HomeworkQuestionDTO;
import org.example.study_online.DTO.PublishHomeworkDTO;
import org.example.study_online.entity.Homework;
import org.example.study_online.entity.HomeworkSubmission;
import org.example.study_online.entity.User;
import java.util.List;
import java.util.Map;

public interface HomeworkService {

    List<Homework> getHomeworkByTeacherId(Long teacherId);

    List<Homework> getHomeworkByCourseId(Long courseId);

    List<HomeworkDTO> listStudentHomework(User student);

    Map<Long, String> getHomeworkClassNamesByCourseId(Long courseId);

    Homework getHomeworkById(Long homeworkId);

    List<HomeworkQuestionDTO> saveHomework(PublishHomeworkDTO dto);
    void deleteHomework(Long homeworkId);

    void publishHomework(PublishHomeworkDTO dto);

    List<HomeworkDTO> listStudentHomeworksByCourse(Long courseId, String studentAccount);

    HomeworkDetailResponseDTO getHomeworkDetailForTeacher(Long homeworkId);

    HomeworkDetailResponseDTO getHomeworkDetailForStudent(Long homeworkId, String studentAccount);

    void submitHomework(Long homeworkId, String studentAccount, Map<String, String[]> parameterMap);

    void updateHomeworkDeadline(Long homeworkId, String deadline);

    List<HomeworkQuestionDTO> updateHomework(PublishHomeworkDTO dto);

    /**
     * 获取作业提交情况
     * @param homeworkId 作业ID
     * @return Map<String, List<User>>，包含已完成和未完成的学生名单
     */
    Map<String, List<User>> getHomeworkSubmissionStatus(Long homeworkId);

    /**
     * 获取作业提交列表
     * @param homeworkId 作业ID
     * @return 作业提交列表
     */
    List<HomeworkSubmission> getHomeworkSubmissions(Long homeworkId);

    /**
     * 获取作业提交详情
     * @param submissionId 提交ID
     * @return 作业提交详情
     */
    HomeworkSubmission getHomeworkSubmissionById(Long submissionId);

    /**
     * 批阅作业
     * @param submissionId 提交ID
     * @param scores 题目分数映射
     * @param totalScore 总分
     */
    void gradeHomework(Long submissionId, Map<Long, Double> scores, Double totalScore);
    
    /**
     * 获取作业统计数据
     * @param homeworkId 作业ID
     * @return 作业统计数据，包含每道题的错误人数和选择题每个选项的选择人数
     */
    Map<Integer, Map<String, Object>> getHomeworkStatistics(Long homeworkId);
}