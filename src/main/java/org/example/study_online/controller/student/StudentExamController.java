package org.example.study_online.controller.student;

import java.util.Map;
import org.example.study_online.entity.User;
import org.example.study_online.DTO.ExamDetailResponseDTO;
import org.example.study_online.DTO.ExamSubmitDTO;
import org.example.study_online.service.ExamService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/student/exam")
@RequiredArgsConstructor
public class StudentExamController {

    private final ExamService examService;

    @GetMapping("/detail/{examId}")
    public ResponseEntity<?> getExamDetail(@PathVariable Long examId, HttpSession session) {
        User student = (User) session.getAttribute("loginUser");
        try {
            ExamDetailResponseDTO detail = examService.getExamDetailForStudent(examId, student.getAccount());
            return ResponseEntity.ok(detail);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/submit")
    public ResponseEntity<?> submitExam(@RequestBody ExamSubmitDTO dto, HttpSession session) {
        User student = (User) session.getAttribute("loginUser");
        try {
            examService.submitExam(dto, student.getAccount());
            return ResponseEntity.ok(Map.of("success", true, "message", "提交成功"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }
}