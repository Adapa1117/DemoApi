package com.example.demoapi.config;
import java.time.LocalDateTime;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;


import com.example.demoapi.entity.ApiStatus;
import com.example.demoapi.repo.ApiStatusRepository;
import com.example.demoapi.service.AlertService;

@Aspect
@Component
public class ApiTrackingAspect {

    private static final Logger log =
            LoggerFactory.getLogger(ApiTrackingAspect.class);

    @Autowired
    private ApiStatusRepository repo;

    @Autowired
    private AlertService alertService;

    //  intercept ALL controller APIs
    @Around("execution(* com.example.demoapi..*Controller.*(..))")
    public Object trackApi(ProceedingJoinPoint pjp) throws Throwable {

        ApiStatus status = new ApiStatus();
        status.setApiName(pjp.getSignature().toShortString());
        status.setHttpMethod("API");
        status.setStartTime(LocalDateTime.now());

        try {
            Object result = pjp.proceed();
            status.setStatus("SUCCESS");
            return result;

        } catch (Exception e) {
            status.setStatus("FAILED");
            status.setErrorMessage(e.getMessage());
            // 🚨 ALERT (LOG BASED)
            alertService.notifyFailure(
                    status.getApiName(),
                    e.getMessage()
            );

            throw e;

        }finally {
            status.setEndTime(LocalDateTime.now());
            repo.save(status);
        }

    }
}


