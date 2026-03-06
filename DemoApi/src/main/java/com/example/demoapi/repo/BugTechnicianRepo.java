package com.example.demoapi.repo;

import com.example.demoapi.entity.BugTechnician;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BugTechnicianRepo extends JpaRepository<BugTechnician, String> {
}
