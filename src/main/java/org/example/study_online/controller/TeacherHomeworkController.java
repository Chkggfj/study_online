package org.example.study_online.controller;

import jakarta.servlet.http.HttpSession;

import org.example.study_online.DTO.HomeworkDetailResponseDTO;
import org.example.study_online.DTO.HomeworkQuestionDTO;
import org.example.study_online.DTO.PublishHomeworkDTO;
import org.example.study_online.entity.CourseClass;
import org.example.study_online.entity.Homework;
import org.example.study_online.entity.HomeworkSubmission;
import org.example.study_online.entity.HomeworkSubmissionDetail;
import org.example.study_online.entity.Option;
import org.example.study_online.entity.User;
import org.example.study_online.repository.HomeworkSubmissionDetailRepository;
import org.example.study_online.service.CourseClassService;
import org.example.study_online.service.HomeworkService;
import org.example.study_online.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/teacher/course/homework")
public class TeacherHomeworkController {

    @Autowired
    private CourseClassService courseClassService;

    @Autowired
    private HomeworkService homeworkService;

    @Autowired
    private UserService userService;

    @Autowired
    private HomeworkSubmissionDetailRepository submissionDetailRepository;

    // /**
    //  * 1.作业列表（嵌入 course-detail 页面）
    //  */
    // @GetMapping("/list")
    // public String getHomeworkList(@RequestParam Long courseId, Model model) {

    //     // 查询该课程下的数量
    //     List<Homework> list = homeworkService.getHomeworkByCourseId(courseId);
    //     System.out.println("查询到的作业数量:" + list.size()); // 调试

    //     // 查询该课程下的班级
    //     List<CourseClass> classList = courseClassService.listByCourseId(courseId);
    //     model.addAttribute("classList", classList);
    //     System.out.println("班级个数 " + classList.size()); // 调试

    //     model.addAttribute("homeworkList", list); // 与 course-detail 模板一致
    //     model.addAttribute("contentType", "homework"); // 控制页面切换
    //     model.addAttribute("courseId", courseId);

    //     return "teacher/course-detail";
    // }

    /**
     * 2.跳转“创建作业页面”
     */
    @GetMapping("/create-page")
    public String createPage(HttpSession session, @RequestParam Long courseId, Model model) {
        User teacher = (User) session.getAttribute("loginUser");
        if (teacher == null) {
            return "redirect:/login";
        }

        model.addAttribute("courseId", courseId);
        model.addAttribute("teacherId", teacher.getId());

        return "teacher/homework-create"; // 新页面
    }

    /**
     * 3.提交创建作业
     */
    @PostMapping("/create")
    @ResponseBody
    public Map<String, Object> createHomework(@RequestBody PublishHomeworkDTO dto) {
        Map<String,Object> result = new HashMap<>();

        // 调用 service 保存作业
        List<HomeworkQuestionDTO> savedQuestions = homeworkService.saveHomework(dto);

        // 返回作业 ID 和题目信息
        result.put("homeworkId", dto.getHomeworkId()); // 新建作业时 service 会填充 ID
        result.put("questions", savedQuestions);

        return result;
    }
    /**
     * 4.查询班级列表接口（作业发布时选择班级）
     */
    @GetMapping("/classList")
    @ResponseBody
    public List<CourseClass> getClassList(@RequestParam Long courseId) {
        System.out.println("查询班级列表，课程ID:" + courseId); // 调试
        System.out.println("查询到的班级数量:" + courseClassService.listByCourseId(courseId).size()); // 调试   
        return courseClassService.listByCourseId(courseId);
    }

    /**
     * 5.发布作业
     */
    @PostMapping("/publish")
    public ResponseEntity<String> publishHomework(@RequestBody PublishHomeworkDTO dto) {
        homeworkService.publishHomework(dto);
        return ResponseEntity.ok("ok");
    }

    /**
     * 6.删除作业
     */
    @DeleteMapping("/delete")
    @ResponseBody
    public Map<String, Object> deleteHomework(@RequestParam Long homeworkId) {
        homeworkService.deleteHomework(homeworkId);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        return result;
    }

    /**
     * 7.作业详情接口（教师端）
     */
    @GetMapping("/detail/{homeworkId}")
    @ResponseBody
    public ResponseEntity<HomeworkDetailResponseDTO> getHomeworkDetailForTeacher(@PathVariable Long homeworkId) {
        HomeworkDetailResponseDTO detail = homeworkService.getHomeworkDetailForTeacher(homeworkId);
        return ResponseEntity.ok(detail);
    }

    /**
     * 8.编辑作业页面（复用创建页面，前端根据 homeworkId 是否存在来区分是创建还是编辑）
     * @param homeworkId
     * @param model
     * @return
     */
    @GetMapping("/edit")
    public String editHomeworkPage(@RequestParam Long homeworkId, Model model) {
        // 获取作业信息
        Homework homework = homeworkService.getHomeworkById(homeworkId);
        if (homework == null) {
            throw new RuntimeException("作业不存在");
        }

        // 将必要信息传递到前端
        model.addAttribute("homeworkId", homeworkId);
        model.addAttribute("courseId", homework.getCourseId());
        model.addAttribute("teacherId", homework.getTeacherId());
        // 复用创建作业的页面
        return "teacher/homework-create";
    }

    /**
     * 9.修改作业截止时间
     */
    @PatchMapping("/deadline")
    @ResponseBody
    public ResponseEntity<String> updateDeadline(@RequestParam Long homeworkId, @RequestParam String deadline) {
        try {
            homeworkService.updateHomeworkDeadline(homeworkId, deadline);
            return ResponseEntity.ok("success");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("修改失败：" + e.getMessage());
        }
    }

    /**
     * 10.更新作业（编辑模式）
     */
    @PutMapping("/update")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> updateHomework(@RequestBody PublishHomeworkDTO dto) {
        Map<String, Object> result = new HashMap<>();
        try {
            // 更新作业基本信息和题目
            List<HomeworkQuestionDTO> savedQuestions = homeworkService.updateHomework(dto);
            result.put("success", true);
            result.put("questions", savedQuestions);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }

    /**
     * 11.作业详情页面（教师端）
     */
    @GetMapping("/detail-page/{homeworkId}")
    public String homeworkDetailPage(@PathVariable Long homeworkId, 
                                    @RequestParam(defaultValue = "detail") String tab,
                                    HttpSession session, 
                                    Model model) {
        User teacher = (User) session.getAttribute("loginUser");
        if (teacher == null) {
            return "redirect:/login";
        }

        // 获取作业详情
        HomeworkDetailResponseDTO detail = homeworkService.getHomeworkDetailForTeacher(homeworkId);
        if (detail == null) {
            throw new RuntimeException("作业不存在");
        }

        // 获取作业的课程ID
        Homework homework = homeworkService.getHomeworkById(homeworkId);
        Long courseId = homework.getCourseId();

        // 获取作业提交情况
        Map<String, List<User>> submissionStatus = homeworkService.getHomeworkSubmissionStatus(homeworkId);
        List<User> completedStudents = submissionStatus.get("completed");
        List<User> uncompletedStudents = submissionStatus.get("uncompleted");

        // 获取作业提交列表（用于批阅）
        List<HomeworkSubmission> submissions = homeworkService.getHomeworkSubmissions(homeworkId);

        // 为每个提交记录添加学生名字
        List<Map<String, Object>> submissionWithNames = new ArrayList<>();
        for (HomeworkSubmission submission : submissions) {
            Map<String, Object> submissionInfo = new HashMap<>();
            submissionInfo.put("submission", submission);
            // 根据学生账号获取学生信息
            User student = userService.findByAccount(submission.getStudentAccount());
            submissionInfo.put("studentName", student != null ? student.getName() : submission.getStudentAccount());
            submissionWithNames.add(submissionInfo);
        }

        model.addAttribute("homework", detail);
        model.addAttribute("teacher", teacher);
        model.addAttribute("activeTab", tab); // 根据tab参数激活对应标签
        model.addAttribute("courseId", courseId); // 添加课程ID到模型
        model.addAttribute("completedStudents", completedStudents); // 已完成的学生
        model.addAttribute("uncompletedStudents", uncompletedStudents); // 未完成的学生
        model.addAttribute("submissions", submissionWithNames); // 作业提交列表（包含学生名字）

        return "teacher/homework-detail";
    }

    /**
     * 获取作业提交详情（用于批阅）
     */
    @GetMapping("/submission-detail/{submissionId}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getSubmissionDetail(@PathVariable Long submissionId) {
        // 获取提交记录
        HomeworkSubmission submission = homeworkService.getHomeworkSubmissionById(submissionId);
        if (submission == null) {
            return ResponseEntity.notFound().build();
        }

        // 获取作业详情（包含题目和正确答案）
        HomeworkDetailResponseDTO homeworkDetail = homeworkService.getHomeworkDetailForTeacher(submission.getHomework().getId());

        // 获取提交详情（学生答案）
        List<HomeworkSubmissionDetail> submissionDetails = submissionDetailRepository.findBySubmissionId(submissionId);

        // 构建返回数据
        Map<String, Object> result = new HashMap<>();
        
        // 构建提交信息对象，避免循环引用
        Map<String, Object> submissionInfo = new HashMap<>();
        submissionInfo.put("id", submission.getId());
        submissionInfo.put("studentAccount", submission.getStudentAccount());
        submissionInfo.put("submitTime", submission.getSubmitTime());
        submissionInfo.put("score", submission.getScore());
        submissionInfo.put("graded", submission.getGraded());
        
        // 构建提交详情对象，避免循环引用
        List<Map<String, Object>> submissionDetailsInfo = new ArrayList<>();
        for (HomeworkSubmissionDetail detail : submissionDetails) {
            Map<String, Object> detailInfo = new HashMap<>();
            detailInfo.put("id", detail.getId());
            detailInfo.put("answer", detail.getAnswer());
            detailInfo.put("correct", detail.getCorrect()); // 添加批阅结果
            
            // 添加题目信息
            Map<String, Object> questionInfo = new HashMap<>();
            questionInfo.put("id", detail.getQuestion().getId());
            questionInfo.put("content", detail.getQuestion().getContent());
            questionInfo.put("type", detail.getQuestion().getType().name());
            questionInfo.put("correctAnswer", detail.getQuestion().getCorrectAnswer());
            
            // 处理选项内容
            List<Option> options = detail.getQuestion().getOptions();
            List<String> optionContents = new ArrayList<>();
            if (options != null) {
                for (Option option : options) {
                    optionContents.add(option.getContent());
                }
            }
            questionInfo.put("optionContents", optionContents);
            detailInfo.put("question", questionInfo);
            
            submissionDetailsInfo.add(detailInfo);
        }
        
        result.put("submission", submissionInfo);
        result.put("homeworkDetail", homeworkDetail);
        result.put("submissionDetails", submissionDetailsInfo);

        return ResponseEntity.ok(result);
    }

    /**
     * 批阅作业
     */
    @PostMapping("/grade/{submissionId}")
    @ResponseBody
    public ResponseEntity<String> gradeHomework(@PathVariable Long submissionId, @RequestBody Map<String, Object> request) {
        try {
            // 解析请求数据
            Map<String, Object> scoresMap = (Map<String, Object>) request.get("scores");
            Object totalScoreObj = request.get("totalScore");
            Double totalScore = null;
            
            // 处理总分类型转换
            if (totalScoreObj != null) {
                if (totalScoreObj instanceof Integer) {
                    totalScore = ((Integer) totalScoreObj).doubleValue();
                } else if (totalScoreObj instanceof Double) {
                    totalScore = (Double) totalScoreObj;
                }
            }

            // 转换题目ID为Long类型，处理分数类型转换
            Map<Long, Double> scores = new HashMap<>();
            for (Map.Entry<String, Object> entry : scoresMap.entrySet()) {
                Long questionId = Long.parseLong(entry.getKey());
                Object scoreObj = entry.getValue();
                Double score = null;
                
                if (scoreObj instanceof Integer) {
                    score = ((Integer) scoreObj).doubleValue();
                } else if (scoreObj instanceof Double) {
                    score = (Double) scoreObj;
                }
                
                if (score != null) {
                    scores.put(questionId, score);
                }
            }

            // 批阅作业
            homeworkService.gradeHomework(submissionId, scores, totalScore);

            return ResponseEntity.ok("批阅成功");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body("批阅失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取作业统计数据
     */
    @GetMapping("/statistics/{homeworkId}")
    @ResponseBody
    public ResponseEntity<Map<Integer, Map<String, Object>>> getHomeworkStatistics(@PathVariable Long homeworkId) {
        try {
            Map<Integer, Map<String, Object>> statistics = homeworkService.getHomeworkStatistics(homeworkId);
            return ResponseEntity.ok(statistics);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().build();
        }
    }
}