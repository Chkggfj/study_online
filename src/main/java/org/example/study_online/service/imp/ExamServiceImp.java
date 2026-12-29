package org.example.study_online.service.imp;

import org.example.study_online.DTO.AnswerDTO;
import org.example.study_online.DTO.ExamDTO;
import org.example.study_online.DTO.ExamDetailResponseDTO;
import org.example.study_online.DTO.ExamQuestionDTO;
import org.example.study_online.DTO.ExamQuestionDetailDTO;
import org.example.study_online.DTO.ExamSubmitDTO;
import org.example.study_online.DTO.ExamTeacherEditDTO;
import org.example.study_online.DTO.PublishExamDTO;
import org.example.study_online.DTO.QuestionDTO;
import org.example.study_online.entity.Exam;
import org.example.study_online.entity.ExamClass;
import org.example.study_online.entity.ExamQuestion;
import org.example.study_online.entity.ExamSubmission;
import org.example.study_online.entity.ExamSubmissionDetail;
import org.example.study_online.entity.Option;
import org.example.study_online.entity.Question;
import org.example.study_online.entity.User;
import org.example.study_online.repository.CourseClassRepository;
import org.example.study_online.repository.ExamClassRepository;
import org.example.study_online.repository.ExamQuestionRepository;
import org.example.study_online.repository.ExamRepository;
import org.example.study_online.repository.ExamSubmissionDetailRepository;
import org.example.study_online.repository.ExamSubmissionRepository;
import org.example.study_online.repository.OptionRepository;
import org.example.study_online.repository.QuestionRepository;
import org.example.study_online.service.ClassStudentService;
import org.example.study_online.service.ExamService;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Service
public class ExamServiceImp implements ExamService {

    private final QuestionRepository questionRepository;

    private final ExamRepository examRepository;

    private final ExamClassRepository examClassRepository;

    private final ExamQuestionRepository examQuestionRepository;

    private final CourseClassRepository courseClassRepository;

    private final ClassStudentService classStudentService;

    private final ExamSubmissionRepository examSubmissionRepository;

    private final ExamSubmissionDetailRepository examSubmissionDetailRepository;

    private final OptionRepository optionRepository;

    private final org.example.study_online.repository.UserRepository userRepository;

    private LocalDateTime parseExamDateTime(String s) {
        if (s == null || s.isBlank()) {
            throw new RuntimeException("时间不能为空");
        }
        try {
            return LocalDateTime.parse(s);
        } catch (DateTimeParseException e) {
            return LocalDateTime.parse(s, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        }
    }

    @Override
    public List<Exam> getExamsByTeacherId(Long teacherId) {
        return examRepository.findByTeacherId(teacherId);
    }

    @Override
    public List<Exam> getExamsByCourseId(Long courseId) {
        return examRepository.findByCourseId(courseId);
    }

    @Override
    public List<Exam> listStudentExams(User student) {
        List<Long> classIds = classStudentService.getClassIdsByStudentAccount(student.getAccount());
        if (classIds == null || classIds.isEmpty()) {
            return List.of();
        }

        List<Long> examIds = classIds.stream()
                .flatMap(classId -> examClassRepository.findByCourseClassId(classId).stream())
                .map(ec -> ec.getExam().getId())
                .distinct()
                .toList();

        if (examIds.isEmpty()) {
            return List.of();
        }

        return examRepository.findAllById(examIds).stream()
                .filter(exam -> exam.getStartTime() != null && exam.getEndTime() != null)
                .toList();
    }

    @Override
    public Exam getExamById(Long examId) {
        Optional<Exam> optional = examRepository.findById(examId);
        if (optional.isPresent()) {
            Exam exam = optional.get();
            // 加载考试题目
            if (exam.getExamQuestions() != null) {
                // 确保题目按照顺序排列
                exam.getExamQuestions().sort(Comparator.comparingInt(ExamQuestion::getOrderIndex));
                // 加载每个题目的选项
                for (ExamQuestion examQuestion : exam.getExamQuestions()) {
                    Question question = examQuestion.getQuestion();
                    if (question != null) {
                        // 加载选项
                        List<Option> options = optionRepository.findByQuestionId(question.getId());
                        question.setOptions(options);
                        // 为题目添加 optionContents 字段，用于前端显示
                        if (options != null && !options.isEmpty()) {
                            List<String> optionContents = options.stream()
                                    .map(Option::getContent)
                                    .collect(Collectors.toList());
                            // 使用反射或其他方式添加 optionContents 字段
                            try {
                                java.lang.reflect.Field field = Question.class.getDeclaredField("optionContents");
                                field.setAccessible(true);
                                field.set(question, optionContents);
                            } catch (Exception e) {
                                // 如果字段不存在，忽略异常
                            }
                        }
                    }
                }
            }
            return exam;
        }
        return null;
    }

    @Override
    @Transactional
    public List<ExamQuestionDTO> saveExam(PublishExamDTO dto) {
        // 1.创建或更新考试
        Exam exam;
        LocalDateTime preservedCreateTime = null;
        if (dto.getExamId() != null) {
            exam = examRepository.findById(dto.getExamId())
                    .orElseThrow(() -> new RuntimeException("考试不存在"));
            if (exam.getStartTime() != null && exam.getEndTime() != null) {
                throw new RuntimeException("已发布的考试不能修改题目，未开始的考试仅可在课程页修改时间");
            }
            if (dto.getTeacherId() != null && exam.getTeacherId() != null
                    && !Objects.equals(exam.getTeacherId(), dto.getTeacherId())) {
                throw new RuntimeException("无权编辑该考试");
            }
            preservedCreateTime = exam.getCreateTime();
        } else {
            exam = new Exam();
        }

        exam.setTitle(dto.getTitle());
        exam.setTotalScore(dto.getTotalScore());
        exam.setTeacherId(dto.getTeacherId());
        exam.setCourseId(dto.getCourseId());
        if (preservedCreateTime != null) {
            exam.setCreateTime(preservedCreateTime);
        } else {
            exam.setCreateTime(LocalDateTime.now());
        }
        exam = examRepository.save(exam);
        dto.setExamId(exam.getId());

        // 2.删除旧考试题目（如果更新）
        examQuestionRepository.deleteByExamId(exam.getId());

        // 3.保存新的考试题目并转换为 DTO 返回
        List<ExamQuestionDTO> questionDTOList = new ArrayList<>();
        for (ExamQuestion eqDto : dto.getQuestions()) {
            ExamQuestion eq = new ExamQuestion();
            eq.setExam(exam);
            eq.setQuestion(
                questionRepository.findById(eqDto.getQuestion().getId())
                    .orElseThrow(() -> new RuntimeException("题目不存在"))
            );
            eq.setScore(eqDto.getScore());
            eq.setOrderIndex(eqDto.getOrderIndex());
            examQuestionRepository.save(eq);

            // 构造返回 DTO
            ExamQuestionDTO returnDto = new ExamQuestionDTO();
            returnDto.setQuestionId(eq.getQuestion().getId());
            returnDto.setScore(eq.getScore());
            returnDto.setOrderIndex(eq.getOrderIndex());
            questionDTOList.add(returnDto);
        }

        return questionDTOList;
    }

    @Override
    @Transactional
    public void deleteExam(Long examId) {
        // 1. 删除提交详情（子表必须先删）
        examSubmissionDetailRepository.deleteBySubmissionExamId(examId);
        // 2. 删除提交记录
        examSubmissionRepository.deleteByExamId(examId);
        // 3. 删除考试-班级绑定
        examClassRepository.deleteByExamId(examId);
        // 4. 删除考试-题目关联
        examQuestionRepository.deleteByExamId(examId);
        // 5. 删除考试
        examRepository.deleteById(examId);
    }

    @Override
    @Transactional
    public void publishExam(PublishExamDTO dto) {
        Exam exam = examRepository.findById(dto.getExamId())
                        .orElseThrow(() -> new RuntimeException("考试不存在"));

        if (exam.getStartTime() != null || exam.getEndTime() != null) {
            throw new RuntimeException("考试已发布，请使用「修改时间」调整未开始考试");
        }

        if (dto.getClassIds() == null || dto.getClassIds().isEmpty()) {
            throw new RuntimeException("请至少选择一个班级");
        }

        exam.setStartTime(parseExamDateTime(dto.getStartTime()));
        exam.setEndTime(parseExamDateTime(dto.getEndTime()));
        if (!exam.getEndTime().isAfter(exam.getStartTime())) {
            throw new RuntimeException("结束时间必须晚于开始时间");
        }
        examRepository.save(exam);

        examClassRepository.deleteByExamId(exam.getId());

        for (Long classId : dto.getClassIds()) {
            ExamClass ec = new ExamClass();
            ec.setExam(exam);
            ec.setCourseClass(courseClassRepository.findById(classId)
                                .orElseThrow(() -> new RuntimeException("班级不存在")));
            examClassRepository.save(ec);
        }
    }

    @Override
    @Transactional
    public void updateExamSchedule(PublishExamDTO dto) {
        Exam exam = examRepository.findById(dto.getExamId())
                .orElseThrow(() -> new RuntimeException("考试不存在"));

        if (exam.getStartTime() == null || exam.getEndTime() == null) {
            throw new RuntimeException("考试未发布，请使用「发布」功能");
        }

        LocalDateTime now = LocalDateTime.now();
        if (!now.isBefore(exam.getStartTime())) {
            throw new RuntimeException("考试已开始或已结束，不能修改时间");
        }

        if (dto.getClassIds() == null || dto.getClassIds().isEmpty()) {
            throw new RuntimeException("请至少选择一个班级");
        }

        exam.setStartTime(parseExamDateTime(dto.getStartTime()));
        exam.setEndTime(parseExamDateTime(dto.getEndTime()));
        if (!exam.getEndTime().isAfter(exam.getStartTime())) {
            throw new RuntimeException("结束时间必须晚于开始时间");
        }
        examRepository.save(exam);

        examClassRepository.deleteByExamId(exam.getId());
        for (Long classId : dto.getClassIds()) {
            ExamClass ec = new ExamClass();
            ec.setExam(exam);
            ec.setCourseClass(courseClassRepository.findById(classId)
                    .orElseThrow(() -> new RuntimeException("班级不存在")));
            examClassRepository.save(ec);
        }
    }

    @Override
    public Map<Long, String> getExamClassNamesByCourseId(Long courseId) {
        List<Exam> examList = examRepository.findByCourseId(courseId);
        Map<Long, String> map = new HashMap<>();
        for (Exam ex : examList) {
            List<ExamClass> classList = examClassRepository.findByExamId(ex.getId());
            String names = classList.stream()
                    .map(ec -> ec.getCourseClass() != null ? ec.getCourseClass().getClassName() : null)
                    .filter(name -> name != null && !name.isEmpty())
                    .collect(Collectors.joining(", "));
            map.put(ex.getId(), names);
        }
        return map;
    }

    @Override
    public ExamTeacherEditDTO getExamForTeacherEdit(Long examId, Long teacherId) {
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new RuntimeException("考试不存在"));
        if (teacherId != null && exam.getTeacherId() != null
                && !Objects.equals(exam.getTeacherId(), teacherId)) {
            throw new RuntimeException("无权查看该考试");
        }
        if (exam.getStartTime() != null && exam.getEndTime() != null) {
            throw new RuntimeException("已发布的考试不能在此编辑题目");
        }

        List<ExamQuestion> eqList = examQuestionRepository.findByExamIdWithQuestionAndOptions(examId);
        List<ExamTeacherEditDTO.QuestionRow> rows = new ArrayList<>();
        for (ExamQuestion eq : eqList) {
            Question q = eq.getQuestion();
            ExamTeacherEditDTO.QuestionRow row = new ExamTeacherEditDTO.QuestionRow();
            row.setQuestionId(q.getId());
            row.setType(q.getType() != null ? q.getType().name() : null);
            row.setContent(q.getContent());
            row.setCorrectAnswer(q.getCorrectAnswer());
            row.setScore(eq.getScore());
            row.setOrderIndex(eq.getOrderIndex());
            if (q.getOptions() != null && !q.getOptions().isEmpty()) {
                row.setOptionContents(q.getOptions().stream()
                        .sorted(Comparator.comparing(Option::getLabel))
                        .map(Option::getContent)
                        .collect(Collectors.toList()));
            } else {
                row.setOptionContents(Collections.emptyList());
            }
            rows.add(row);
        }

        ExamTeacherEditDTO out = new ExamTeacherEditDTO();
        out.setExamId(exam.getId());
        out.setTitle(exam.getTitle());
        out.setTotalScore(exam.getTotalScore());
        out.setCourseId(exam.getCourseId());
        out.setQuestions(rows);
        return out;
    }

    @Override
    public List<Long> getClassIdsByExamId(Long examId) {
        return examClassRepository.findByExamId(examId).stream()
                .map(ec -> ec.getCourseClass().getId())
                .collect(Collectors.toList());
    }

    @Override
    public List<ExamDTO> listStudentExamsByCourse(Long courseId, String studentAccount) {
        List<Long> classIds = classStudentService.getClassIdsByStudentAccount(studentAccount);
        if (classIds.isEmpty()) return List.of();

        List<Exam> exams = examRepository.findPublishedByCourseAndClasses(courseId, classIds);
        if (exams.isEmpty()) return List.of();

        List<Long> submittedIds = examSubmissionRepository.findSubmittedExamIdsByStudentAccount(studentAccount);
        Set<Long> submittedSet = new HashSet<>(submittedIds);
        LocalDateTime now = LocalDateTime.now();

        return exams.stream().map(e -> {
            ExamDTO dto = new ExamDTO();
            dto.setId(e.getId());
            dto.setTitle(e.getTitle());
            dto.setStartTime(e.getStartTime());
            dto.setEndTime(e.getEndTime());
            dto.setSubmitted(submittedSet.contains(e.getId()));
            if (now.isBefore(e.getStartTime())) dto.setStatus("未开始");
            else if (now.isAfter(e.getEndTime())) dto.setStatus("已结束");
            else dto.setStatus("进行中");
            return dto;
        }).collect(Collectors.toList());
    }

    @Override
    public ExamDetailResponseDTO getExamDetailForStudent(Long examId, String studentAccount) {
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new RuntimeException("考试不存在"));
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(exam.getStartTime())) throw new RuntimeException("考试未开始");

        // 查询考试题目（与作业类似）
        List<ExamQuestion> eqList = examQuestionRepository.findByExamIdWithQuestionAndOptions(examId);
        List<ExamQuestionDetailDTO> questions = eqList.stream().map(eq -> {
            Question q = eq.getQuestion();
            QuestionDTO qDto = new QuestionDTO();
            // 复制基本属性
            qDto.setId(q.getId());
            qDto.setContent(q.getContent());
            qDto.setType(q.getType());
            qDto.setCorrectAnswer(q.getCorrectAnswer());
            qDto.setCreatorId(q.getCreatorId());
            qDto.setSource(q.getSource());

            // 处理选项（选择题）
            if (q.getOptions() != null && !q.getOptions().isEmpty()) {
                List<String> optionContents = q.getOptions().stream()
                        .sorted(Comparator.comparing(Option::getLabel))
                        .map(Option::getContent)
                        .collect(Collectors.toList());
                qDto.setOptionContents(optionContents);
            } else {
                qDto.setOptionContents(Collections.emptyList());
            }

            ExamQuestionDetailDTO dto = new ExamQuestionDetailDTO();
            dto.setQuestion(qDto);
            dto.setScore(eq.getScore());
            dto.setOrderIndex(eq.getOrderIndex());
            return dto;
        }).collect(Collectors.toList());
        ExamDetailResponseDTO response = new ExamDetailResponseDTO();
        response.setId(exam.getId());
        response.setTitle(exam.getTitle());
        response.setStartTime(exam.getStartTime());
        response.setEndTime(exam.getEndTime());
        response.setQuestions(questions);

        Optional<ExamSubmission> subOpt = examSubmissionRepository.findByExamIdAndStudentAccount(examId, studentAccount);
        if (subOpt.isPresent()) {
            ExamSubmission sub = subOpt.get();
            response.setSubmitted(true);
            response.setGraded(sub.getGraded());
            response.setScore(sub.getScore());
            // 查询答案详情
            List<ExamSubmissionDetail> details = examSubmissionDetailRepository.findBySubmissionId(sub.getId());
            List<AnswerDTO> myAnswers = details.stream().map(d -> {
                AnswerDTO ans = new AnswerDTO();
                ans.setQuestionId(d.getQuestion().getId());
                ans.setAnswer(d.getAnswer());
                return ans;
            }).collect(Collectors.toList());
            response.setMyAnswers(myAnswers);
        } else {
            response.setSubmitted(false);
        }
        return response;
    }

    @Transactional
    @Override
    public void submitExam(ExamSubmitDTO dto, String studentAccount) {
        Exam exam = examRepository.findById(dto.getExamId())
                .orElseThrow(() -> new RuntimeException("考试不存在"));
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(exam.getStartTime())) throw new RuntimeException("考试未开始");
        // 允许结束后 2 分钟内的提交，防止客户端与服务器时间差导致自动交卷被拒
        if (now.isAfter(exam.getEndTime().plusMinutes(2))) throw new RuntimeException("考试已结束");
        if (examSubmissionRepository.existsByExamIdAndStudentAccount(dto.getExamId(), studentAccount)) {
            throw new RuntimeException("您已经提交过该考试");
        }

        ExamSubmission submission = new ExamSubmission();
        submission.setExam(exam);
        submission.setStudentAccount(studentAccount);
        submission = examSubmissionRepository.save(submission);

        for (AnswerDTO ansDto : dto.getAnswers()) {
            Question question = questionRepository.findById(ansDto.getQuestionId()).orElseThrow(() -> new RuntimeException("题目不存在"));
            ExamSubmissionDetail detail = new ExamSubmissionDetail();
            detail.setSubmission(submission);
            detail.setQuestion(question);
            detail.setAnswer(ansDto.getAnswer());
            examSubmissionDetailRepository.save(detail);
        }
    }

    @Override
    public Map<String, Object> getExamSubmissionStatus(Long examId) {
        // 1. 获取考试关联的所有班级
        List<ExamClass> examClasses = examClassRepository.findByExamId(examId);
        Set<Long> classIds = examClasses.stream()
                .map(ec -> ec.getCourseClass().getId())
                .collect(Collectors.toSet());

        // 2. 获取所有应参加考试的学生账号
        Set<String> allStudents = new HashSet<>();
        for (Long classId : classIds) {
            List<Long> singleClassId = new ArrayList<>();
            singleClassId.add(classId);
            List<String> students = classStudentService.getStudentAccountsByClassIds(singleClassId);
            allStudents.addAll(students);
        }

        // 3. 获取已提交考试的学生账号
        List<String> submittedStudentAccounts = examSubmissionRepository.findSubmittedStudentAccountsByExamId(examId);
        Set<String> submittedSet = new HashSet<>(submittedStudentAccounts);

        // 4. 计算未提交的学生
        Set<String> unSubmittedStudentAccounts = new HashSet<>(allStudents);
        unSubmittedStudentAccounts.removeAll(submittedSet);

        // 5. 构建包含姓名的学生列表
        List<Map<String, String>> submittedStudents = new ArrayList<>();
        for (String account : submittedStudentAccounts) {
            Map<String, String> studentInfo = new HashMap<>();
            studentInfo.put("account", account);
            User student = userRepository.findByAccount(account);
            studentInfo.put("name", student != null && student.getName() != null ? student.getName() : account);
            submittedStudents.add(studentInfo);
        }
        
        List<Map<String, String>> unSubmittedStudents = new ArrayList<>();
        for (String account : unSubmittedStudentAccounts) {
            Map<String, String> studentInfo = new HashMap<>();
            studentInfo.put("account", account);
            User student = userRepository.findByAccount(account);
            studentInfo.put("name", student != null && student.getName() != null ? student.getName() : account);
            unSubmittedStudents.add(studentInfo);
        }

        // 6. 构建结果
        Map<String, Object> result = new HashMap<>();
        result.put("total", allStudents.size());
        result.put("submitted", submittedStudentAccounts.size());
        result.put("unSubmitted", unSubmittedStudentAccounts.size());
        result.put("submittedStudents", submittedStudents);
        result.put("unSubmittedStudents", unSubmittedStudents);

        return result;
    }

    @Override
    public List<Map<String, Object>> getExamSubmissions(Long examId) {
        // 1. 获取考试的所有提交记录
        List<ExamSubmission> submissions = examSubmissionRepository.findByExamId(examId);

        // 2. 构建结果
        List<Map<String, Object>> result = new ArrayList<>();
        for (ExamSubmission submission : submissions) {
            Map<String, Object> item = new HashMap<>();
            
            // 构建提交信息对象
            Map<String, Object> submissionMap = new HashMap<>();
            submissionMap.put("id", submission.getId());
            submissionMap.put("studentAccount", submission.getStudentAccount());
            submissionMap.put("submitTime", submission.getSubmitTime());
            submissionMap.put("graded", submission.getGraded());
            submissionMap.put("score", submission.getScore());
            
            item.put("submission", submissionMap);
            
            // 获取学生姓名
            String studentAccount = submission.getStudentAccount();
            User student = userRepository.findByAccount(studentAccount);
            String studentName = studentAccount;
            if (student != null && student.getName() != null && !student.getName().isEmpty()) {
                studentName = student.getName();
            }
            item.put("studentName", studentName);
            
            result.add(item);
        }

        return result;
    }

    @Override
    public Map<String, Object> getExamSubmissionById(Long submissionId) {
        // 1. 获取提交记录
        ExamSubmission submission = examSubmissionRepository.findById(submissionId)
                .orElseThrow(() -> new RuntimeException("提交记录不存在"));

        // 2. 获取提交详情
        List<ExamSubmissionDetail> submissionDetails = examSubmissionDetailRepository.findBySubmissionId(submissionId);
        
        // 3. 获取考试题目信息（包含分数）
        Long examId = submission.getExam().getId();
        List<ExamQuestion> examQuestions = examQuestionRepository.findByExamId(examId);
        
        // 构建题目ID到分数的映射
        Map<Long, Double> questionScoreMap = new HashMap<>();
        for (ExamQuestion eq : examQuestions) {
            questionScoreMap.put(eq.getQuestion().getId(), eq.getScore());
        }

        // 4. 构建结果
        Map<String, Object> result = new HashMap<>();
        
        // 构建提交信息对象，避免循环引用
        Map<String, Object> submissionInfo = new HashMap<>();
        submissionInfo.put("id", submission.getId());
        submissionInfo.put("studentAccount", submission.getStudentAccount());
        submissionInfo.put("submitTime", submission.getSubmitTime());
        submissionInfo.put("graded", submission.getGraded());
        submissionInfo.put("score", submission.getScore());
        result.put("submission", submissionInfo);
        
        // 构建提交详情列表
        List<Map<String, Object>> detailsList = new ArrayList<>();
        for (ExamSubmissionDetail detail : submissionDetails) {
            Map<String, Object> detailInfo = new HashMap<>();
            detailInfo.put("id", detail.getId());
            detailInfo.put("answer", detail.getAnswer());
            detailInfo.put("correct", detail.getCorrect());
            detailInfo.put("score", detail.getScore());
            
            // 添加题目分数
            Long questionId = detail.getQuestion().getId();
            Double questionScore = questionScoreMap.get(questionId);
            detailInfo.put("questionScore", questionScore != null ? questionScore : 0.0);
            
            // 添加题目信息
            Map<String, Object> questionInfo = new HashMap<>();
            questionInfo.put("id", detail.getQuestion().getId());
            questionInfo.put("content", detail.getQuestion().getContent());
            questionInfo.put("type", detail.getQuestion().getType() != null ? detail.getQuestion().getType().name() : null);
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
            
            detailsList.add(detailInfo);
        }
        result.put("details", detailsList);

        return result;
    }

    @Override
    @Transactional
    public void gradeExam(Long submissionId, Map<Long, Double> scores, Double totalScore) {
        // 1. 获取提交记录
        ExamSubmission submission = examSubmissionRepository.findById(submissionId)
                .orElseThrow(() -> new RuntimeException("提交记录不存在"));

        // 2. 更新提交记录
        submission.setScore(totalScore);
        submission.setGraded(true);
        examSubmissionRepository.save(submission);

        // 3. 更新提交详情
        List<ExamSubmissionDetail> submissionDetails = examSubmissionDetailRepository.findBySubmissionId(submissionId);
        for (ExamSubmissionDetail detail : submissionDetails) {
            Long questionId = detail.getQuestion().getId();
            Double score = scores.get(questionId);
            // 只有当 score 不为 null 时才更新 correct 和 score 字段
            if (score != null) {
                detail.setCorrect(score > 0);
                detail.setScore(score);
                examSubmissionDetailRepository.save(detail);
            }
        }
    }

    @Override
    public Map<Integer, Map<String, Object>> getExamStatistics(Long examId) {
        // 1. 获取考试的所有提交记录
        List<ExamSubmission> submissions = examSubmissionRepository.findByExamId(examId);

        // 2. 获取考试的所有题目
        Exam exam = examRepository.findById(examId).orElse(null);
        if (exam == null) {
            return new HashMap<>();
        }

        // 3. 构建题目ID到题目的映射，同时构建题目ID到作业顺序的映射
        Map<Long, Question> questionMap = new HashMap<>();
        Map<Long, Integer> questionOrderMap = new HashMap<>();
        List<ExamQuestion> examQuestions = examQuestionRepository.findByExamId(examId);
        for (ExamQuestion examQuestion : examQuestions) {
            Question question = examQuestion.getQuestion();
            questionMap.put(question.getId(), question);
            questionOrderMap.put(question.getId(), examQuestion.getOrderIndex());
        }

        // 4. 统计每道题的错误人数和选择题每个选项的选择人数
        Map<Integer, Map<String, Object>> statistics = new HashMap<>();

        // 初始化统计数据
        for (Long questionId : questionMap.keySet()) {
            Question question = questionMap.get(questionId);
            Integer orderIndex = questionOrderMap.get(questionId);
            Map<String, Object> questionStats = new HashMap<>();
            questionStats.put("errorCount", 0);
            questionStats.put("content", question.getContent());
            questionStats.put("type", question.getType().name());
            questionStats.put("correctAnswer", question.getCorrectAnswer());
            
            // 添加选项信息（如果是选择题）
            if (question.getType() == org.example.study_online.entity.QuestionType.SINGLE || question.getType() == org.example.study_online.entity.QuestionType.MULTI) {
                List<Option> options = optionRepository.findByQuestionId(questionId);
                List<String> optionContents = new ArrayList<>();
                Map<String, Integer> optionCounts = new HashMap<>();
                for (Option option : options) {
                    optionContents.add(option.getContent());
                    // 为每个选项初始化计数为 0
                    optionCounts.put(String.valueOf((char)('A' + options.indexOf(option))), 0);
                }
                questionStats.put("optionContents", optionContents);
                questionStats.put("optionCounts", optionCounts);
            }
            
            statistics.put(orderIndex, questionStats);
        }

        // 遍历所有提交记录
        for (ExamSubmission submission : submissions) {
            // 获取提交详情
            List<ExamSubmissionDetail> submissionDetails = examSubmissionDetailRepository.findBySubmissionId(submission.getId());

            // 遍历每个提交详情
            for (ExamSubmissionDetail detail : submissionDetails) {
                Long questionId = detail.getQuestion().getId();
                String studentAnswer = detail.getAnswer();
                Question question = questionMap.get(questionId);
                Integer orderIndex = questionOrderMap.get(questionId);

                if (question != null && orderIndex != null) {
                    Map<String, Object> questionStats = statistics.get(orderIndex);

                    // 检查答案是否正确
                    boolean isCorrect = false;
                    if (question.getType() == org.example.study_online.entity.QuestionType.SINGLE || question.getType() == org.example.study_online.entity.QuestionType.MULTI) {
                        // 选择题比较
                        List<String> studentOptions = extractOptionsWithContent(studentAnswer, question);
                        List<String> correctOptions = extractOptions(question.getCorrectAnswer());
                        // 排序后比较，确保顺序不影响结果
                        Collections.sort(studentOptions);
                        Collections.sort(correctOptions);
                        isCorrect = studentOptions.equals(correctOptions);
                    } else if (question.getType() == org.example.study_online.entity.QuestionType.TRUE_FALSE) {
                        // 判断题比较
                        String normalizedStudentAnswer = studentAnswer.trim().toLowerCase();
                        String normalizedCorrectAnswer = question.getCorrectAnswer().trim().toLowerCase();
                        isCorrect = normalizedStudentAnswer.equals(normalizedCorrectAnswer) ||
                                   normalizedStudentAnswer.equals(normalizedCorrectAnswer.equals("true") ? "正确" : "错误") ||
                                   (normalizedStudentAnswer.equals("正确") && normalizedCorrectAnswer.equals("true")) ||
                                   (normalizedStudentAnswer.equals("错误") && normalizedCorrectAnswer.equals("false"));
                    } else if (question.getType() == org.example.study_online.entity.QuestionType.FILL) {
                        // 填空题比较
                        // 直接比较学生答案和正确答案
                        // 实际应用中可能需要更复杂的判断逻辑
                        isCorrect = studentAnswer.trim().equals(question.getCorrectAnswer().trim());
                    } else if (question.getType() == org.example.study_online.entity.QuestionType.SUBJECTIVE) {
                        // 主观题比较
                        // 使用 correct 字段判断是否正确
                        // 如果 correct 字段为 null（例如旧数据），但作业已经被批阅，则认为是正确的
                        // 否则认为是错误
                        isCorrect = (detail.getCorrect() != null && detail.getCorrect()) || 
                                   (detail.getCorrect() == null && submission.getGraded() != null && submission.getGraded());
                    }

                    // 更新错误人数
                    if (!isCorrect) {
                        int errorCount = (int) questionStats.get("errorCount");
                        questionStats.put("errorCount", errorCount + 1);
                    }

                    // 统计选择题每个选项的选择人数
                    if (question.getType() == org.example.study_online.entity.QuestionType.SINGLE || question.getType() == org.example.study_online.entity.QuestionType.MULTI) {
                        Map<String, Integer> optionCounts = (Map<String, Integer>) questionStats.get("optionCounts");
                        List<String> studentOptions = extractOptionsWithContent(studentAnswer, question);
                        for (String option : studentOptions) {
                            optionCounts.put(option, optionCounts.getOrDefault(option, 0) + 1);
                        }
                    }
                }
            }
        }

        return statistics;
    }

    // 提取选项字母（从不同格式的答案中）
    private List<String> extractOptions(String answer) {
        // 确保 answer 是字符串
        if (answer == null || answer.isEmpty()) {
            return new ArrayList<>();
        }

        // 提取所有大写字母（A-Z）
        List<String> letters = new ArrayList<>();
        for (char c : answer.toUpperCase().toCharArray()) {
            if (c >= 'A' && c <= 'Z') {
                letters.add(String.valueOf(c));
            }
        }

        // 如果没有提取到字母，可能是选项内容，返回空列表
        // 这种情况需要在调用方特殊处理
        if (letters.isEmpty()) {
            return new ArrayList<>();
        }

        // 去重但保持顺序
        List<String> uniqueLetters = new ArrayList<>();
        for (String letter : letters) {
            if (!uniqueLetters.contains(letter)) {
                uniqueLetters.add(letter);
            }
        }

        return uniqueLetters;
    }

    // 从学生答案中提取选项字母（考虑选项内容的情况）
    private List<String> extractOptionsWithContent(String answer, Question question) {
        // 关键修复：首先检查学生答案是否是完整的选项内容
        if (question.getType() == org.example.study_online.entity.QuestionType.SINGLE || question.getType() == org.example.study_online.entity.QuestionType.MULTI) {
            List<Option> options = optionRepository.findByQuestionId(question.getId());
            
            // 检查答案是否完整匹配某个选项内容
            for (Option option : options) {
                if (answer.trim().equals(option.getContent())) {
                    // 完整匹配，直接返回对应的选项字母
                    String optionLetter = String.valueOf((char)('A' + options.indexOf(option)));
                    List<String> result = new ArrayList<>();
                    result.add(optionLetter);
                    return result;
                }
            }
        }
        
        // 如果不是完整的选项内容，再尝试提取选项字母
        List<String> letters = extractOptions(answer);
        if (!letters.isEmpty()) {
            return letters;
        }

        // 如果没有提取到字母，可能是选项内容，尝试从选项内容中匹配
        if (question.getType() == org.example.study_online.entity.QuestionType.SINGLE || question.getType() == org.example.study_online.entity.QuestionType.MULTI) {
            List<Option> options = optionRepository.findByQuestionId(question.getId());
            List<String> studentOptions = new ArrayList<>();

            // 遍历所有选项，检查学生答案是否包含选项内容
            for (Option option : options) {
                if (answer.contains(option.getContent())) {
                    // 获取选项对应的字母（A, B, C, ...）
                    String optionLetter = String.valueOf((char)('A' + options.indexOf(option)));
                    studentOptions.add(optionLetter);
                }
            }

            return studentOptions;
        }

        return new ArrayList<>();
    }
}