package com.example.demoapi.repo;

import com.example.demoapi.entity.ApiStatus;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApiStatusRepository extends JpaRepository<ApiStatus, Long> {
}
