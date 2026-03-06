package com.example.demoapi.service;



import org.springframework.stereotype.Service;

@Service
public class ErrorLogService {


    public void saveErrorLog(String classMethod, String inputData, String userId, String errorMessage, String errorType) {

        System.out.println("ERROR LOG:");
        System.out.println("Location: " + classMethod);
        System.out.println("Input Data: " + inputData);
        System.out.println("User ID: " + userId);
        System.out.println("Error Message: " + errorMessage);
        System.out.println("Error Type: " + errorType);

    }
}

