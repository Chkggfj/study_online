package org.example.study_online.interceptor;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.example.study_online.entity.User;
import org.example.study_online.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Base64;

@Component
public class RememberMeInterceptor implements HandlerInterceptor {

    @Autowired
    private UserService userService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        HttpSession session = request.getSession();
        String path = request.getRequestURI();
        String role = extractRoleFromPath(path);

        // 1. 优先取当前路径对应角色的用户（支持同一浏览器多角色同时登录）
        if (role != null) {
            User roleUser = (User) session.getAttribute(role + "User");
            if (roleUser != null) {
                session.setAttribute("loginUser", roleUser);
                return true;
            }
        }

        // 2. 兜底：检查通用 loginUser
        User loginUser = (User) session.getAttribute("loginUser");
        if (loginUser != null) {
            if (!roleMatchesPath(loginUser.getRole(), path)) {
                response.sendRedirect("/user/login?switch=1");
                return false;
            }
            return true;
        }

        // 3. 检查角色对应的 rememberMe cookie 自动登录
        if (role != null) {
            Cookie roleCookie = getCookie(request, "rememberMe_" + role);
            if (roleCookie != null && tryAutoLogin(roleCookie, session, response)) {
                return true;
            }
        }

        // 4. 兜底：检查通用 rememberMe cookie
        Cookie rememberMeCookie = getCookie(request, "rememberMe");
        if (rememberMeCookie != null && tryAutoLogin(rememberMeCookie, session, response)) {
            return true;
        }

        // 5. 受保护路径重定向到登录页
        if (isProtectedPath(path)) {
            response.sendRedirect("/user/login");
            return false;
        }
        return true;
    }

    /** 尝试从 cookie 自动登录，成功返回 true */
    private boolean tryAutoLogin(Cookie cookie, HttpSession session, HttpServletResponse response) {
        try {
            String encodedValue = cookie.getValue();
            String decodedValue = new String(Base64.getDecoder().decode(encodedValue));
            String[] parts = decodedValue.split(":");
            if (parts.length < 2) return false;

            User user = userService.login(parts[0], parts[1]);
            if (user == null) {
                clearCookie(cookie, response);
                return false;
            }

            String role = user.getRole();
            session.setAttribute(role + "User", user);
            session.setAttribute("loginUser", user);
            return true;
        } catch (Exception e) {
            clearCookie(cookie, response);
            return false;
        }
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

    private void clearCookie(Cookie cookie, HttpServletResponse response) {
        cookie.setMaxAge(0);
        cookie.setPath("/");
        response.addCookie(cookie);
    }

    /** 从路径提取角色名：/teacher/... → teacher */
    private String extractRoleFromPath(String path) {
        if (path.startsWith("/teacher")) return "teacher";
        if (path.startsWith("/student")) return "student";
        if (path.startsWith("/admin")) return "admin";
        return null;
    }

    /** 检查角色与请求路径是否匹配 */
    private boolean roleMatchesPath(String role, String path) {
        if (role == null) return true;
        if (!isProtectedPath(path)) return true;
        return path.startsWith("/" + role);
    }

    /** 非公共路径（需要登录才能访问） */
    private boolean isProtectedPath(String path) {
        return !(path.equals("/") || path.equals("/login") || path.equals("/error") || path.equals("/favicon.ico")
                || path.startsWith("/css/") || path.startsWith("/js/")
                || path.startsWith("/upload/") || path.startsWith("/images/")
                || path.startsWith("/user/"));
    }
}
