package com.example.demoapi.cron;

import com.example.demoapi.entity.ApiStatus;
import com.example.demoapi.repo.ApiStatusRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class ApiCronStatusTask {

    private final ApiStatusRepository repo;

    public ApiCronStatusTask(ApiStatusRepository repo) {
        this.repo = repo;
    }

    @Scheduled(fixedRate = 5 * 60 * 1000) // every 5 minutes
    public void logCronStatus() {
        ApiStatus status = new ApiStatus();
        status.setApiName("Cron Heartbeat");
        status.setStartTime(LocalDateTime.now());
        status.setStatus("SUCCESS");
        status.setEndTime(LocalDateTime.now());
        status.setErrorMessage(null);
        repo.save(status);
        System.out.println("Cron status logged at " + LocalDateTime.now());
    }

}
