package com.devsecops.app;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HomeController {

    @GetMapping("/")
    public String home() {
        return "Welcome to AWS DevSecOps Project!";
    }

    @GetMapping("/api/health")
    public String health() {
        return "Application is running successfully!";
    }

    @GetMapping("/api/info")
    public String info() {
        return "Application deployed using Jenkins, Docker and Kubernetes on AWS.";
    }
}
