package com.example.demoapi.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "api_status")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
public class ApiStatus {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String apiName;
    private String httpMethod;
    private String status;

    private LocalDateTime startTime;
    private LocalDateTime endTime;

    @Column(length = 2000)
    private String errorMessage;


}

