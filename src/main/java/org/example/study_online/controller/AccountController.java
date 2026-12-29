package org.example.study_online.controller;

import jakarta.servlet.http.HttpSession;
import org.example.study_online.entity.User;
import org.example.study_online.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.File;
import java.io.IOException;

@Controller
@RequestMapping("/account")
public class AccountController {

    @Autowired
    private UserService userService;

    @Value("${file.upload-path}")
    private String uploadPath;

    private String redirectToAccountPage(User user) {
        return switch (user.getRole()) {
            case "admin" -> "redirect:/admin/account";
            case "teacher" -> "redirect:/teacher/account";
            case "student" -> "redirect:/student/account";
            default -> "redirect:/login";
        };
    }


    /**
     * 修改密码
     */
    @PostMapping("/password")
    public String updatePassword(HttpSession session,
                                 @RequestParam String oldPassword,
                                 @RequestParam String newPassword,
                                 RedirectAttributes redirectAttributes) {
        User currentUser = (User) session.getAttribute("loginUser");

        if (!currentUser.getPassword().equals(oldPassword)) {
            redirectAttributes.addFlashAttribute("error", "旧密码不正确");
            return redirectToAccountPage(currentUser);
        }
        // 新密码正则校验
        String passwordPattern = "^(?=.*[A-Za-z])(?=.*\\d)(?=.*[!@#$%^&*()_+\\-=]).{6,}$";
        // 说明：
        // (?=.*[A-Za-z]) 包含字母
        // (?=.*\d) 包含数字
        // (?=.*特殊字符) 包含特殊字符
        // .{6,} 最少6位，可根据需要改

        if (!newPassword.matches(passwordPattern)) {
            redirectAttributes.addFlashAttribute(
                    "error", "新密码必须包含字母、数字和特殊字符，且至少6位"
            );
            return redirectToAccountPage(currentUser);
        }

        currentUser.setPassword(newPassword);
        userService.update(currentUser);
        session.setAttribute("loginUser", currentUser);
        redirectAttributes.addFlashAttribute(
                "success", "密码修改成功！"
        );
        return redirectToAccountPage(currentUser);
    }

    /**
     * 修改头像
     */
    @PostMapping("/avatar")
    public String updateAvatar(HttpSession session,
                               @RequestParam("avatarFile") MultipartFile avatarFile, RedirectAttributes redirectAttributes)
            throws IOException {

        User currentUser = (User) session.getAttribute("loginUser");
        if (currentUser == null) {
            return "redirect:/login";
        }

        if (avatarFile.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "请选择头像文件");
            return redirectToAccountPage(currentUser);
        }

        if (!avatarFile.isEmpty()) {

            // 1. 生成文件名
            String fileName = System.currentTimeMillis()
                    + "_" + avatarFile.getOriginalFilename();

            // 2. 最终上传目录 - 在upload目录下创建avatar子目录
            File dir = new File(uploadPath + "avatar");
            if (!dir.exists()) {
                dir.mkdirs();
            }

            // 3. 保存文件
            File dest = new File(dir, fileName);
            avatarFile.transferTo(dest);

            // 4. 数据库存访问路径
            currentUser.setAvatar("/upload/avatar/" + fileName);
            userService.update(currentUser);

            // 5. 更新 session
            session.setAttribute("loginUser", currentUser);
        }
        redirectAttributes.addFlashAttribute("success", "头像修改成功");
        return redirectToAccountPage(currentUser);
    }

}

