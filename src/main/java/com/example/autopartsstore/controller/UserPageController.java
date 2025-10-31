package com.example.autopartsstore.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class UserPageController {

    @GetMapping("/user/dashboard")
    public String dashboard() {
        return "user-dashboard"; // ✅ имя файла, который реально существует
    }
}

