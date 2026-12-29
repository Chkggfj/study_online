package org.example.study_online.controller.student;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import org.example.study_online.DTO.HomeworkDetailResponseDTO;
import org.example.study_online.entity.Course;
import org.example.study_online.entity.User;
import org.example.study_online.service.ClassStudentService;
import org.example.study_online.service.CourseService;
import org.example.study_online.service.ExamService;
import org.example.study_online.service.HomeworkService;
import org.example.study_online.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Controller
@RequestMapping("/student")
public class StudentController {

    @Autowired
    private CourseService courseService;

    @Autowired
    private HomeworkService homeworkService;

    @Autowired
    private ExamService examService;

    @Autowired
    private ClassStudentService classStudentService;

    @Autowired
    private UserService userService;

    /**
     * 学生首页
     */
    @GetMapping("/index")
    public String index(HttpSession session, Model model) {
        // 1. 从 session 中取当前登录用户
        User student = (User) session.getAttribute("loginUser");
        if (student == null) {
            return "redirect:/login";
        }

        // 2. 查询该学生加入的课程
        List<Map<String, Object>> courseList = courseService.listStudentCourses(student);

        // 3. 放入 model
        model.addAttribute("student", student);
        model.addAttribute("courseList", courseList);

        return "student/index";
    }

    @GetMapping("/course/detail/{id}")
    public String courseDetail(@PathVariable Long id, Model model, HttpSession session) {
        // 获取课程信息（包括课程名称、封面、教师等）
        Course course = courseService.getCourseById(id);
        // 查询教师姓名
        User teacher = userService.findByAccount(course.getTeacherAccount());
        if (teacher != null) {
            course.setTeacherName(teacher.getName());
        }
            model.addAttribute("course", course);
        // 返回课程详情页模板（该页面包含作业/考试/资源的选项卡）
        return "student/course-detail";
    }

    @GetMapping("/info")
    @ResponseBody
    public Map<String, Object> studentInfo(HttpSession session) {
        User student = (User) session.getAttribute("loginUser");
        if (student == null) {
            return Collections.emptyMap();
        }

        Map<String, Object> info = new HashMap<>();
        info.put("account", student.getAccount());
        info.put("name", student.getName());
        info.put("avatar", student.getAvatar());
        info.put("role", student.getRole());
        return info;
    }

    @GetMapping("/courses")
    @ResponseBody
    public List<Map<String, Object>> studentCourses(HttpSession session) {
        User student = (User) session.getAttribute("loginUser");
        if (student == null) {
            return Collections.emptyList();
        }
        return courseService.listStudentCourses(student);
    }

    @GetMapping("/homework/list")
    @ResponseBody
    public List<org.example.study_online.DTO.HomeworkDTO> studentHomework(HttpSession session) {
        User student = (User) session.getAttribute("loginUser");
        if (student == null) {
            return Collections.emptyList();
        }
        return homeworkService.listStudentHomework(student);
    }

    @GetMapping("/exam/list")
    @ResponseBody
    public List<org.example.study_online.entity.Exam> studentExams(HttpSession session) {
        User student = (User) session.getAttribute("loginUser");
        if (student == null) {
            return Collections.emptyList();
        }
        return examService.listStudentExams(student);
    }

    /**
     * 学生账号管理页面
     */
    @GetMapping("/account")
    public String account(HttpSession session, Model model) {
        User student = (User) session.getAttribute("loginUser");
        if (student == null) {
            return "redirect:/login";
        }
        model.addAttribute("student", student);
        return "student/account";
    }

    /**
     * 作业详情页
     */
    @GetMapping("/homework/detail/{homeworkId}")
    public String homeworkDetail(@PathVariable Long homeworkId, HttpSession session, Model model) {
        User student = (User) session.getAttribute("loginUser");
        if (student == null) {
            return "redirect:/login";
        }

        HomeworkDetailResponseDTO homeworkDetail = homeworkService.getHomeworkDetailForStudent(homeworkId, student.getAccount());
        if (homeworkDetail == null) {
            return "redirect:/student/index";
        }

        System.out.println("homeworkDetail: " + homeworkDetail);

        model.addAttribute("homework", homeworkDetail);
        model.addAttribute("student", student);
        return "student/homework-detail";
    }

    @GetMapping("/exam/view/{examId}")
    public String examView(@PathVariable Long examId, HttpSession session, Model model) {
        User student = (User) session.getAttribute("loginUser");
        if (student == null) {
            return "redirect:/login";
        }
        org.example.study_online.entity.Exam exam = examService.getExamById(examId);
        if (exam == null) {
            return "redirect:/student/index";
        }
        model.addAttribute("exam", exam);
        return "student/exam-detail";
    }
    // /**
    //  * 提交作业
    //  */
    // @PostMapping("/homework/submit/{homeworkId}")
    // public String submitHomework(@PathVariable Long homeworkId,
    //                             HttpServletRequest request,
    //                             HttpSession session,
    //                             RedirectAttributes redirectAttributes) {
    //     User student = (User) session.getAttribute("loginUser");
    //     if (student == null) {
    //         return "redirect:/login";
    //     }

    //     try {
    //         // 解析表单数据并提交作业
    //         homeworkService.submitHomework(homeworkId, student.getAccount(), request.getParameterMap());
    //         redirectAttributes.addFlashAttribute("message", "作业提交成功！");
    //         redirectAttributes.addFlashAttribute("messageType", "success");
    //     } catch (Exception e) {
    //         redirectAttributes.addFlashAttribute("message", "作业提交失败：" + e.getMessage());
    //         redirectAttributes.addFlashAttribute("messageType", "error");
    //     }

    //     return "redirect:/student/homework/detail/" + homeworkId;
    // }


}