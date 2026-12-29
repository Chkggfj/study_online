package org.example.study_online.controller;

import jakarta.servlet.http.HttpSession;
import org.example.study_online.entity.CourseClass;
import org.example.study_online.entity.User;
import org.example.study_online.service.CourseClassService;
import org.example.study_online.service.CourseService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/teacher/class")
public class TeacherClassController {

    private final CourseClassService courseClassService;
    private final CourseService courseService;

    public TeacherClassController(CourseClassService courseClassService,
                                  CourseService courseService) {
        this.courseClassService = courseClassService;
        this.courseService = courseService;
    }

    /**
     * 0. 跳转页面
     */
    @GetMapping("/create-page")
    public String createClassPage(Long courseId, Model model){

        model.addAttribute("courseId", courseId);

        return "teacher/class-create";
    }


    /**
     * 1. 创建班级
     */
    @PostMapping("/create")
    public String createClass(@RequestParam Long courseId,
                              @RequestParam String className,
                              HttpSession session,
                              RedirectAttributes redirectAttributes) {

        User teacher = (User) session.getAttribute("loginUser");

        boolean success = courseClassService.createClass(courseId, className, teacher.getAccount());

        if (!success) {
            redirectAttributes.addFlashAttribute("error", "班级名称已存在，请使用其他名称");
        }

        return "redirect:/teacher/course/detail/" + courseId;
    }

    /**
     * 2. 删除班级
     */
    @PostMapping("/delete/{classId}")
    public String deleteClass(@PathVariable Long classId,
                              RedirectAttributes redirectAttributes) {

        CourseClass courseClass = courseClassService.getClassById(classId);
        if (courseClass == null) {
            redirectAttributes.addFlashAttribute("error", "班级不存在");
            return "redirect:/teacher/index";
        }

        Long courseId = courseClass.getCourseId();
        courseClassService.deleteClass(classId);
        redirectAttributes.addFlashAttribute("message", "班级删除成功");

        return "redirect:/teacher/course/detail/" + courseId;
    }
}
