package org.example.study_online.controller;

import jakarta.servlet.http.HttpSession;
import org.example.study_online.entity.Course;
import org.example.study_online.entity.Courseware;
import org.example.study_online.entity.User;
import org.example.study_online.service.CourseService;
import org.example.study_online.service.CoursewareService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.File;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

@Controller
@RequestMapping("/teacher/course")
public class TeacherCoursewareController {
    private final CourseService courseService;
    private final CoursewareService coursewareService;

    @Value("${file.upload-path}")
    private String fileUploadPath;

    public TeacherCoursewareController(CourseService courseService, CoursewareService coursewareService) {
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
        model.addAttribute("teacher", user);
        model.addAttribute("coursewareList", coursewareService.listByCourse(id));
        model.addAttribute("contentType", "resource");
        model.addAttribute("canManageResources", "teacher".equals(user.getRole()));
        return "teacher/course-detail";
    }

    @PostMapping("/{id}/resource/upload")
    public String uploadResource(@PathVariable Long id,
                                 @RequestParam("file") MultipartFile file,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) throws IOException {
        User user = (User) session.getAttribute("loginUser");
        if (user == null) {
            return "redirect:/login";
        }

        if (file == null || file.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "请选择要上传的资源文件");
            return "redirect:/teacher/course/" + id + "/resource";
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null) {
            redirectAttributes.addFlashAttribute("error", "文件名称无效");
            return "redirect:/teacher/course/" + id + "/resource";
        }

        String[] allowedExt = {".pdf", ".docx", ".pptx"};
        String lower = originalFilename.toLowerCase();
        boolean ok = Arrays.stream(allowedExt).anyMatch(lower::endsWith);
        if (!ok) {
            redirectAttributes.addFlashAttribute("error", "仅支持 pdf, docx, pptx 文件");
            return "redirect:/teacher/course/" + id + "/resource";
        }

        String fileName = System.currentTimeMillis() + "_" + originalFilename;
        File dir = new File(fileUploadPath + "courseware/" + id);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        File dest = new File(dir, fileName);
        file.transferTo(dest);

        Courseware courseware = new Courseware();
        courseware.setCourseId(id);
        courseware.setFilename(fileName);
        String encodedFileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8)
                .replace("+", "%20"); // 空格编码为 %20 而非 +
        courseware.setUrl("/upload/courseware/" + id + "/" + encodedFileName);
        courseware.setSize(file.getSize());
        courseware.setUploadTime(java.time.LocalDateTime.now());
        coursewareService.save(courseware);

        redirectAttributes.addFlashAttribute("success", "资源上传成功");
        return "redirect:/teacher/course/" + id + "/resource";
    }

    @PostMapping("/{id}/resource/{coursewareId}/delete")
    public String deleteResource(@PathVariable Long id,
                                 @PathVariable Long coursewareId,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute("loginUser");
        if (user == null) {
            return "redirect:/login";
        }

        coursewareService.findById(coursewareId).ifPresent(courseware -> {
            if (courseware.getCourseId().equals(id)) {
                // 删除文件
                File file = new File(fileUploadPath + "courseware/" + id + "/" + courseware.getFilename());
                if (file.exists()) {
                    file.delete();
                }
                coursewareService.deleteById(coursewareId);
            }
        });

        redirectAttributes.addFlashAttribute("success", "资源已删除");
        return "redirect:/teacher/course/" + id + "/resource";
    }

    @PostMapping("/{id}/courseware/{coursewareId}/delete")
    public String deleteCourseware(@PathVariable Long id,
                                   @PathVariable Long coursewareId,
                                   HttpSession session,
                                   RedirectAttributes redirectAttributes) {
        User teacher = (User) session.getAttribute("loginUser");
        if (teacher == null) {
            return "redirect:/login";
        }

        coursewareService.findById(coursewareId).ifPresent(courseware -> {
            if (courseware.getCourseId().equals(id)) {
                // 删除文件
                File file = new File(fileUploadPath + "courseware/" + id + "/" + courseware.getFilename());
                if (file.exists()) {
                    file.delete();
                }
                coursewareService.deleteById(coursewareId);
            }
        });

        redirectAttributes.addFlashAttribute("success", "课件已删除");
        return "redirect:/teacher/course/" + id + "/courseware";
    }
}
