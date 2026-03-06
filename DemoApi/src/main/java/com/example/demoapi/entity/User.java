package com.example.demoapi.entity;

import jakarta.persistence.*;

@Entity
@Table(name="users")
public class User {

    @Id
    @Column(length = 50)
     private String Id;
}
