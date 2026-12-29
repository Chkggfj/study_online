package org.example.study_online.service.imp;

import org.example.study_online.DTO.AnswerDTO;
import org.example.study_online.DTO.HomeworkDTO;
import org.example.study_online.DTO.HomeworkDetailResponseDTO;
import org.example.study_online.DTO.HomeworkQuestionDTO;
import org.example.study_online.DTO.HomeworkQuestionDetailDTO;
import org.example.study_online.DTO.PublishHomeworkDTO;
import org.example.study_online.DTO.QuestionDTO;
import org.example.study_online.entity.Homework;
import org.example.study_online.entity.HomeworkClass;
import org.example.study_online.entity.HomeworkQuestion;
import org.example.study_online.entity.HomeworkSubmission;
import org.example.study_online.entity.HomeworkSubmissionDetail;
import org.example.study_online.entity.Option;
import org.example.study_online.entity.QuestionType;
import org.example.study_online.entity.User;
import org.example.study_online.repository.CourseClassRepository;
import org.example.study_online.repository.HomeworkClassRepository;
import org.example.study_online.repository.HomeworkQuestionRepository;
import org.example.study_online.repository.HomeworkRepository;
import org.example.study_online.repository.HomeworkSubmissionDetailRepository;
import org.example.study_online.repository.HomeworkSubmissionRepository;
import org.example.study_online.repository.OptionRepository;
import org.example.study_online.repository.QuestionRepository;
import org.example.study_online.service.ClassStudentService;
import org.example.study_online.service.HomeworkService;
import org.springframework.stereotype.Service;
import org.example.study_online.entity.Question;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Service
public class HomeworkServiceImp implements HomeworkService {

    private final QuestionRepository questionRepository;

    private final HomeworkRepository homeworkRepository;

    private final HomeworkClassRepository homeworkClassRepository;

    private final HomeworkQuestionRepository homeworkQuestionRepository;

    private final CourseClassRepository courseClassRepository;

    private final ClassStudentService classStudentService;

    private final HomeworkSubmissionRepository homeworkSubmissionRepository;

    private final HomeworkSubmissionDetailRepository homeworkSubmissionDetailRepository;

    private final OptionRepository optionRepository;

    private final HomeworkSubmissionRepository submissionRepository;

    private final HomeworkSubmissionDetailRepository submissionDetailRepository;

    @Override
    public List<Homework> getHomeworkByTeacherId(Long teacherId) {
        return homeworkRepository.findByTeacherId(teacherId);
    }

    @Override
    public List<Homework> getHomeworkByCourseId(Long courseId) {
        return homeworkRepository.findByCourseId(courseId);
    }

     @Override
    public List<HomeworkDTO> listStudentHomework(User student) {
        // 1. 获取学生所在班级ID列表
        List<Long> classIds = classStudentService.getClassIdsByStudentAccount(student.getAccount());
        if (classIds == null || classIds.isEmpty()) {
            return List.of();
        }

        // 2. 通过班级ID查询作业ID（去重）
        List<Long> homeworkIds = classIds.stream()
                .flatMap(classId -> homeworkClassRepository.findByCourseClassId(classId).stream())
                .map(hc -> hc.getHomework().getId())
                .distinct()
                .toList();

        if (homeworkIds.isEmpty()) {
            return List.of();
        }

         // 3. 查询作业实体，并过滤出已发布的作业
        List<Homework> homeworkList = homeworkRepository.findAllById(homeworkIds).stream()
                .filter(hw -> hw.getStatus() == Homework.HomeworkStatus.PUBLISHED)
                .toList();

        // 4. 查询该学生已提交的作业ID集合
        List<Long> submittedIds = submissionRepository.findSubmittedHomeworkIdsByStudentAccount(student.getAccount());
        Set<Long> submittedSet = new HashSet<>(submittedIds);

        // 5. 转换为 HomeworkDTO 并返回
        return homeworkList.stream().map(hw -> {
            HomeworkDTO dto = new HomeworkDTO();
            dto.setId(hw.getId());
            dto.setTitle(hw.getTitle());
            dto.setDeadline(hw.getDeadline() != null ? hw.getDeadline().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")) : null);
            dto.setStatus(hw.getStatus().name());
            dto.setSubmitted(submittedSet.contains(hw.getId()));
            return dto;
        }).collect(Collectors.toList());
    }


    @Override
    public Homework getHomeworkById(Long homeworkId) {
        Optional<Homework> optional = homeworkRepository.findById(homeworkId);
        return optional.orElse(null); // 简单处理（毕设够用）
    }

    @Override
    public Map<Long, String> getHomeworkClassNamesByCourseId(Long courseId) {
        List<Homework> homeworkList = getHomeworkByCourseId(courseId);
        Map<Long, String> map = new HashMap<>();
        for (Homework hw : homeworkList) {
            List<HomeworkClass> classList = homeworkClassRepository.findByHomeworkId(hw.getId());
            String names = classList.stream()
                    .map(hc -> hc.getCourseClass().getClassName())
                    .filter(name -> name != null && !name.isEmpty())
                    .collect(Collectors.joining(", "));
            map.put(hw.getId(), names);
        }
        return map;
    }
    
    @Override
    @Transactional
    public List<HomeworkQuestionDTO> saveHomework(PublishHomeworkDTO dto) {
        // 1.创建或更新作业
        Homework hw;
        if (dto.getHomeworkId() != null) {
            hw = homeworkRepository.findById(dto.getHomeworkId())
                    .orElseThrow(() -> new RuntimeException("作业不存在"));
        } else {
            hw = new Homework();
        }

        hw.setTitle(dto.getTitle());
        hw.setDescription(dto.getDescription());
        hw.setTeacherId(dto.getTeacherId());
        hw.setCourseId(dto.getCourseId());
        hw.setStatus(Homework.HomeworkStatus.DRAFT);
        hw = homeworkRepository.save(hw);
        dto.setHomeworkId(hw.getId());

        // 2.删除旧作业题目（如果更新）
        homeworkQuestionRepository.deleteByHomeworkId(hw.getId());

        // 3.保存新的作业题目并转换为 DTO 返回
        List<HomeworkQuestionDTO> questionDTOList = new ArrayList<>();
        for (HomeworkQuestion hqDto : dto.getQuestions()) {
            HomeworkQuestion hq = new HomeworkQuestion();
            hq.setHomework(hw);
            hq.setQuestion(
                questionRepository.findById(hqDto.getQuestion().getId())
                    .orElseThrow(() -> new RuntimeException("题目不存在"))
            );
            hq.setScore(hqDto.getScore());
            hq.setOrderIndex(hqDto.getOrderIndex());
            homeworkQuestionRepository.save(hq);

            // 构造返回 DTO
            HomeworkQuestionDTO returnDto = new HomeworkQuestionDTO();
            returnDto.setQuestionId(hq.getQuestion().getId());
            returnDto.setScore(hq.getScore());
            returnDto.setOrderIndex(hq.getOrderIndex());
            questionDTOList.add(returnDto);
        }

        return questionDTOList;
    }
   
    @Override
    @Transactional
    public void deleteHomework(Long homeworkId) {
        // 1. 删除提交详情（子表必须先删）
        homeworkSubmissionDetailRepository.deleteBySubmissionHomeworkId(homeworkId);
        // 2. 删除提交记录
        homeworkSubmissionRepository.deleteByHomeworkId(homeworkId);
        // 3. 删除作业-班级绑定
        homeworkClassRepository.deleteByHomeworkId(homeworkId);
        // 4. 解除题目与作业的关联
        homeworkQuestionRepository.deleteByHomeworkId(homeworkId);
        // 5. 删除作业
        homeworkRepository.deleteById(homeworkId);
    }

    @Override
    @Transactional
    public void publishHomework(PublishHomeworkDTO dto) {
        // 1. 查询作业
        Homework hw = homeworkRepository.findById(dto.getHomeworkId())
                        .orElseThrow(() -> new RuntimeException("作业不存在"));

        // 2. 设置状态、发布时间、截止时间
        hw.setStatus(Homework.HomeworkStatus.PUBLISHED);
        hw.setPublishTime(LocalDateTime.now());
        hw.setDeadline(LocalDateTime.parse(dto.getDeadline()));
        homeworkRepository.save(hw);

        // 3. 保存作业-班级关系
        // 先删除旧关系（如果更新）
        homeworkClassRepository.deleteByHomeworkId(hw.getId());

        for (Long classId : dto.getClassIds()) {
            HomeworkClass hc = new HomeworkClass();
            hc.setHomework(hw);
            hc.setCourseClass(courseClassRepository.findById(classId)
                                .orElseThrow(() -> new RuntimeException("班级不存在")));
            homeworkClassRepository.save(hc);
        }
    }

    @Override
    public List<HomeworkDTO> listStudentHomeworksByCourse(Long courseId, String studentAccount) {
        // 获取学生班级ID
        List<Long> classIds = classStudentService.getClassIdsByStudentAccount(studentAccount);
        if (classIds.isEmpty()) return List.of();

        // 查询该课程下、学生所在班级的、已发布的作业
        List<Homework> homeworkList = homeworkRepository.findPublishedByCourseAndClasses(courseId, classIds);
        if (homeworkList.isEmpty()) return List.of();

        // 查询学生已提交的作业ID集合
        List<Long> submittedIds = submissionRepository.findSubmittedHomeworkIdsByStudentAccount(studentAccount);
        Set<Long> submittedSet = new HashSet<>(submittedIds);

        // 转换为 DTO
        return homeworkList.stream().map(hw -> {
            HomeworkDTO dto = new HomeworkDTO();
            dto.setId(hw.getId());
            dto.setTitle(hw.getTitle());
            dto.setDeadline(hw.getDeadline() != null ? hw.getDeadline().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")) : null);
            dto.setStatus(hw.getStatus().name());
            dto.setSubmitted(submittedSet.contains(hw.getId()));
            return dto;
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public HomeworkDetailResponseDTO getHomeworkDetailForTeacher(Long homeworkId) {
        // 1. 查询作业基本信息
        Homework homework = homeworkRepository.findById(homeworkId)
                .orElseThrow(() -> new RuntimeException("作业不存在"));

        // 2. 查询作业下的所有题目关联（已排序，并加载选项）
        List<HomeworkQuestion> hqList = homeworkQuestionRepository.findByHomeworkIdWithQuestionAndOptions(homeworkId);

        // 3. 组装 HomeworkQuestionDetailDTO 列表
        List<HomeworkQuestionDetailDTO> questionDetails = hqList.stream().map(hq -> {
            Question q = hq.getQuestion();
            QuestionDTO qDto = new QuestionDTO();
            qDto.setId(q.getId());
            qDto.setContent(q.getContent());
            qDto.setType(q.getType());
            qDto.setCorrectAnswer(q.getCorrectAnswer()); // 包含正确答案
            qDto.setCreatorId(q.getCreatorId());
            qDto.setSource(q.getSource());

            // 填充选项列表
            if (q.getOptions() != null && !q.getOptions().isEmpty()) {
                List<String> optionContents = q.getOptions().stream()
                        .sorted(Comparator.comparing(Option::getLabel))
                        .map(Option::getContent)
                        .collect(Collectors.toList());
                qDto.setOptionContents(optionContents);
            } else {
                qDto.setOptionContents(Collections.emptyList());
            }

            HomeworkQuestionDetailDTO detail = new HomeworkQuestionDetailDTO();
            detail.setQuestion(qDto);
            detail.setScore(hq.getScore());
            detail.setOrderIndex(hq.getOrderIndex());
            return detail;
        }).collect(Collectors.toList());

        // 4. 组装返回的 DTO
        HomeworkDetailResponseDTO response = new HomeworkDetailResponseDTO();
        response.setId(homework.getId());
        response.setTitle(homework.getTitle());
        response.setDeadline(homework.getDeadline() != null ? homework.getDeadline().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")) : null);
        response.setStatus(homework.getStatus() != null ? homework.getStatus().name() : "UNKNOWN");
        response.setQuestions(questionDetails);

        return response;
    }

    @Transactional(readOnly = true)
    @Override
    public HomeworkDetailResponseDTO getHomeworkDetailForStudent(Long homeworkId, String studentAccount) {
        // 1. 查询作业基本信息
        Homework homework = homeworkRepository.findById(homeworkId)
                .orElseThrow(() -> new RuntimeException("作业不存在"));

        // 2. 查询作业下的所有题目关联（已排序，并加载选项）
        List<HomeworkQuestion> hqList = homeworkQuestionRepository.findByHomeworkIdWithQuestionAndOptions(homeworkId);

        // 3. 组装 HomeworkQuestionDetailDTO 列表
        List<HomeworkQuestionDetailDTO> questionDetails = hqList.stream().map(hq -> {
            Question q = hq.getQuestion();
            QuestionDTO qDto = new QuestionDTO();
            qDto.setId(q.getId());
            qDto.setContent(q.getContent());
            qDto.setType(q.getType());
            qDto.setCorrectAnswer(q.getCorrectAnswer());
            qDto.setCreatorId(q.getCreatorId());
            qDto.setSource(q.getSource());

            // 填充选项列表
            if (q.getOptions() != null && !q.getOptions().isEmpty()) {
                List<String> optionContents = q.getOptions().stream()
                        .sorted(Comparator.comparing(Option::getLabel))
                        .map(Option::getContent)
                        .collect(Collectors.toList());
                qDto.setOptionContents(optionContents);
            } else {
                qDto.setOptionContents(Collections.emptyList());
            }

            HomeworkQuestionDetailDTO detail = new HomeworkQuestionDetailDTO();
            detail.setQuestion(qDto);
            detail.setScore(hq.getScore());
            detail.setOrderIndex(hq.getOrderIndex());
            return detail;
        }).collect(Collectors.toList());

        // 4. 组装返回的 DTO
        HomeworkDetailResponseDTO response = new HomeworkDetailResponseDTO();
        response.setId(homework.getId());
        response.setTitle(homework.getTitle());
        response.setDeadline(homework.getDeadline() != null ? homework.getDeadline().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")) : null);
        response.setStatus(homework.getStatus() != null ? homework.getStatus().name() : "UNKNOWN");
        response.setQuestions(questionDetails);

        // 5. 查询提交记录（包含答案详情）
        Optional<HomeworkSubmission> submissionOpt = submissionRepository.findByHomeworkIdAndStudentAccount(homeworkId, studentAccount);
        if (submissionOpt.isPresent()) {
            HomeworkSubmission sub = submissionOpt.get();
            response.setSubmitted(true);
            response.setGraded(sub.getGraded());
            response.setScore(sub.getScore());

            // 5.1 查询该提交的所有题目答案
            List<HomeworkSubmissionDetail> details = submissionDetailRepository.findBySubmissionId(sub.getId());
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

    @Override
    @Transactional
    public void submitHomework(Long homeworkId, String studentAccount, Map<String, String[]> parameterMap) {
        // 1. 检查作业是否存在且未截止
        Homework homework = homeworkRepository.findById(homeworkId).orElseThrow(() -> new RuntimeException("作业不存在"));
        if (homework.getDeadline() != null && LocalDateTime.now().isAfter(homework.getDeadline())) {
            throw new RuntimeException("作业已超过截止时间");
        }

        // 2. 检查学生是否已提交
        if (homeworkSubmissionRepository.findByHomeworkIdAndStudentAccount(homeworkId, studentAccount).isPresent()) {
            throw new RuntimeException("您已经提交过此作业");
        }

        // 3. 创建提交记录
        HomeworkSubmission submission = new HomeworkSubmission();
        submission.setHomework(homework);
        submission.setStudentAccount(studentAccount);
        submission.setSubmitTime(LocalDateTime.now());
        submission = homeworkSubmissionRepository.save(submission);

        // 4. 处理每个题目的答案
        List<HomeworkQuestion> homeworkQuestions = homeworkQuestionRepository.findByHomeworkId(homeworkId);
        for (HomeworkQuestion hq : homeworkQuestions) {
            String[] answers = parameterMap.get("answer_" + hq.getId());
            if (answers != null && answers.length > 0) {
                String answer = String.join(",", answers);

                HomeworkSubmissionDetail detail = new HomeworkSubmissionDetail();
                detail.setSubmission(submission);
                detail.setQuestion(hq.getQuestion());
                detail.setAnswer(answer);
                homeworkSubmissionDetailRepository.save(detail);
            }
        }
    }

    @Override
    public void updateHomeworkDeadline(Long homeworkId, String deadline) {
        Homework homework = homeworkRepository.findById(homeworkId)
                .orElseThrow(() -> new RuntimeException("作业不存在"));

        homework.setDeadline(LocalDateTime.parse(deadline));
        homeworkRepository.save(homework);
    }

    @Override
    public List<HomeworkQuestionDTO> updateHomework(PublishHomeworkDTO dto) {
        // 查找现有作业
        Homework homework = homeworkRepository.findById(dto.getHomeworkId())
                .orElseThrow(() -> new RuntimeException("作业不存在"));

        // 更新基本信息
        homework.setTitle(dto.getTitle());
        homework.setDescription(dto.getDescription());
        homeworkRepository.save(homework);

        // 删除现有题目关联
        homeworkQuestionRepository.deleteByHomeworkId(dto.getHomeworkId());

        // 批量保存新题目并关联到作业
        List<HomeworkQuestionDTO> savedQuestions = new ArrayList<>();
        for (int i = 0; i < dto.getQuestions().size(); i++) {
            HomeworkQuestion hqDto = dto.getQuestions().get(i);

            HomeworkQuestion hq = new HomeworkQuestion();
            hq.setHomework(homework);
            hq.setQuestion(
                questionRepository.findById(hqDto.getQuestion().getId())
                    .orElseThrow(() -> new RuntimeException("题目不存在"))
            );
            hq.setScore(hqDto.getScore());
            hq.setOrderIndex(i + 1);
            homeworkQuestionRepository.save(hq);

            // 构造返回 DTO
            HomeworkQuestionDTO returnDto = new HomeworkQuestionDTO();
            returnDto.setQuestionId(hq.getQuestion().getId());
            returnDto.setScore(hq.getScore());
            returnDto.setOrderIndex(hq.getOrderIndex());
            savedQuestions.add(returnDto);
        }

        return savedQuestions;
    }

    @Override
    public Map<String, List<User>> getHomeworkSubmissionStatus(Long homeworkId) {
        // 1. 获取作业关联的所有班级
        List<HomeworkClass> homeworkClasses = homeworkClassRepository.findByHomeworkId(homeworkId);
        if (homeworkClasses.isEmpty()) {
            return Map.of("completed", Collections.emptyList(), "uncompleted", Collections.emptyList());
        }

        // 2. 获取这些班级中的所有学生
        Set<User> allStudents = new HashSet<>();
        for (HomeworkClass homeworkClass : homeworkClasses) {
            Long classId = homeworkClass.getCourseClass().getId();
            List<User> students = classStudentService.getStudentsByClassId(classId);
            allStudents.addAll(students);
        }

        // 3. 查询已提交作业的学生账号
        List<String> submittedAccounts = submissionRepository.findSubmittedStudentAccountsByHomeworkId(homeworkId);
        Set<String> submittedAccountSet = new HashSet<>(submittedAccounts);

        // 4. 将学生分为已完成和未完成两组
        List<User> completedStudents = new ArrayList<>();
        List<User> uncompletedStudents = new ArrayList<>();

        for (User student : allStudents) {
            if (submittedAccountSet.contains(student.getAccount())) {
                completedStudents.add(student);
            } else {
                uncompletedStudents.add(student);
            }
        }

        // 5. 返回分组结果
        Map<String, List<User>> result = new HashMap<>();
        result.put("completed", completedStudents);
        result.put("uncompleted", uncompletedStudents);
        return result;
    }

    @Override
    public List<HomeworkSubmission> getHomeworkSubmissions(Long homeworkId) {
        // 查询作业的所有提交记录
        return homeworkSubmissionRepository.findByHomeworkId(homeworkId);
    }

    @Override
    public HomeworkSubmission getHomeworkSubmissionById(Long submissionId) {
        // 查询单个提交详情
        Optional<HomeworkSubmission> optional = homeworkSubmissionRepository.findById(submissionId);
        return optional.orElse(null);
    }

    @Override
    @Transactional
    public void gradeHomework(Long submissionId, Map<Long, Double> scores, Double totalScore) {
        // 1. 获取提交记录
        HomeworkSubmission submission = homeworkSubmissionRepository.findById(submissionId)
                .orElseThrow(() -> new RuntimeException("提交记录不存在"));

        // 2. 更新提交记录
        // 即使作业没有分数，也设置总分（正确题数）
        submission.setScore(totalScore);
        submission.setGraded(true);
        homeworkSubmissionRepository.save(submission);

        // 3. 更新提交详情
        List<HomeworkSubmissionDetail> submissionDetails = submissionDetailRepository.findBySubmissionId(submissionId);
        for (HomeworkSubmissionDetail detail : submissionDetails) {
            Long questionId = detail.getQuestion().getId();
            Double score = scores.get(questionId);
            // 对于作业，我们使用 1.0 表示正确，0.0 表示错误
            // 只有当 score 不为 null 时才更新 correct 字段
            if (score != null) {
                detail.setCorrect(score > 0);
                submissionDetailRepository.save(detail);
            }
        }
    }

    @Override
    public Map<Integer, Map<String, Object>> getHomeworkStatistics(Long homeworkId) {
        // 1. 获取作业的所有提交记录
        List<HomeworkSubmission> submissions = homeworkSubmissionRepository.findByHomeworkId(homeworkId);
        
        // 2. 获取作业的所有题目
        Homework homework = homeworkRepository.findById(homeworkId).orElse(null);
        if (homework == null) {
            return new HashMap<>();
        }
        
        // 3. 构建题目ID到题目的映射，以及题目ID到作业顺序的映射
        Map<Long, Question> questionMap = new HashMap<>();
        Map<Long, Integer> questionOrderMap = new HashMap<>();
        for (HomeworkQuestion homeworkQuestion : homeworkQuestionRepository.findByHomeworkId(homeworkId)) {
            Question question = homeworkQuestion.getQuestion();
            questionMap.put(question.getId(), question);
            questionOrderMap.put(question.getId(), homeworkQuestion.getOrderIndex());
        }
        
        // 4. 统计每道题的错误人数和选择题每个选项的选择人数
        Map<Integer, Map<String, Object>> statistics = new HashMap<>();
        
        // 初始化统计数据
        for (Long questionId : questionMap.keySet()) {
            Integer orderIndex = questionOrderMap.get(questionId);
            Question question = questionMap.get(questionId);
            Map<String, Object> questionStats = new HashMap<>();
            questionStats.put("errorCount", 0);
            questionStats.put("optionCounts", new HashMap<String, Integer>());
            // 添加题目信息
            questionStats.put("content", question.getContent());
            questionStats.put("type", question.getType().name());
            questionStats.put("correctAnswer", question.getCorrectAnswer());
            // 添加选项信息（如果是选择题）
            if (question.getType() == QuestionType.SINGLE || question.getType() == QuestionType.MULTI) {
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
        for (HomeworkSubmission submission : submissions) {
            // 获取提交详情
            List<HomeworkSubmissionDetail> submissionDetails = submissionDetailRepository.findBySubmissionId(submission.getId());
            
            // 遍历每个提交详情
            for (HomeworkSubmissionDetail detail : submissionDetails) {
                Long questionId = detail.getQuestion().getId();
                String studentAnswer = detail.getAnswer();
                Question question = questionMap.get(questionId);
                Integer orderIndex = questionOrderMap.get(questionId);
                
                if (question != null && orderIndex != null) {
                    Map<String, Object> questionStats = statistics.get(orderIndex);
                    
                    // 检查答案是否正确
                    boolean isCorrect = false;
                    if (question.getType() == QuestionType.SINGLE || question.getType() == QuestionType.MULTI) {
                        // 选择题比较
                        List<String> studentOptions = extractOptionsWithContent(studentAnswer, question);
                        List<String> correctOptions = extractOptions(question.getCorrectAnswer());
                        // 排序后比较，确保顺序不影响结果
                        Collections.sort(studentOptions);
                        Collections.sort(correctOptions);
                        isCorrect = studentOptions.equals(correctOptions);
                    } else if (question.getType() == QuestionType.TRUE_FALSE) {
                        // 判断题比较
                        String normalizedStudentAnswer = studentAnswer.trim().toLowerCase();
                        String normalizedCorrectAnswer = question.getCorrectAnswer().trim().toLowerCase();
                        isCorrect = normalizedStudentAnswer.equals(normalizedCorrectAnswer) ||
                                   normalizedStudentAnswer.equals(normalizedCorrectAnswer.equals("true") ? "正确" : "错误") ||
                                   (normalizedStudentAnswer.equals("正确") && normalizedCorrectAnswer.equals("true")) ||
                                   (normalizedStudentAnswer.equals("错误") && normalizedCorrectAnswer.equals("false"));
                    } else if (question.getType() == QuestionType.FILL) {
                        // 填空题比较
                        // 直接比较学生答案和正确答案
                        // 实际应用中可能需要更复杂的判断逻辑
                        isCorrect = studentAnswer.trim().equals(question.getCorrectAnswer().trim());
                    } else if (question.getType() == QuestionType.SUBJECTIVE) {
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
                    if (question.getType() == QuestionType.SINGLE || question.getType() == QuestionType.MULTI) {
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
        if (question.getType() == QuestionType.SINGLE || question.getType() == QuestionType.MULTI) {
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
        if (question.getType() == QuestionType.SINGLE || question.getType() == QuestionType.MULTI) {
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