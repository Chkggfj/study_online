package org.example.study_online.controller;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.example.study_online.entity.User;
import org.example.study_online.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Base64;

@Controller
@RequestMapping("/user")
public class LoginController {

    @Autowired
    private UserService userService;

    @GetMapping("/login")
    public String loginPage() {
        return "index";
    }

    @PostMapping("/login")
    public String login(
            @RequestParam String account,
            @RequestParam String password,
            @RequestParam(required = false) String rememberMe,
            HttpSession session,
            HttpServletRequest request,
            HttpServletResponse response) {

        User user = userService.login(account, password);

        if (user == null) {
            System.out.println("登录失败");
            request.setAttribute("error", "账号或密码错误");
            return "index";
        }

        String role = user.getRole();
        // 按角色分别存储，互不覆盖，支持同时登录不同角色
        session.setAttribute(role + "User", user);
        session.setAttribute("loginUser", user);

        if ("true".equals(rememberMe)) {
            String cookieValue = account + ":" + password + ":" + role;
            String encodedValue = Base64.getEncoder().encodeToString(cookieValue.getBytes());

            // 每个角色独立的 cookie，互不干扰
            Cookie cookie = new Cookie("rememberMe_" + role, encodedValue);
            cookie.setMaxAge(3 * 60 * 60);
            cookie.setPath("/");
            cookie.setHttpOnly(true);
            response.addCookie(cookie);
        }

        switch (role) {
            case "student":
                return "redirect:/student/index";
            case "teacher":
                return "redirect:/teacher/index";
            case "admin":
                return "redirect:/admin/index";
            default:
                return "index";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session, HttpServletRequest request, HttpServletResponse response) {
        // 清除所有角色的 session
        session.removeAttribute("loginUser");
        session.removeAttribute("teacherUser");
        session.removeAttribute("studentUser");
        session.removeAttribute("adminUser");

        // 清除所有角色的 rememberMe cookie
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if (cookie.getName().startsWith("rememberMe")) {
                    cookie.setMaxAge(0);
                    cookie.setPath("/");
                    response.addCookie(cookie);
                }
            }
        }

        return "redirect:/";
    }
}
