package org.example.study_online.controller;

import jakarta.servlet.http.HttpSession;
import org.example.study_online.entity.Course;
import org.example.study_online.entity.CourseClass;
import org.example.study_online.entity.Exam;
import org.example.study_online.entity.Homework;
import org.example.study_online.entity.Notification;
import org.example.study_online.entity.User;
import org.example.study_online.service.CourseClassService;
import org.example.study_online.service.CourseService;
import org.example.study_online.service.CoursewareService;
import org.example.study_online.service.ExamService;
import org.example.study_online.service.HomeworkService;
import org.example.study_online.service.NotificationService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.BiConsumer;

@Controller
@RequestMapping("/teacher/course")
public class TeacherCourseController {
    private final CourseService courseService;
    private final CourseClassService courseClassService;
    private final NotificationService notificationService;
    private final HomeworkService homeworkService;
    private final ExamService examService;
    private final CoursewareService coursewareService;
    private final Map<String, BiConsumer<Long, Model>> contentLoaderMap = new HashMap<>();


    @Value("${file.upload-path}")
    private String fileUploadPath;

    public TeacherCourseController(CourseService courseService,
                                   CourseClassService courseClassService,
                                   NotificationService notificationService,
                                   HomeworkService homeworkService,
                                   ExamService examService,
                                   CoursewareService coursewareService) {
        this.courseService = courseService;
        this.courseClassService = courseClassService;
        this.notificationService = notificationService;
        this.homeworkService = homeworkService;
        this.examService = examService;
        this.coursewareService = coursewareService;
        initContentLoader();
    }

    /**
     * 存入type和相应内容
     */
    private void initContentLoader() {

        contentLoaderMap.put("class", (courseId, model) -> {
            List<CourseClass> list =
                    courseClassService.listByCourseId(courseId);

            model.addAttribute("classList", list);
        });


        contentLoaderMap.put("notice", (courseId, model) -> {
            List<Notification> list =
                    notificationService.listByCourse(courseId);

            model.addAttribute("noticeList", list);
        });

        contentLoaderMap.put("homework", (courseId, model) -> {
            List<Homework> list =
                    homeworkService.getHomeworkByCourseId(courseId);

            model.addAttribute("homeworkList", list);
            model.addAttribute("homeworkClassNamesMap", homeworkService.getHomeworkClassNamesByCourseId(courseId));
        });

        contentLoaderMap.put("exam", (courseId, model) -> {
            // 获取当前教师ID，这里需要从session或model中获取
            // 暂时使用空列表，后续在detail方法中处理
            model.addAttribute("examList", List.of());
        });

        contentLoaderMap.put("resource", (courseId, model) -> {
            model.addAttribute("coursewareList", coursewareService.listByCourse(courseId));
            model.addAttribute("canManageResources", true);
        });

    }


    /**
     * 新建课程
     */
    @PostMapping("/create")
    public String createCourse(HttpSession session,
                               @RequestParam String name,
                               @RequestParam String startTime,
                               @RequestParam String endTime,
                               @RequestParam(required = false) MultipartFile coverFile
                               )throws IOException {
        User teacher = (User)session.getAttribute("loginUser");
        if (teacher == null) {
            return "redirect:/login";
        }

        Course course = new Course();
        course.setName(name);
        course.setStartTime(java.time.LocalDate.parse(startTime));
        course.setEndTime(java.time.LocalDate.parse(endTime));

        // ===== 处理封面 =====
        if (coverFile != null && !coverFile.isEmpty()) {
            String fileName = System.currentTimeMillis() + "_" + coverFile.getOriginalFilename();
            File dir = new File(fileUploadPath + "course");
            if (!dir.exists()) dir.mkdirs();

            File dest = new File(dir, fileName);
            coverFile.transferTo(dest);

            course.setCoverImage("/upload/course/" + fileName);
        }
        courseService.createCourse(course,teacher);
        return "redirect:/teacher/index";
    }

    /**
     * 更新课程
     */
    @PostMapping("/update")
    public String updateCourse(
            @RequestParam Long id,
            @RequestParam String name,
            @RequestParam String startTime,
            @RequestParam String endTime,
            @RequestParam(required = false) MultipartFile coverFile,
            HttpSession session,
            RedirectAttributes redirectAttributes
    ) throws IOException {
        System.out.println("Update course request received: id=" + id + ", name=" + name);
        
        // 打印session信息
        System.out.println("Session ID: " + session.getId());
        System.out.println("Session attributes: " + session.getAttributeNames());
        
        User teacher = (User) session.getAttribute("loginUser");
        System.out.println("Teacher object: " + teacher);
        
        if (teacher == null) {
            System.out.println("User not logged in, redirecting to login");
            return "redirect:/login";
        }

        try {
            Course course = new Course();
            course.setId(id);
            course.setName(name);
            course.setStartTime(java.time.LocalDate.parse(startTime));
            course.setEndTime(java.time.LocalDate.parse(endTime));

            // 处理封面
            if (coverFile != null && !coverFile.isEmpty()) {
                String fileName = System.currentTimeMillis() + "_" + coverFile.getOriginalFilename();
                // 确保使用配置的绝对路径
                System.out.println("Using file upload path: " + fileUploadPath);
                File dir = new File(fileUploadPath + "course");
                System.out.println("Creating directory: " + dir.getAbsolutePath());
                if (!dir.exists()) {
                    boolean created = dir.mkdirs();
                    System.out.println("Directory created: " + created);
                }

                File dest = new File(dir, fileName);
                System.out.println("Saving file to: " + dest.getAbsolutePath());
                coverFile.transferTo(dest);

                course.setCoverImage("/upload/course/" + fileName);
                System.out.println("Updated cover image: " + course.getCoverImage());
            }

            courseService.updateCourse(course, teacher);
            System.out.println("Course updated successfully: " + id);
            redirectAttributes.addFlashAttribute("message", "课程更新成功");
            redirectAttributes.addFlashAttribute("messageType", "success");
        } catch (Exception e) {
            System.out.println("Update error: " + e.getMessage());
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("message", "更新失败：" + e.getMessage());
            redirectAttributes.addFlashAttribute("messageType", "error");
        }

        return "redirect:/teacher/index";
    }

    /**
     * 右侧信息展示
     * @param courseId
     * @param model
     * @return
     */
    @GetMapping("/detail/{courseId}")
    public String detail(
            @PathVariable Long courseId,
            @RequestParam(defaultValue = "class") String type,
            HttpSession session,
            Model model
    ){
        User teacher = (User) session.getAttribute("loginUser");
        if (teacher == null) {
            return "redirect:/login";
        }
        //公共信息
        Course course = courseService.getCourseById(courseId);

        model.addAttribute("course", course);
        model.addAttribute("teacher", teacher);
        //动态内容
        BiConsumer<Long, Model> loader = contentLoaderMap.get(type);

        if(loader != null){
            loader.accept(courseId, model);
        }

        // 特殊处理考试列表
        if ("exam".equals(type)) {
            List<Exam> examList = examService.getExamsByCourseId(courseId);
            examList.removeIf(Objects::isNull);
            model.addAttribute("examList", examList);
            model.addAttribute("examClassNamesMap", examService.getExamClassNamesByCourseId(courseId));
        }

        model.addAttribute("courseId", courseId);
        model.addAttribute("contentType", type);

        return "teacher/course-detail";
    }

    /**
     * 删除课程
     */
    @PostMapping("/delete/{courseId}")
    public String deleteCourse(
            @PathVariable Long courseId,
            HttpSession session,
            RedirectAttributes redirectAttributes
    ) {
        User teacher = (User) session.getAttribute("loginUser");
        if (teacher == null) {
            return "redirect:/login";
        }

        try {
            courseService.deleteCourse(courseId, teacher);
            redirectAttributes.addFlashAttribute("message", "课程删除成功");
            redirectAttributes.addFlashAttribute("messageType", "success");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("message", "删除失败：" + e.getMessage());
            redirectAttributes.addFlashAttribute("messageType", "error");
        }

        return "redirect:/teacher/index";
    }

}
