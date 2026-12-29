// StudentNoticeController.java
package org.example.study_online.controller.student;

import lombok.RequiredArgsConstructor;
import org.example.study_online.DTO.StudentNoticeDTO;
import org.example.study_online.entity.Notification;
import org.example.study_online.entity.User;
import org.example.study_online.repository.UserRepository;
import org.example.study_online.service.StudentNoticeService;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Controller
@RequestMapping("/student/notice")
public class StudentNoticeController {

    private final StudentNoticeService noticeService;
    private final UserRepository userRepository;
    
    public StudentNoticeController(StudentNoticeService noticeService, UserRepository userRepository) {
        this.noticeService = noticeService;
        this.userRepository = userRepository;
    }

    @GetMapping("/list")
    @ResponseBody
    public ResponseEntity<List<StudentNoticeDTO>> listNotices(HttpSession session) {
        User student = (User) session.getAttribute("loginUser");
        if (student == null) {
            return ResponseEntity.status(401).build();
        }
        return ResponseEntity.ok(noticeService.getStudentNotices(student.getAccount()));
    }

    @GetMapping("/detail/{id}")
    public String noticeDetail(@PathVariable Long id, HttpSession session, Model model) {
        User student = (User) session.getAttribute("loginUser");
        if (student == null) {
            return "redirect:/login";
        }
        // 标记已读
        noticeService.markAsRead(id, student.getAccount());
        Notification notice = noticeService.getNotificationDetail(id);
        // 添加教师姓名到模型
        if (notice.getTeacherAccount() != null) {
            User teacher = userRepository.findByAccount(notice.getTeacherAccount());
            if (teacher != null) {
                model.addAttribute("teacherName", teacher.getName());
            } else {
                model.addAttribute("teacherName", notice.getTeacherAccount());
            }
        }
        model.addAttribute("notice", notice);
        return "student/notice-detail";
    }

    @GetMapping("/unread-count")
    @ResponseBody
    public ResponseEntity<?> getUnreadCount(HttpSession session) {
        User student = (User) session.getAttribute("loginUser");
        if (student == null) {
            return ResponseEntity.status(401).build();
        }
        List<StudentNoticeDTO> notices = noticeService.getStudentNotices(student.getAccount());
        int unreadCount = 0;
        for (StudentNoticeDTO notice : notices) {
            if (notice.getIsRead() == null || !notice.getIsRead()) {
                unreadCount++;
            }
        }
        return ResponseEntity.ok().body(Map.of("count", unreadCount));
    }
}