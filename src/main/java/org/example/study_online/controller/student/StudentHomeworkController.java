package org.example.study_online.controller.student;

import lombok.RequiredArgsConstructor;

import org.example.study_online.DTO.AnswerDTO;
import org.example.study_online.DTO.HomeworkSubmitDTO;
import org.example.study_online.entity.User;
import org.example.study_online.service.HomeworkSubmissionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpSession;
import java.util.Map;

@RestController
@RequestMapping("/student/homework")
@RequiredArgsConstructor
public class StudentHomeworkController {

    private final HomeworkSubmissionService submissionService;

    @PostMapping("/submit")
    public ResponseEntity<?> submitHomework(@RequestBody HomeworkSubmitDTO dto, HttpSession session) {
        System.out.println("接收到的 homeworkId: " + dto.getHomeworkId());
        if (dto.getAnswers() != null) {
            for (AnswerDTO ans : dto.getAnswers()) {
                System.out.println("问题ID: " + ans.getQuestionId() + ", 答案: " + ans.getAnswer());
            }
        }
        // 1. 从 Session 中获取当前登录学生
        User student = (User) session.getAttribute("loginUser");
        if (student == null) {
            return ResponseEntity.status(401).body(Map.of("success", false, "message", "未登录，请重新登录"));
        }

        // 2. 调用 Service 保存提交记录
        try {
            submissionService.submitHomework(dto, student.getAccount());
            return ResponseEntity.ok(Map.of("success", true, "message", "作业提交成功"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("success", false, "message", "服务器内部错误，请稍后重试"));
        }
    }
}