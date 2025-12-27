package com.example.Social.Map.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class Test_Controller {
    @GetMapping("/home")
    public String homePage() {
        return "Đây là trang chủ ";
    }
    @GetMapping("/user")
    public  String userPage(){
        return "Đây là trang user";
    }
    @GetMapping("/ping")
    public String ping() {
        return "pong";
    }

}
