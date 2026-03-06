package com.example.demoapi.entity;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "bug_technician")
public class BugTechnician {

    @Id
    @Column(length = 50)
    private String uuid;

    @Column(length = 100)
    private String name;

    @Column(length = 50)
    private String role;

    @Column(length = 50)
    private String status;

    @Column(length = 50)
    private String signIn;       // e.g. "04:47:10 19-02-2026"

    @Column(length = 255)
    private String signInImg;    // file path or URL of uploaded image

    @Column(length = 50)
    private String signOff;      // e.g. "05:00:10 19-02-2026"

    @Column(length = 255)
    private String signOffImg;   // file path or URL of uploaded image

    @Column(length = 20)
    private String duration;     // e.g. "00:12:00" — stored as HH:mm:ss

    public String getUuid() {
        return uuid;
    }

    public void setUuid(String uuid) {
        this.uuid = uuid;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getSignIn() {
        return signIn;
    }

    public void setSignIn(String signIn) {
        this.signIn = signIn;
    }

    public String getSignInImg() {
        return signInImg;
    }

    public void setSignInImg(String signInImg) {
        this.signInImg = signInImg;
    }

    public String getSignOff() {
        return signOff;
    }

    public void setSignOff(String signOff) {
        this.signOff = signOff;
    }

    public String getSignOffImg() {
        return signOffImg;
    }

    public void setSignOffImg(String signOffImg) {
        this.signOffImg = signOffImg;
    }

    public String getDuration() {
        return duration;
    }

    public void setDuration(String duration) {
        this.duration = duration;
    }
}