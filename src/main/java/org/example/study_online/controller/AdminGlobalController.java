package org.example.study_online.controller;

import jakarta.servlet.http.HttpSession;
import org.example.study_online.entity.User;
import org.example.study_online.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class AdminGlobalController {
    @Autowired
    private UserService userService;

    @ModelAttribute("admin")
    public User addAdminToModel(HttpSession session) {
        return userService.getCurrentUser(session);
    }
}
