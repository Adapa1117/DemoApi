package com.example.demoapi.entity;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "employee", indexes = {
        @Index(name = "employee_uuid", columnList = "uuid"),
        @Index(name = "employee_email", columnList = "email")
})
public class Employee {


    @Id
    @Column(length = 50)
    private String uuid;

    @Column(length = 100)
    private String name;

    @Column(length = 50)
    private String email;

    @Column(length = 50)
    private String mobile;

    @Column(length = 50)
    private String designation;

    @Column(length = 50)
    private Boolean active;

    @Column(length = 50)
    private String department;

    @Column(length = 50)
    private String createdAt;

    @Column(length = 50)
    private String updatedAt;

    @Column(length = 50)
    private String createdBy;

    @Column(length = 50)
    private int status;

    public boolean isActive() {
        return Boolean.TRUE.equals(active);
    }

    public Boolean getActive() {
        return active;
    }

    public String getCreatedBy() {
        return createdBy;
    }
    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public void setCreatedAt(String currentDateTime) {
    }

 public void setUpdatedAt(LocalDateTime LocalDateTime ) {
 }
}


