package org.example.study_online.controller;

import jakarta.servlet.http.HttpSession;
import org.example.study_online.entity.Course;
import org.example.study_online.entity.User;
import org.example.study_online.service.CourseService;
import org.example.study_online.service.CoursewareService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/student/course")
public class StudentCourseResourceController {

    private final CourseService courseService;
    private final CoursewareService coursewareService;

    public StudentCourseResourceController(CourseService courseService, CoursewareService coursewareService) {
        this.courseService = courseService;
        this.coursewareService = coursewareService;
    }

    @GetMapping("/{id}/resource")
    public String resourcePage(@PathVariable Long id, HttpSession session, Model model) {
        User user = (User) session.getAttribute("loginUser");
        if (user == null) {
            return "redirect:/login";
        }

        Course course = courseService.getCourseById(id);
        model.addAttribute("course", course);
        model.addAttribute("coursewareList", coursewareService.listByCourse(id));
        model.addAttribute("user", user);
        return "student/course-resource";
    }
}
