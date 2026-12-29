package org.example.study_online.controller;

import org.example.study_online.entity.User;
import org.example.study_online.service.PageResult;
import org.example.study_online.service.UserService;
import org.example.study_online.utils.ExcelUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin/user")
public class AdminUserController {

    @Autowired
    private UserService userService;

    // 1. excel导入
    @PostMapping("/batchUpload")
    public String batchUpload(@RequestParam("file") MultipartFile file, RedirectAttributes redirectAttributes) {
        if (file.isEmpty()) {
            redirectAttributes.addFlashAttribute("message", "请选择文件上传");
            return "redirect:/admin/index";
        }

        try {
            List<User> users = ExcelUtils.parseExcel(file);
            int successCount = 0;
            int skipCount = 0;
            for (User user : users) {
                try {
                    String account = user.getAccount();
                    user.setPassword("zjut" + account.substring(account.length() - 4));
                    userService.add(user);
                    successCount++;
                } catch (RuntimeException e) {
                    skipCount++;
                }
            }
            String msg = "导入完成：成功 " + successCount + " 个";
            if (skipCount > 0) {
                msg += "，跳过 " + skipCount + " 个（账号已存在）";
            }
            redirectAttributes.addFlashAttribute("message", msg);
        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("message", "导入失败：" + e.getMessage());
        }

        return "redirect:/admin/index";
    }


    // 2. 保存新增账号
    @PostMapping("/save")
    public String save(User user, RedirectAttributes redirectAttributes) {
        try {
            userService.add(user);
            redirectAttributes.addFlashAttribute("message", "账号添加成功");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("message", e.getMessage());
        }
        return "redirect:/admin/index";
    }

    // 3. 删除账号
    @PostMapping("/deleteBatch")
    public String deleteBatch(@RequestParam("ids") List<Integer> ids) {
        userService.deleteBatch(ids);
        return "redirect:/admin/index";
    }

    // 4. 查询账号
    @GetMapping("/list")
    public String list(@RequestParam(required = false) String keyword,
                       @RequestParam(defaultValue = "1") int page,
                       Model model) {

        PageResult<User> result = userService.findPageByKeyword(keyword, page);

        model.addAttribute("page", result);
        model.addAttribute("keyword", keyword);

        return "admin/index";
    }

    // 5. 修改账号
    @PostMapping("/update")
    public String update(User user) {
        userService.update(user); // 调用 Service 层更新
        return "redirect:/admin/index";
    }


}
