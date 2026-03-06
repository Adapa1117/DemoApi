package com.example.demoapi.repo;


import com.example.demoapi.entity.Employee;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, String>, EmployeeRepositoryCustom{




    boolean existsByDepartment(String department);

    @Transactional
    @Modifying
    @Query(value = "UPDATE employee SET status = :status WHERE uuid IN :uuids", nativeQuery = true)
    void updateStatusForUuids(@Param("uuids") List<String> uuids, @Param("status") int status);

    @Query(value = "SELECT name FROM employee e WHERE e.uuid=?1", nativeQuery = true)
    String getEmployeeName(String employeeId);

    @Query(value = "SELECT DISTINCT e.name FROM employee e WHERE status=1", nativeQuery = true)
    List<String> findDistinctEmployeeIgnoreCase();

    @Query(value = "SELECT * FROM employee e WHERE LOWER(e.name) = LOWER(:name) ", nativeQuery = true)
    Employee findByNameIgnoreCase(@Param("name") String name);

    Employee findByName(String name);

    @Query(value = "SELECT * FROM employee ORDER BY employee.name", nativeQuery = true)
    List<Employee> findAllOrderByName();

    @Query(value = "SELECT count(*) FROM employee", nativeQuery = true)
    String getTotalEmployeesCount();

    Optional<Employee> findByUuid(String uuid);

    List<Employee> findAllByEmail(String email);

    List<Employee> findByUuidIn(List<String> uuids);

    @Override
    void deleteById(String s);

    Page<Employee> findByNameContainingIgnoreCase(String name, Pageable pageable);

    Optional<Employee> findByEmail(String email);
    @Transactional
    @Modifying
    @Query("DELETE FROM Employee e WHERE e.uuid IN :uuids")
    int deleteByUuidIn(@Param("uuids") List<String> uuids);

    @Query(value = "SELECT * FROM employee e WHERE e.uuid IN :uuids ORDER BY e.name", nativeQuery = true)
    Page<Employee> findByUuid(@Param("uuid") List<String> uuids, Pageable pageable);

    Optional<Employee> findById(String id);

}