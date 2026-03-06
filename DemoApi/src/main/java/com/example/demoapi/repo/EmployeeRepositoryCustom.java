package com.example.demoapi.repo;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Map;

public interface EmployeeRepositoryCustom {
    Page<Map> findDataReport(String name, List<String> ids, Pageable pageable);
}
