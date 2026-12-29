package org.example.study_online.controller;

import org.example.study_online.DTO.QuestionDTO;
import org.example.study_online.entity.Question;
import org.example.study_online.entity.QuestionType;
import org.example.study_online.service.QuestionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/teacher/question")
public class QuestionController {

    @Autowired
    private QuestionService questionService;

   /**
    * 1.批量保存题目接口
     * 方便教师一次性上传多个题目
     * 前端可以先将题目数据组装成 List<Question> 格式，再调用此接口保存
    * @param questions
    * @return
    */ 
    @PostMapping("/batch-save")
    @ResponseBody
    public Map<String, Object> batchSave(@RequestBody List<QuestionDTO> dtos) {
        System.out.println("接收到题目数量: " + dtos.size());
        for (QuestionDTO dto : dtos) {
            System.out.println("题目内容: " + dto.getContent());
            System.out.println("题型: " + dto.getType());
            System.out.println("选项内容: " + dto.getOptionContents());
            System.out.println("正确答案: " + dto.getCorrectAnswer());
        }
        List<Long> savedIds = new ArrayList<>();

        for (QuestionDTO dto : dtos) {
            Question question = new Question();
            question.setContent(dto.getContent());
            question.setType(dto.getType());
            question.setCorrectAnswer(dto.getCorrectAnswer());
            question.setCreatorId(dto.getCreatorId());
            question.setSource(dto.getSource());

            // 保存题目和选项
            questionService.saveQuestion(question, dto.getOptionContents());

            savedIds.add(question.getId());
        }

        return Map.of("savedIds", savedIds);
    }

    /**
     * 2.显示当前作业下所有题目列表
     * 方便教师查看已录入的题目
     */
    @GetMapping("/list")
    public String questionList(@RequestParam Long homeworkId, Model model) {
        List<Question> questions = questionService.findByHomeworkId(homeworkId);
        model.addAttribute("questions", questions);
        model.addAttribute("homeworkId", homeworkId);
        return "teacher/question_list";
    }

    /**
     * 3.删除题目
     */
    @GetMapping("/delete")
    public String deleteQuestion(@RequestParam Long id, @RequestParam Long homeworkId) {
        questionService.deleteById(id);
        return "redirect:/teacher/question/list?homeworkId=" + homeworkId;
    }

}