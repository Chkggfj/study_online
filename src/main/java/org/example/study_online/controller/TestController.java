package org.example.study_online.controller;

import org.example.study_online.service.imp.CourseServiceImp;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/test")
public class TestController {

    @Autowired
    private CourseServiceImp courseService;

    @PostMapping("/deleteCourse")
    public String deleteCourse(@RequestParam Long courseId, RedirectAttributes redirectAttributes) {
        try {
            courseService.deleteCourseForTest(courseId);
            redirectAttributes.addFlashAttribute("message", "课程删除成功");
            redirectAttributes.addFlashAttribute("messageType", "success");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("message", "删除失败：" + e.getMessage());
            redirectAttributes.addFlashAttribute("messageType", "error");
        }
        return "redirect:/teacher/index";
    }
}
