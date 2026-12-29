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

import java.util.Base64;

@Controller
public class HomeController {

    @Autowired
    private UserService userService;

    @GetMapping("/")
    public String index(HttpServletRequest request, HttpServletResponse response, HttpSession session) {
        // 已登录用户（可能是任一角色）→ 跳转到对应首页
        User currentUser = getAnyLoggedInUser(session);
        if (currentUser != null) {
            return redirectByRole(currentUser);
        }

        // 尝试从任意 rememberMe cookie 自动登录
        String[] roles = {"teacher", "student", "admin"};
        for (String role : roles) {
            Cookie cookie = getCookie(request, "rememberMe_" + role);
            if (cookie == null) continue;
            User user = tryAutoLogin(cookie);
            if (user != null) {
                session.setAttribute(role + "User", user);
                session.setAttribute("loginUser", user);
                return redirectByRole(user);
            }
            // 无效 cookie，清除
            cookie.setMaxAge(0);
            cookie.setPath("/");
            response.addCookie(cookie);
        }

        // 兜底：通用 rememberMe cookie
        Cookie rememberMeCookie = getCookie(request, "rememberMe");
        if (rememberMeCookie != null) {
            User user = tryAutoLogin(rememberMeCookie);
            if (user != null) {
                String role = user.getRole();
                session.setAttribute(role + "User", user);
                session.setAttribute("loginUser", user);
                return redirectByRole(user);
            }
            rememberMeCookie.setMaxAge(0);
            rememberMeCookie.setPath("/");
            response.addCookie(rememberMeCookie);
        }

        return "index";
    }

    /** 从 session 中获取任意已登录用户（优先 loginUser） */
    private User getAnyLoggedInUser(HttpSession session) {
        User user = (User) session.getAttribute("loginUser");
        if (user != null) return user;
        for (String role : new String[]{"teacher", "student", "admin"}) {
            user = (User) session.getAttribute(role + "User");
            if (user != null) return user;
        }
        return null;
    }

    /** 尝试从 cookie 自动登录，失败返回 null */
    private User tryAutoLogin(Cookie cookie) {
        try {
            String decodedValue = new String(Base64.getDecoder().decode(cookie.getValue()));
            String[] parts = decodedValue.split(":");
            if (parts.length >= 2) {
                return userService.login(parts[0], parts[1]);
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    private Cookie getCookie(HttpServletRequest request, String name) {
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if (name.equals(cookie.getName())) {
                    return cookie;
                }
            }
        }
        return null;
    }

    private String redirectByRole(User user) {
        return switch (user.getRole()) {
            case "student" -> "redirect:/student/index";
            case "teacher" -> "redirect:/teacher/index";
            case "admin" -> "redirect:/admin/index";
            default -> "index";
        };
    }

    @GetMapping("/login")
    public String login() {
        return "redirect:/user/login";
    }

    @GetMapping("/logout")
    public String logout() {
        return "index";
    }
}
