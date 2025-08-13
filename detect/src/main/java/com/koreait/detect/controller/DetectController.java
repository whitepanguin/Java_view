package com.koreait.detect.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DetectController {
    @GetMapping("/")
    public String index(){
        return "index";
    }
}
