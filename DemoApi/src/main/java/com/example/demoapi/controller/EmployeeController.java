package com.example.demoapi.controller;


import com.example.demoapi.entity.APIActionInput;
import com.example.demoapi.entity.BugTechnician;
import com.example.demoapi.entity.Employee;
import com.example.demoapi.repo.BugTechnicianRepo;
import com.example.demoapi.repo.EmployeeRepository;
import com.example.demoapi.service.EmployeeReportExcelService;
import com.example.demoapi.service.EmployeeReportPdfService;
import com.example.demoapi.service.EmployeeService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.persistence.Id;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jdk.jfr.Label;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/employee")
public class EmployeeController {

    @Autowired
    private EmployeeService employeeService;

    @Autowired
    private EmployeeReportExcelService employeeReportExcelService;

    @Autowired
    private EmployeeReportPdfService employeeReportPdfService;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private BugTechnicianRepo bugTechnicianRepo;


    // ---------------------- GET ALL ----------------------
    @GetMapping("/getAll")
    public Map getAllEmployees(@RequestHeader Map<String, String> headerMap) {

        return employeeService.getAllEmployees(headerMap);
    }

    // ---------------------- GET BY ID ----------------------
    @GetMapping("/getById/{id}")
    @Operation(summary = "", description = "employeeId")
    public Map getById(@PathVariable(required = false) String id,
                       @RequestHeader Map<String, String> headerMap) {

        return employeeService.getById(id, headerMap);
    }

    // ---------------------- ADD OR UPDATE ----------------------
    @PostMapping("addUpdate")
    @Operation(
            summary = "Add or Update Employee",
            description = "{\n" +
                    "  \"uuid\": \"123e4567-e89b-12d3-a456-426614174000\",\n" +
                    "  \"name\": \"John Doe\",\n" +
                    "  \"email\": \"john@example.com\",\n" +
                    "\"mobile\":\"984849903\",\n" +
                    "\"active\":\"True\",\n" +
                    "  \"department\": \"IT\",\n" +
                    "  \"designation\": \"Developer\",\n" +
                    "  \"status\": \"1\",\n" +
                    "  \"createdBy\": \"Admin\"\n" +
                    "}"
    )
    public Map addUpdate(@RequestBody String inputEncryptedString, @RequestHeader Map<String, String> headerMap) {
        return employeeService.addUpdate(inputEncryptedString, headerMap);
    }

    //---------------------Actions---------------
    @PostMapping("actions")
    @Operation(summary = " ", description = "{\"uuids\":[\"uuid\"],\"status\":\"0\"}")
    public Map actions(@RequestBody(required = false) String inputEncryptedString, @RequestHeader Map<String, String> headerMap) {
        return employeeService.actions(inputEncryptedString, headerMap);
    }


    @PostMapping("/add-bulk")
    @Operation(summary = " ", description = "{[{\"Id\":\"1\",\"name\":\"abc\",\"createdBy\":\"ZA\"},{\"Id\":\"2\",\"name\":\"xyz\",\"createdBy\":\"US\"}]}")
    public Map addBulkData(@RequestBody(required = false) String inputEncryptedString,
                           @RequestHeader Map<String, String> headerMap) {
        return employeeService.addBulkData(inputEncryptedString, headerMap);
    }

    // ---------------------- UPLOAD EXCEL ----------------------
    @PostMapping(value = "/uploadExcel", consumes = "multipart/form-data")
    public Map uploadExcel(@RequestParam(name = "Id") String Id, @RequestPart(name = "file", required = false) MultipartFile multiPartfile,
                           @RequestHeader Map<String, String> headerMap) {

        return employeeService.uploadExcel(Id, multiPartfile, headerMap);
    }

    // ---------------------- DELETE BY ID ----------------------
    @PostMapping("DeleteByIds")
    @Operation(summary = "", description = "[\"uuid1\",\"uuid2\"]")
    public Map deleteByIds(@RequestBody(required = false) String inputEncryptedString, @RequestHeader Map<String, String> headerMap) {

        return employeeService.deleteByIds(inputEncryptedString, headerMap);
    }


    // ---------------------- DATA REPORT ----------------------

    @PostMapping("/employee/data-report")
    @Operation(summary = "", description = "{\"fromDate\":\"\",\"toDate\":\"\",\"department\":\"\",\"page\":1,\"size\":10}")
    public Map employeeDataReport(@RequestBody(required = false) String inputEncryptedString,
                                  @RequestHeader Map<String, String> headerMap) {


        return employeeService.employeeDataReport(inputEncryptedString, headerMap);
    }


    // ---------------------- DOWNLOAD SAMPLE EXCEL ----------------------
    @GetMapping("/sampleEmployeeExcelFileDownload")
    public Map<String, Object> sampleEmployeeExcelFileDownload(HttpServletResponse response,
                                                               @RequestHeader(required = false) Map<String, String> headerMap) {
        if (headerMap == null) headerMap = new HashMap<>();
        return employeeService.sampleEmployeeExcelFileDownload(response);
    }

    // ---------------------- DOWNLOAD PDF ----------------------
    @GetMapping("/download/pdf")
    public ResponseEntity<byte[]> downloadPdf() throws Exception {
        byte[] pdf = employeeReportPdfService.generatePdf(
                employeeRepository.findAll()
        );
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=employee_report.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }
    // ---------------------- DOWNLOAD EXCEL ----------------------
    @GetMapping("/download/excel")
    public ResponseEntity<byte[]> downloadExcel() throws Exception {

        byte[] excel = employeeReportExcelService.generateExcel(
                employeeRepository.findAll()
        );

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=employee_report.xlsx")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(excel);
    }
}

//    // ---------------------- UPLOAD BUG TECHNICIAN IMAGE ----------------------
//    @PostMapping(value = "/bug-technician/uploadImage", consumes = "multipart/form-data")
//    @Operation(summary = "Upload Sign In / Sign Off image",
//            description = "Upload image file, get back URL to store in signInImg or signOffImg")
//    public ResponseEntity<?> uploadBugTechnicianImage(
//            @RequestParam("file") MultipartFile file) throws Exception {
//
//        String filename = UUID.randomUUID() + ".png";
//
//        Path savePath = Paths.get("src/main/resources/static/images/" + filename);
//
//        Files.createDirectories(savePath.getParent());
//        Files.copy(file.getInputStream(), savePath);
//
//        String imageUrl = "http://localhost:8080/images/" + filename;
//
//        return ResponseEntity.ok(Map.of(
//                "message", "Uploaded successfully",
//                "imageUrl", imageUrl
//        ));
//    }
//    // ---------------------- ADD BUG TECHNICIAN ----------------------
//    @PostMapping("/bug-technician/addUpdate")
//    @Operation(summary = "Add or Update Bug Technician",
//            description = "{\n" +
//                    "  \"name\": \"Mageedi Srinivas\",\n" +
//                    "  \"role\": \"AC TECHNICIAN\",\n" +
//                    "  \"status\": \"SIGN ON\",\n" +
//                    "  \"signIn\": \"04:47:10 19-02-2026\",\n" +
//                    "  \"signInImg\": \"http://localhost:8080/images/signin.jpg\",\n" +
//                    "  \"signOff\": \"05:00:10 19-02-2026\",\n" +
//                    "  \"signOffImg\": \"http://localhost:8080/images/signoff.jpg\",\n" +
//                    "  \"duration\": \"00:12:00\"\n" +
//                    "}")
//    public ResponseEntity<?> addUpdateBugTechnician(@RequestBody BugTechnician bt) {
//
//        DateTimeFormatter formatter =
//                DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
//
//        LocalDateTime currentTime = LocalDateTime.now();
//
//        if (bt.getUuid() == null || bt.getUuid().isBlank()) {
//
//            // -------- NEW RECORD (SIGN IN) --------
//            bt.setUuid(UUID.randomUUID().toString());
//
//            if (bt.getSignInImg() != null
//                    && !bt.getSignInImg().isBlank()
//                    && !"string".equalsIgnoreCase(bt.getSignInImg())) {
//
//                bt.setSignIn(currentTime.format(formatter));
//                bt.setStatus("SIGN ON");
//            }
//
//        } else {
//
//            // -------- UPDATE RECORD --------
//            BugTechnician existing =
//                    bugTechnicianRepo.findById(bt.getUuid()).orElse(null);
//
//            if (existing != null) {
//
//                if (bt.getName() == null) bt.setName(existing.getName());
//                if (bt.getRole() == null) bt.setRole(existing.getRole());
//                if (bt.getSignIn() == null) bt.setSignIn(existing.getSignIn());
//                if (bt.getSignInImg() == null
//                        || "string".equalsIgnoreCase(bt.getSignInImg()))
//                    bt.setSignInImg(existing.getSignInImg());
//
//                if (bt.getSignOffImg() == null
//                        || "string".equalsIgnoreCase(bt.getSignOffImg()))
//                    bt.setSignOffImg(existing.getSignOffImg());
//            }
//
//            // -------- SIGN OFF + DURATION --------
//            if (bt.getSignOffImg() != null
//                    && !bt.getSignOffImg().isBlank()
//                    && !"string".equalsIgnoreCase(bt.getSignOffImg())) {
//
//                bt.setSignOff(currentTime.format(formatter));
//                bt.setStatus("SIGN OFF");
//
//                try {
//                    LocalDateTime signInTime =
//                            LocalDateTime.parse(bt.getSignIn(), formatter);
//
//                    Duration diff =
//                            Duration.between(signInTime, currentTime);
//
//                    long hours = diff.toHours();
//                    long minutes = diff.toMinutes() % 60;
//                    long seconds = diff.getSeconds() % 60;
//
//                    bt.setDuration(String.format("%02d:%02d:%02d",
//                            hours, minutes, seconds));
//
//                } catch (Exception e) {
//                    bt.setDuration("00:00:00");
//                }
//            }
//        }
//
//        // Final save (for both new & update)
//        bugTechnicianRepo.save(bt);
//
//        return ResponseEntity.ok(Map.of(
//                "message", "Saved",
//                "uuid", bt.getUuid(),
//                "signIn", bt.getSignIn() != null ? bt.getSignIn() : "-",
//                "signOff", bt.getSignOff() != null ? bt.getSignOff() : "-",
//                "duration", bt.getDuration() != null ? bt.getDuration() : "-"
//        ));
//    }
//}
//@GetMapping("/employees/pdf")
//public ResponseEntity<byte[]> downloadPdf() throws Exception {
//    byte[] pdf = employeeReportPdfService.generatePdf(
//            employeeRepository.findAll(),
//            bugTechnicianRepo.findAll()
//    );
//    return ResponseEntity.ok()
//            .header(HttpHeaders.CONTENT_DISPOSITION,
//                    "attachment; filename=employee_report.pdf")
//            .contentType(MediaType.APPLICATION_PDF)
//            .body(pdf);
//}
//    @DeleteMapping("/employees/delete/bulk")
//    public Map deleteBulkById(
//            @RequestBody String inputEncryptedString,
//            @RequestHeader Map<String, String> headerMap) {
//
//        return employeeService.deleteBulkById(inputEncryptedString, headerMap);
//    }
//@GetMapping("/download/pdf")
//public ResponseEntity<byte[]> downloadPdf() throws Exception {
//    byte[] pdf = employeeReportPdfService.generatePdf(
//            employeeRepository.findAll(),
//            bugTechnicianRepo.findAll()
//    );
//    return ResponseEntity.ok()
//            .header(HttpHeaders.CONTENT_DISPOSITION,
//                    "attachment; filename=employee_report.pdf")
//            .contentType(MediaType.APPLICATION_PDF)
//            .body(pdf);
//}





