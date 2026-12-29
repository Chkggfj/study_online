package org.example.study_online.controller;

import jakarta.servlet.http.HttpSession;
import org.example.study_online.entity.Course;
import org.example.study_online.entity.CourseClass;
import org.example.study_online.entity.Notification;
import org.example.study_online.entity.User;
import org.example.study_online.service.CourseClassService;
import org.example.study_online.service.CourseService;
import org.example.study_online.service.NotificationService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/teacher/course/notice")
public class NotificationController {

    private final NotificationService notificationService;
    private final CourseService courseService;
    private final CourseClassService courseClassService;

    public NotificationController(NotificationService notificationService,
                                  CourseService courseService,CourseClassService courseClassService) {
        this.notificationService = notificationService;
        this.courseService = courseService;
        this.courseClassService = courseClassService;
    }

    /**
     * 0. 跳转页面
     */
    @GetMapping("/create-page")
    public String createNoticePage(Long courseId, Model model){

        model.addAttribute("courseId", courseId);

        // 查询班级列表
        List<CourseClass> classList = courseClassService.listByCourseId(courseId);
        model.addAttribute("classList", classList);
        return "teacher/notice-create";
    }


    /**
     * 1. 新建通知
     * @param courseId
     * @param classIds
     * @param title
     * @param content
     * @return
     */

    @PostMapping("/create")
    public String create(
            @RequestParam Long courseId,
            @RequestParam(required = false) List<Long> classIds,
            @RequestParam String title,
            @RequestParam String content,
            HttpSession session
    ) {
        User teacher = (User) session.getAttribute("loginUser");
        String teacher_account = teacher.getAccount();
        notificationService.createNotification(courseId, classIds, title, content,teacher_account);

        // 创建完成返回课程详情并切到通知页面
        return "redirect:/teacher/course/detail/" + courseId + "?type=notice";
    }

    /**
     * 查看通知详情
     */
    @GetMapping("/detail")
    public String noticeDetail(Long id, Long courseId, Model model) {
        Notification notification = notificationService.getNotificationById(id);
        if (notification == null) {
            model.addAttribute("error", "通知不存在");
            return "error";
        }
        
        model.addAttribute("notification", notification);
        
        // 获取关联的课程信息
        Course course = courseService.getCourseById(notification.getCourseId());
        model.addAttribute("course", course);
        
        // 获取通知发布的班级列表
        List<CourseClass> classList = courseClassService.listByCourseId(notification.getCourseId());
        model.addAttribute("classList", classList);
        
        return "teacher/notice-detail";
    }

} 

