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
public class AutoLoginInterceptor implements HandlerInterceptor {

    @Autowired
    private UserService userService;

    @Override
    public boolean preHandle(@org.springframework.lang.NonNull HttpServletRequest request, @org.springframework.lang.NonNull HttpServletResponse response, @org.springframework.lang.NonNull Object handler) throws Exception {
        HttpSession session = request.getSession();
        
        if (session.getAttribute("loginUser") != null) {
            return true;
        }

        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if ("rememberMe".equals(cookie.getName())) {
                    try {
                        String encodedValue = cookie.getValue();
                        String decodedValue = new String(Base64.getDecoder().decode(encodedValue));
                        String[] parts = decodedValue.split(":");
                        
                        if (parts.length == 2) {
                            String account = parts[0];
                            String password = parts[1];
                            
                            User user = userService.login(account, password);
                            if (user != null) {
                                session.setAttribute("loginUser", user);
                                return true;
                            }
                        }
                    } catch (Exception e) {
                        cookie.setMaxAge(0);
                        cookie.setPath("/");
                        response.addCookie(cookie);
                    }
                }
            }
        }
        
        return true;
    }
}
