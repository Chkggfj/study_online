package org.example.study_online.controller;

import jakarta.servlet.http.HttpSession;

import org.example.study_online.DTO.ExamQuestionDTO;
import org.example.study_online.DTO.ExamTeacherEditDTO;
import org.example.study_online.DTO.PublishExamDTO;
import org.example.study_online.entity.Exam;
import org.example.study_online.entity.ExamQuestion;
import org.example.study_online.entity.Question;
import org.example.study_online.entity.Option;
import org.example.study_online.entity.CourseClass;
import org.example.study_online.entity.User;
import org.example.study_online.service.CourseClassService;
import org.example.study_online.service.ExamService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Controller
@RequestMapping("/teacher/course/exam")
public class TeacherExamController {

    @Autowired
    private ExamService examService;

    @Autowired
    private CourseClassService courseClassService;

    /**
     * 跳转"创建考试页面"（可选 examId 编辑未发布试卷）
     */
    @GetMapping("/create-page")
    public String createPage(HttpSession session,
                             @RequestParam Long courseId,
                             @RequestParam(required = false) Long examId,
                             Model model) {
        User teacher = (User) session.getAttribute("loginUser");
        if (teacher == null) {
            return "redirect:/login";
        }

        if (examId != null) {
            Exam ex = examService.getExamById(examId);
            if (ex == null || !Objects.equals(ex.getTeacherId(), teacher.getId().longValue())
                    || !Objects.equals(ex.getCourseId(), courseId)) {
                return "redirect:/teacher/course/detail/" + courseId + "?type=exam";
            }
            if (ex.getStartTime() != null && ex.getEndTime() != null) {
                return "redirect:/teacher/course/detail/" + courseId + "?type=exam";
            }
        }

        model.addAttribute("courseId", courseId);
        model.addAttribute("teacherId", teacher.getId());
        model.addAttribute("examId", examId);

        return "teacher/exam-create";
    }

    /**
     * 教师端加载未发布考试题目（编辑用）
     */
    @GetMapping("/edit-data")
    @ResponseBody
    public Map<String, Object> editData(HttpSession session, @RequestParam Long examId) {
        Map<String, Object> result = new HashMap<>();
        User teacher = (User) session.getAttribute("loginUser");
        if (teacher == null) {
            result.put("success", false);
            result.put("message", "未登录");
            return result;
        }
        try {
            ExamTeacherEditDTO data = examService.getExamForTeacherEdit(examId, teacher.getId().longValue());
            result.put("success", true);
            result.put("data", data);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    /**
     * 提交创建/保存考试（仅题目，不含发布）
     */
    @PostMapping("/create")
    @ResponseBody
    public Map<String, Object> createExam(@RequestBody PublishExamDTO dto) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<ExamQuestionDTO> savedQuestions = examService.saveExam(dto);
            result.put("success", true);
            result.put("examId", dto.getExamId());
            result.put("questions", savedQuestions);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    /**
     * 查询班级列表接口（考试发布时选择班级）
     */
    @GetMapping("/classList")
    @ResponseBody
    public List<CourseClass> getClassList(@RequestParam Long courseId) {
        return courseClassService.listByCourseId(courseId);
    }

    /** 已发布考试当前绑定的班级 id（修改时间时预选用） */
    @GetMapping("/class-binding")
    @ResponseBody
    public List<Long> getExamClassBinding(@RequestParam Long examId) {
        return examService.getClassIdsByExamId(examId);
    }

    /**
     * 发布考试
     */
    @PostMapping("/publish")
    @ResponseBody
    public Map<String, Object> publishExam(@RequestBody PublishExamDTO dto) {
        Map<String, Object> result = new HashMap<>();
        try {
            examService.publishExam(dto);
            result.put("success", true);
            result.put("message", "考试发布成功");
            result.put("courseId", dto.getCourseId());
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    /**
     * 已发布且未开始：仅修改时间与班级
     */
    @PostMapping("/update-schedule")
    @ResponseBody
    public Map<String, Object> updateSchedule(@RequestBody PublishExamDTO dto) {
        Map<String, Object> result = new HashMap<>();
        try {
            examService.updateExamSchedule(dto);
            result.put("success", true);
            result.put("message", "考试时间已更新");
            result.put("courseId", dto.getCourseId());
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }
    /**
     * 查看考试详情
     */
    @GetMapping("/detail")
    public String examDetail(@RequestParam Long id, Model model) {
        try {
            model.addAttribute("exam", examService.getExamById(id));
            model.addAttribute("examId", id);
            
            return "teacher/exam-detail";
        } catch (Exception e) {
            model.addAttribute("error", "考试不存在或已删除");
            return "teacher/exam-detail";
        }
    }

    /**
     * 跳转考试详情页面（包含详情、提交情况、批阅、统计四个标签页）
     */
    @GetMapping("/detail-page/{examId}")
    public String examDetailPage(@PathVariable Long examId, @RequestParam(required = false) String tab, Model model) {
        try {
            // 获取考试信息
            Exam exam = examService.getExamById(examId);
            if (exam == null) {
                model.addAttribute("error", "考试不存在或已删除");
                model.addAttribute("courseId", 0); // 添加默认值
                model.addAttribute("submittedStudents", new ArrayList<>());
                model.addAttribute("unSubmittedStudents", new ArrayList<>());
                model.addAttribute("submissions", new ArrayList<>());
                return "teacher/exam-detail";
            }
            
            // 构建考试详情模型，包含题目信息
            Map<String, Object> examModel = new HashMap<>();
            examModel.put("id", exam.getId());
            examModel.put("title", exam.getTitle());
            examModel.put("totalScore", exam.getTotalScore());
            examModel.put("startTime", exam.getStartTime());
            examModel.put("endTime", exam.getEndTime());
            examModel.put("status", exam.getStatus());
            examModel.put("courseId", exam.getCourseId());
            
            // 处理题目信息
            List<Map<String, Object>> questions = new ArrayList<>();
            if (exam.getExamQuestions() != null && !exam.getExamQuestions().isEmpty()) {
                for (ExamQuestion examQuestion : exam.getExamQuestions()) {
                    Map<String, Object> questionMap = new HashMap<>();
                    questionMap.put("score", examQuestion.getScore());
                    
                    Question question = examQuestion.getQuestion();
                    if (question != null) {
                        Map<String, Object> questionDetail = new HashMap<>();
                        questionDetail.put("id", question.getId());
                        questionDetail.put("type", question.getType());
                        questionDetail.put("content", question.getContent());
                        questionDetail.put("correctAnswer", question.getCorrectAnswer());
                        
                        // 处理选项
                        List<String> optionContents = new ArrayList<>();
                        if (question.getOptions() != null && !question.getOptions().isEmpty()) {
                            for (Option option : question.getOptions()) {
                                optionContents.add(option.getContent());
                            }
                        }
                        questionDetail.put("optionContents", optionContents);
                        
                        questionMap.put("question", questionDetail);
                    }
                    
                    questions.add(questionMap);
                }
            }
            examModel.put("questions", questions);
            
            // 获取提交情况
            Map<String, Object> submissionStatus = examService.getExamSubmissionStatus(examId);
            model.addAttribute("submittedStudents", submissionStatus.get("submittedStudents") != null ? submissionStatus.get("submittedStudents") : new ArrayList<>());
            model.addAttribute("unSubmittedStudents", submissionStatus.get("unSubmittedStudents") != null ? submissionStatus.get("unSubmittedStudents") : new ArrayList<>());
            
            // 获取提交列表
            List<Map<String, Object>> submissions = examService.getExamSubmissions(examId);
            model.addAttribute("submissions", submissions != null ? submissions : new ArrayList<>());
            
            model.addAttribute("exam", examModel);
            model.addAttribute("courseId", exam.getCourseId()); // 单独添加 courseId
            model.addAttribute("examId", examId);
            // 默认选中的标签页
            model.addAttribute("activeTab", tab != null ? tab : "detail");
            return "teacher/exam-detail";
        } catch (Exception e) {
            e.printStackTrace();
            model.addAttribute("error", "考试不存在或已删除");
            model.addAttribute("courseId", 0); // 添加默认值
            model.addAttribute("submittedStudents", new ArrayList<>());
            model.addAttribute("unSubmittedStudents", new ArrayList<>());
            model.addAttribute("submissions", new ArrayList<>());
            return "teacher/exam-detail";
        }
    }

    /**
     * 获取考试提交情况
     */
    @GetMapping("/submission-status/{examId}")
    @ResponseBody
    public Map<String, Object> getSubmissionStatus(@PathVariable Long examId) {
        try {
            Map<String, Object> status = examService.getExamSubmissionStatus(examId);
            return status;
        } catch (Exception e) {
            e.printStackTrace();
            Map<String, Object> error = new HashMap<>();
            error.put("error", "获取提交情况失败");
            return error;
        }
    }

    /**
     * 获取考试提交列表
     */
    @GetMapping("/submissions/{examId}")
    @ResponseBody
    public List<Map<String, Object>> getSubmissions(@PathVariable Long examId) {
        try {
            List<Map<String, Object>> submissions = examService.getExamSubmissions(examId);
            return submissions;
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    /**
     * 获取考试提交详情
     */
    @GetMapping("/submission-detail/{submissionId}")
    @ResponseBody
    public Map<String, Object> getSubmissionDetail(@PathVariable Long submissionId) {
        try {
            Map<String, Object> detail = examService.getExamSubmissionById(submissionId);
            return detail;
        } catch (Exception e) {
            e.printStackTrace();
            Map<String, Object> error = new HashMap<>();
            error.put("error", "获取提交详情失败");
            return error;
        }
    }

    /**
     * 批阅考试
     */
    @PostMapping("/grade/{submissionId}")
    @ResponseBody
    public Map<String, Object> gradeExam(@PathVariable Long submissionId, @RequestBody Map<String, Object> request) {
        try {
            Map<String, Object> result = new HashMap<>();
            // 提取分数数据
            Map<Long, Double> scores = new HashMap<>();
            Double totalScore = 0.0;
            
            // 处理前端传递的分数数据
            if (request.containsKey("scores")) {
                Map<String, Object> scoresMap = (Map<String, Object>) request.get("scores");
                for (Map.Entry<String, Object> entry : scoresMap.entrySet()) {
                    try {
                        Long questionId = Long.parseLong(entry.getKey());
                        // 前端传递的可能是整数，需要转换为 Double
                        Object scoreObj = entry.getValue();
                        Double score = 0.0;
                        if (scoreObj instanceof Integer) {
                            score = ((Integer) scoreObj).doubleValue();
                        } else if (scoreObj instanceof Double) {
                            score = (Double) scoreObj;
                        }
                        scores.put(questionId, score);
                        totalScore += score;
                    } catch (Exception e) {
                        // 忽略解析错误
                    }
                }
            }
            
            // 调用服务方法进行批阅
            examService.gradeExam(submissionId, scores, totalScore);
            
            result.put("success", true);
            result.put("message", "批阅成功");
            return result;
        } catch (Exception e) {
            e.printStackTrace();
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "批阅失败：" + e.getMessage());
            return error;
        }
    }

    /**
     * 获取考试统计数据
     */
    @GetMapping("/statistics/{examId}")
    @ResponseBody
    public Map<Integer, Map<String, Object>> getExamStatistics(@PathVariable Long examId) {
        try {
            Map<Integer, Map<String, Object>> statistics = examService.getExamStatistics(examId);
            return statistics;
        } catch (Exception e) {
            e.printStackTrace();
            return new HashMap<>();
        }
    }

    /**
     * 删除考试
     */
    @PostMapping("/delete")
    public String deleteExam(@RequestParam Long examId, @RequestParam Long courseId) {
        examService.deleteExam(examId);
        return "redirect:/teacher/course/detail/" + courseId + "?type=exam";
    }
}