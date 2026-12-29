package org.example.study_online.controller;

import jakarta.servlet.http.HttpSession;
import org.example.study_online.entity.Course;
import org.example.study_online.entity.User;
import org.example.study_online.service.CourseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/teacher")
public class TeacherController {

    @Autowired
    private CourseService courseService;

    /**
     * 教师首页
     */
    @GetMapping("/index")
    public String index(HttpSession session, Model model) {

        // 1. 从 session 中取当前登录用户
        User teacher = (User) session.getAttribute("loginUser");

        // 2. 检查用户是否登录
        if (teacher == null) {
            return "redirect:/login";
        }

        // 3. 查询该教师教授的课程
        List<Course> courseList = courseService.listTeacherCourses(teacher);

        // 4. 放入 model
        model.addAttribute("teacher", teacher);
        model.addAttribute("courseList", courseList);

        return "teacher/index";
    }

    @GetMapping("/account")
    public String account(HttpSession session, Model model) {
        User teacher = (User) session.getAttribute("loginUser");
        if (teacher == null) {
            return "redirect:/login";
        }
        model.addAttribute("teacher", teacher);
        return "teacher/account";
    }
}
