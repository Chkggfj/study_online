package org.example.study_online.controller;

import org.example.study_online.entity.User;
import org.example.study_online.service.PageResult;
import org.example.study_online.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private UserService userService;

    @GetMapping("/index")
    public String index(
            @RequestParam(required = false) String account,
            @RequestParam(defaultValue = "1") int page,
            Model model) {

        // 用户列表
        PageResult<User> result = userService.findPage(account, page);

        model.addAttribute("page", result);
        model.addAttribute("account", account);

        return "admin/index";
    }
}
