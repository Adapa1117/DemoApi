package com.example.demoapi.controller;

import com.example.demoapi.entity.ApiStatus;
import com.example.demoapi.repo.ApiStatusRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api-status")
public class ApiStatusController {

    @Autowired
    private ApiStatusRepository repo;

    @GetMapping("/testMail")
    public String testMail() {
        int a = 10 / 0;   // force exception
        return "OK";
    }


    // Get all API statuses
    @GetMapping("/all")
    public List<ApiStatus> getAllStatus() {
        return repo.findAll(Sort.by(Sort.Direction.DESC, "startTime"));
    }

    // Get last 20 API statuses
    @GetMapping("/latest")
    public List<ApiStatus> getLatestStatus() {
        return repo.findAll(PageRequest.of(0, 20, Sort.by(Sort.Direction.DESC, "startTime"))).getContent();
    }

    // Optional: get only failed APIs
    @GetMapping("/failed")
    public List<ApiStatus> getFailed() {
        return repo.findAll(Sort.by(Sort.Direction.DESC, "startTime"))
                .stream()
                .filter(s -> "FAILED".equals(s.getStatus()))
                .toList();
    }
}

