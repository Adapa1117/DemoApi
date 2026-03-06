package com.example.demoapi.service;



import java.time.LocalDateTime;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;


@Service
public class AlertService {

    private static final Logger log = LoggerFactory.getLogger(AlertService.class);

    private final JavaMailSender mailSender;

    public AlertService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void notifyFailure(String apiName, String error) {

        // LOG ALERT
        log.error("API FAILED | API={} | ERROR={} | TIME={}",
                apiName, error, LocalDateTime.now());

        //  EMAIL ALERT
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo("revanthnaiduadpa@gmail.com");   // receiver mail
        message.setSubject("🚨 API FAILURE ALERT");
        message.setText(
                "API Name : " + apiName +
                        "\nStatus  : FAILED" +
                        "\nError   : " + error +
                        "\nTime    : " + LocalDateTime.now()
        );

        mailSender.send(message);
    }
}

//
//@Service
//public class AlertService {
//
//    private static final Logger log =
//            LoggerFactory.getLogger(AlertService.class);
//
//    public void notifyFailure(String apiName, String error) {
//
//        log.error("======================================");
//        log.error("🚨 API FAILURE ALERT");
//        log.error("API NAME : {}", apiName);
//        log.error("ERROR    : {}", error);
//        log.error("TIME     : {}", LocalDateTime.now());
//        log.error("======================================");
//    }
//}
//


