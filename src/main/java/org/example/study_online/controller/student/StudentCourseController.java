package org.example.study_online.controller.student;

import java.util.List;

import org.example.study_online.DTO.ExamDTO;
import org.example.study_online.DTO.HomeworkDTO;
import org.example.study_online.entity.Courseware;
import org.example.study_online.entity.Exam;
import org.example.study_online.entity.Homework;
import org.example.study_online.entity.User;
import org.example.study_online.service.CourseService;
import org.example.study_online.service.CoursewareService;
import org.example.study_online.service.ExamService;
import org.example.study_online.service.HomeworkService;
import org.example.study_online.service.StudentNoticeService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@RestController
@RequestMapping("/student/course")
public class StudentCourseController {

    private final CourseService courseService;
    private final HomeworkService homeworkService;
    private final ExamService examService;
    private final CoursewareService coursewareService;
    private final StudentNoticeService studentNoticeService;


    // 作业列表：直接返回 List<Homework>
    @GetMapping("/{courseId}/homeworks")
    @ResponseBody
    public List<HomeworkDTO> getHomeworks(@PathVariable Long courseId, HttpSession session) {
        User student = (User) session.getAttribute("loginUser");
        return homeworkService.listStudentHomeworksByCourse(courseId, student.getAccount());
    }

    // 考试列表：直接返回 List<Exam>
    @GetMapping("/{courseId}/exams")
    public List<ExamDTO> getExams(@PathVariable Long courseId, HttpSession session) {
        User student = (User) session.getAttribute("loginUser");
        return examService.listStudentExamsByCourse(courseId, student.getAccount());
    }

    // 资源列表：直接返回 List<Courseware>
    @GetMapping("/{courseId}/resources")
    public List<Courseware> getResources(@PathVariable Long courseId) {
        return coursewareService.listByCourse(courseId);
    }

    // 通知列表：返回课程的所有通知
    @GetMapping("/{courseId}/notices")
    public List<org.example.study_online.DTO.StudentNoticeDTO> getNotices(@PathVariable Long courseId, HttpSession session) {
        User student = (User) session.getAttribute("loginUser");
        return studentNoticeService.getStudentNoticesByCourse(courseId, student.getAccount());
    }
}