package org.example.study_online.controller;

import jakarta.servlet.http.HttpSession;
import org.example.study_online.entity.CourseClass;
import org.example.study_online.entity.User;
import org.example.study_online.repository.UserRepository;
import org.example.study_online.service.ClassStudentService;
import org.example.study_online.service.CourseClassService;
import org.example.study_online.utils.ExcelUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/teacher/class")
public class ClassStudentController {

    @Autowired
    private ClassStudentService classStudentService;

    @Autowired
    private CourseClassService courseClassService;

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/{classId}/students")
    public String studentsPage(@PathVariable Long classId, Model model, HttpSession session) {
        User teacher = (User) session.getAttribute("loginUser");
        if (teacher == null) {
            return "redirect:/";
        }

        CourseClass courseClass = courseClassService.getClassById(classId);
        List<User> classStudents = classStudentService.getStudentsByClassId(classId);
        
        List<User> allStudents = userRepository.findAll();
        List<User> availableStudents = allStudents.stream()
                .filter(u -> "student".equals(u.getRole()))
                .filter(u -> !classStudents.stream()
                        .anyMatch(cs -> cs.getAccount().equals(u.getAccount())))
                .collect(Collectors.toList());

        model.addAttribute("courseClass", courseClass);
        model.addAttribute("classStudents", classStudents);
        model.addAttribute("availableStudents", availableStudents);
        model.addAttribute("studentCount", classStudents.size());

        return "teacher/class-students";
    }

    @PostMapping("/{classId}/add-student")
    public String addStudent(
            @PathVariable Long classId,
            @RequestParam String studentAccount,
            RedirectAttributes redirectAttributes) {
        
        User student = userRepository.findByAccount(studentAccount);
        if (student == null) {
            redirectAttributes.addFlashAttribute("message", "学生账号不存在");
            redirectAttributes.addFlashAttribute("messageType", "error");
            return "redirect:/teacher/class/" + classId + "/students";
        }
        
        if (!"student".equals(student.getRole())) {
            redirectAttributes.addFlashAttribute("message", "该账号不是学生账号");
            redirectAttributes.addFlashAttribute("messageType", "error");
            return "redirect:/teacher/class/" + classId + "/students";
        }
        
        if (classStudentService.isStudentInClass(classId, studentAccount)) {
            redirectAttributes.addFlashAttribute("message", "该学生已在班级中");
            redirectAttributes.addFlashAttribute("messageType", "error");
            return "redirect:/teacher/class/" + classId + "/students";
        }
        
        classStudentService.addStudentToClass(classId, studentAccount);
        redirectAttributes.addFlashAttribute("message", "添加学生成功：" + student.getName());
        redirectAttributes.addFlashAttribute("messageType", "success");
        return "redirect:/teacher/class/" + classId + "/students";
    }

    @PostMapping("/{classId}/remove-student")
    public String removeStudent(
            @PathVariable Long classId,
            @RequestParam String studentAccount) {
        
        classStudentService.removeStudentFromClass(classId, studentAccount);
        return "redirect:/teacher/class/" + classId + "/students";
    }

    @PostMapping("/{classId}/batch-import")
    public String batchImportStudents(
            @PathVariable Long classId,
            @RequestParam("file") MultipartFile file,
            RedirectAttributes redirectAttributes) {
        
        if (file.isEmpty()) {
            redirectAttributes.addFlashAttribute("message", "请选择文件");
            redirectAttributes.addFlashAttribute("messageType", "error");
            return "redirect:/teacher/class/" + classId + "/students";
        }

        try {
            List<String> accounts = ExcelUtils.parseStudentAccounts(file);
            int successCount = 0;
            
            for (String account : accounts) {
                if (account != null && !account.isEmpty()) {
                    try {
                        classStudentService.addStudentToClass(classId, account);
                        successCount++;
                    } catch (Exception e) {
                        // 跳过无效账号
                    }
                }
            }
            
            redirectAttributes.addFlashAttribute("message", 
                    "批量导入成功，共添加 " + successCount + " 名学生");
            redirectAttributes.addFlashAttribute("messageType", "success");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("message", "导入失败：" + e.getMessage());
            redirectAttributes.addFlashAttribute("messageType", "error");
        }
        
        return "redirect:/teacher/class/" + classId + "/students";
    }
}
