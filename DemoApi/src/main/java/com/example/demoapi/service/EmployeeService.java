package com.example.demoapi.service;

import com.example.demoapi.entity.APIActionInput;
import com.example.demoapi.entity.APIRequestValidation;
import com.example.demoapi.entity.Employee;
import com.example.demoapi.repo.EmployeeRepository;
import com.example.demoapi.repo.UserRepository;
import com.example.demoapi.util.AppUtils;
import com.example.demoapi.util.ControllerUtils;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.itextpdf.text.Font;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.poi.ss.usermodel.*;

import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;

import java.util.Map;
import java.util.Optional;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.*;
import java.util.List;

@Service
public class EmployeeService {

    @Autowired
    private EmployeeRepository employeeRepository;


    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AppUtils appUtils;

    @Autowired
    private ControllerUtils controllerUtils;

    @Autowired
    private ErrorLogService errorLogService;

    @Autowired
    private APIRequestValidationService apiRequestValidationService;


    // ---------------------- GET ALL ----------------------
    public Map<String, Object> getAllEmployees(Map<String, String> headerMap) {
        try {
            APIRequestValidation apiRequestValidation = new APIRequestValidation();
            if (apiRequestValidation.isInvalid()) {
                return apiRequestValidation.getMap();
            }
            List<Employee> allEmployees = employeeRepository.findAll();
            return controllerUtils.successResponseList(allEmployees);
        } catch (Exception e) {
            errorLogService.saveErrorLog("EmployeeService/getAll", "", "", e.getMessage(), "server");
            return controllerUtils.failedResponse(e.getMessage());
        }
    }

    // ---------------------- GET BY ID ----------------------
    public Map<String, Object> getById(String inputEncryptedId, Map<String, String> headerMap) {
        try {

            APIRequestValidation requestValidation = apiRequestValidationService.requestValidation(headerMap);
            if (requestValidation.isInvalid()) {

                return requestValidation.getMap();
            }
            String inputDecryptedId = appUtils.decryptedString(inputEncryptedId);
            if (appUtils.isNull(inputDecryptedId)) {
                return controllerUtils.failedResponse("Invalid Id");
            } else {
                Optional<Employee> emp = employeeRepository.findById(inputDecryptedId);
                if (emp.isEmpty()) {
                    return controllerUtils.failedResponse("No Data Found");
                } else {
                    return controllerUtils.successResponse(emp);
                }

            }

        } catch (Exception e) {
            errorLogService.saveErrorLog("EmployeeService/getById", "", "", e.getMessage(), "server");
            return controllerUtils.failedResponse(e.getMessage());
        }

    }


    // ---------------------- ADD / UPDATE ----------------------
    public Map addUpdate(String inputEncryptedString, Map<String, String> headerMap) {
        try {
            ObjectMapper objectMapper = new ObjectMapper().configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES,
                    false);
            APIRequestValidation requestValidation = apiRequestValidationService.requestValidation(headerMap);

            if (requestValidation.isInvalid()) {
                return requestValidation.getMap();
            }

            String inputDecryptedString = appUtils.decryptedString(inputEncryptedString);

            if (appUtils.isNull(inputDecryptedString)) {
                return controllerUtils.failedResponse("Invalid Data");
            }
            Employee employee = objectMapper.readValue(inputDecryptedString, Employee.class);
            Employee empexist = employeeRepository.findByNameIgnoreCase(employee.getName());
            if (Objects.isNull(employee)) {
                return controllerUtils.failedResponse("Inavalid Object");
            } else if (appUtils.isNull(employee.getName())) {
                return controllerUtils.failedResponse("Inavalid Name");
            } else if (appUtils.isNull(employee.getEmail())) {
                return controllerUtils.failedResponse(" Email Not Found");
            }

            if (empexist == null) {
                if (appUtils.isNull(employee.getUuid())) {
                    employee.setUuid(appUtils.generateUUID());
                }
                if (appUtils.isNull(employee.getCreatedAt())) {
                    employee.setCreatedAt(appUtils.getCurrentDateTime());
                }
                employee.setName(employee.getName().trim());
                Employee empObj = employeeRepository.save(employee);
                return controllerUtils.successResponse(empObj);
            } else if (!appUtils.isNull(employee.getUuid()) && employee.getUuid().equals(empexist.getUuid())) {
                employee.setName(employee.getName().trim());
                Employee empObj = employeeRepository.save(employee);
                return controllerUtils.successResponse(empObj);
            } else {
                return controllerUtils.failedResponse("Inavalid Name");
            }

        } catch (Exception e) {
            errorLogService.saveErrorLog("EmployeeService/addUpdate", "", "", e.getMessage(), "server");
            return controllerUtils.failedResponse(e.getMessage());
        }

    }

    public Map actions(String inputEncryptedString, Map<String, String> headerMap) {

        try {
            ObjectMapper objectMapper = new ObjectMapper().configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES,
                    false);

            //---request validation---
            APIRequestValidation requestValidation = apiRequestValidationService.requestValidation(headerMap);

            if (requestValidation.isInvalid()) {
                return requestValidation.getMap();
            }
            //decrypt json--java obj
            String inputDecryptedString = appUtils.decryptedString(inputEncryptedString);


            if (appUtils.isNull(inputEncryptedString)) {
                return controllerUtils.failedResponse("Invalid Data");
            }

            APIActionInput apiActionInput = objectMapper.readValue(inputDecryptedString, APIActionInput.class);
            if (Objects.isNull(apiActionInput)) {
                return controllerUtils.failedResponse("Invalid object");
            } else if (apiActionInput.getUuids() == null || apiActionInput.getUuids().size() == 0) {
                return controllerUtils.failedResponse("Ids is empty");
            } else {

                employeeRepository.updateStatusForUuids(apiActionInput.getUuids(), apiActionInput.getStatus());

                return controllerUtils.successResponseList(apiActionInput.getUuids());

            }


        } catch (Exception e) {

            errorLogService.saveErrorLog("EmployeeService/actions", inputEncryptedString, "", e.getMessage(), "server");

            return controllerUtils.failedResponse("" + e.getMessage());
        }
    }


    public Map addBulkData(String inputEncryptedString, Map<String, String> headerMap) {
        try {

            ObjectMapper objectMapper = new ObjectMapper()
                    .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

            APIRequestValidation requestValidation =
                    apiRequestValidationService.requestValidation(headerMap);

            if (requestValidation.isInvalid()) {
                return requestValidation.getMap();
            }

            String inputDecryptedString = appUtils.decryptedString(inputEncryptedString);

            // Convert JSON string → List<Employee>
            List<Employee> employees = objectMapper.readValue(
                    inputDecryptedString,
                    new TypeReference<List<Employee>>() {
                    }
            );

            // Validation + default values
            for (Employee employee : employees) {
                if (Objects.isNull(employee)) {
                    return controllerUtils.failedResponse("Invalid Employee Object");
                }
                if (appUtils.isNull(employee.getName())) {
                    return controllerUtils.failedResponse("Name is empty");
                }
                if (appUtils.isNull(employee.getUuid())) {
                    return controllerUtils.failedResponse("ID is empty");
                } else {
                    if (appUtils.isNull(employee.getUuid())) {
                        employee.setUuid(appUtils.generateUUID());
                    }
                    if (appUtils.isNull(employee.getCreatedAt())) {
                        employee.setCreatedAt(appUtils.getCurrentDateTime());
                    }
                }
                Employee empObj = employeeRepository.save(employee);
            }
            return controllerUtils.successResponseList(employees);

        } catch (Exception e) {

            errorLogService.saveErrorLog(
                    "EmployeeService/addBulkData",
                    "List<Employee>",
                    "",
                    e.getMessage(),
                    "server"
            );

            return controllerUtils.failedResponse(e.getMessage());
        }
    }


    // ---------------------- SAMPLE EXCEL ----------------------
    public Map<String, Object> sampleEmployeeExcelFileDownload(HttpServletResponse response) {
        try {
            XSSFWorkbook workbook = new XSSFWorkbook();
            XSSFSheet sheet = workbook.createSheet("Employee Data");

            Row headerRow = sheet.createRow(0);
            headerRow.createCell(0).setCellValue("S.No");
            headerRow.createCell(1).setCellValue("Name");
            headerRow.createCell(2).setCellValue("Email");
            headerRow.createCell(3).setCellValue("Mobile");
            headerRow.createCell(4).setCellValue("Designation");
            headerRow.createCell(5).setCellValue("Department");
            headerRow.createCell(6).setCellValue("Active");

            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment; filename=SampleEmployeeExcelFile.xlsx");

            try (OutputStream outputStream = response.getOutputStream()) {
                workbook.write(outputStream);
                workbook.close();
            }

            return controllerUtils.successResponse("Excel generated successfully");
        } catch (Exception e) {
            errorLogService.saveErrorLog("EmployeeService/sampleEmployeeExcelFileDownload", "", "", e.getMessage(), "server");
            return controllerUtils.failedResponse(e.getMessage());
        }
    }

    // ---------------------- EXCEL UPLOAD ----------------------
    public Map uploadExcel(String Uuid, MultipartFile multiPartFile, Map<String, String> headerMap) {

        System.out.println("length of users=" + Uuid);
        if (multiPartFile == null) {
            return controllerUtils.failedResponse("File is empty");
        } else {
            String fileName = multiPartFile.getOriginalFilename();
            if (fileName != null ||
                    (fileName.endsWith(".xlsx") || fileName.endsWith(".XLSX")
                            || fileName.endsWith(".xls") || fileName.endsWith(".XLS"))) {

                List<Employee> finalEmployees = new ArrayList<>();
                try {
                    APIRequestValidation requestValidation =
                            apiRequestValidationService.requestValidation(headerMap);
                    if (requestValidation.isInvalid()) {
                        return requestValidation.getMap();
                    }
                    if (appUtils.isNull(Uuid)) {
                        return controllerUtils.failedResponse("Invalid Employee Object");
                    }
                    Optional<Employee> emp = employeeRepository.findByUuid(Uuid);
                    if (emp.isEmpty()) {
                        return controllerUtils.failedResponse("Employee not found");
                    }

                    Workbook workbook = new XSSFWorkbook(multiPartFile.getInputStream());
                    Sheet sheet = workbook.getSheetAt(0);

                    List<Employee> employeeList = extractEmployeesFromExcel(sheet);
                    System.out.println("length of Employees=" + employeeList.size());
                    System.out.println("length of Employees=" + Uuid);

                    for (Employee existingemployee : employeeList) {
                        Employee employee = employeeRepository.findByNameIgnoreCase(existingemployee.getName());
                        if (existingemployee == null && appUtils.isNull(existingemployee.getName()) && !Objects.isNull(employee)) {
                            continue;
                        }
                        if (existingemployee.getUuid() == null || existingemployee.getUuid().isEmpty()) {
                            existingemployee.setUuid(appUtils.generateUUID());
                        }

                        existingemployee.setCreatedBy(Uuid);
                        existingemployee.setStatus(1);
                        finalEmployees.add(existingemployee);
                    }
                    System.out.println("Final length of Employees=" + finalEmployees.size());
                    System.out.println(finalEmployees);
                    employeeRepository.saveAll(finalEmployees);
                } catch (Exception e) {
                    return controllerUtils.failedResponse("Error: " + e.getMessage());
                }
                return controllerUtils.successResponse(finalEmployees);
            } else {
                return controllerUtils.failedResponse("Invalid file format");
            }
        }
    }


    private List<Employee> extractEmployeesFromExcel(Sheet employeesheet) {

        List<Employee> list = new ArrayList<>();

        ArrayList<Row> allRows = new ArrayList<>();
        HashMap<Integer, String> headerListMap = new HashMap<>();

        employeesheet.iterator().forEachRemaining(allRows::add);

        // ---------- HEADER INDEX MAP ----------
        if (!allRows.isEmpty()) {
            Row headerRow = allRows.get(0);
            Iterator<Cell> cellIterator = headerRow.cellIterator();

            while (cellIterator.hasNext()) {
                Cell cell = cellIterator.next();
                String headerName = cell.toString();
                headerListMap.put(cell.getColumnIndex(), headerName);
            }
        }

        // ---------- DATA ROWS ----------
        for (int i = 1; i < allRows.size(); i++) {

            Row rowData = allRows.get(i);
            Employee empObjModel = new Employee();

            Iterator<Cell> cellIterator = rowData.cellIterator();

            while (cellIterator.hasNext()) {

                Cell cellData = cellIterator.next();
                int indexPos = cellData.getColumnIndex();

                String columnName = headerListMap.get(indexPos)
                        .replaceAll("[\\.\\s&/]", "");

                String cellStr = cellData.toString();

                if (cellStr.isEmpty()) {
                    continue;
                }
                if ("Name".equalsIgnoreCase(columnName)) {
                    empObjModel.setName(cellStr);
                } else if ("Email".equalsIgnoreCase(columnName)) {
                    empObjModel.setEmail(cellStr);
                }  else if ("Mobile".equalsIgnoreCase(columnName)) {
                    String mobile = "";
                    if (cellData.getCellType() == CellType.NUMERIC) {
                        mobile = String.valueOf((long) cellData.getNumericCellValue());
                    } else if (cellData.getCellType() == CellType.STRING) {
                        mobile = cellData.getStringCellValue().trim();
                    }
                    empObjModel.setMobile(mobile);
                }

                else if ("Department".equalsIgnoreCase(columnName)) {
                    empObjModel.setDepartment(cellData.toString().trim());
                }
                else if ("Designation".equalsIgnoreCase(columnName)) {
                    empObjModel.setDesignation(cellData.toString().trim());
                }
                empObjModel.setUuid(appUtils.generateUUID());
                empObjModel.setCreatedAt(appUtils.getCurrentDateTime());

            }

            list.add(empObjModel);
        }

        return list;
    }


    // ---------------------- DELETE ----------------------
    public Map deleteByIds(String inputEncryptedString, Map<String, String> headerMap) {
        try {
            ObjectMapper objectMapper = new ObjectMapper().configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
            APIRequestValidation requestValidation = apiRequestValidationService.requestValidation(headerMap);
            if (requestValidation.isInvalid()) {
                return requestValidation.getMap();
            }
            String inputDecryptedString = appUtils.decryptedString(inputEncryptedString);
            if (appUtils.isNull(inputDecryptedString)) {
                return controllerUtils.failedResponse("Invalid Data");
            }
            List<String> ide = objectMapper.readValue(inputDecryptedString, new TypeReference<List<String>>() {
            });
            employeeRepository.deleteByUuidIn(ide);
            return controllerUtils.successResponseEmptyData("successfully deleted");
        } catch (Exception e) {
            String inputDecryptedString = appUtils.decryptedString(inputEncryptedString);
            errorLogService.saveErrorLog("EmployeeService/deleteByIds", inputDecryptedString, "", e.getMessage(), "server");
            return controllerUtils.failedResponse(e.getMessage());
        }
    }

    // ---------------------- PDF DOWNLOAD ----------------------
    public void downloadPdf(HttpServletResponse response, Map<String, String> headerMap) {
        try {
            response.setContentType("application/pdf");
            response.setHeader("Content-Disposition", "attachment; filename=employees.pdf");

            List<Employee> employees = employeeRepository.findAll();

            Document document = new Document(PageSize.A4);
            PdfWriter.getInstance(document, response.getOutputStream());
            document.open();

            Font titleFont = new Font(Font.FontFamily.HELVETICA, 16, Font.BOLD);
            Paragraph title = new Paragraph("Employee PDF Report", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(20);
            document.add(title);

            PdfPTable table = new PdfPTable(7);
            table.setWidthPercentage(100);
            table.setSpacingBefore(10f);
            table.setSpacingAfter(10f);

            addHeader(table, "S.No");
            addHeader(table, "Name");
            addHeader(table, "Email");
            addHeader(table, "Mobile");
            addHeader(table, "Designation");
            addHeader(table, "Department");
            addHeader(table, "Active");

            int serial = 1;
            for (Employee emp : employees) {
                table.addCell(String.valueOf(serial++));
                table.addCell(emp.getName() != null ? emp.getName() : "");
                table.addCell(emp.getEmail() != null ? emp.getEmail() : "");
                table.addCell(emp.getMobile() != null ? emp.getMobile() : "");
                table.addCell(emp.getDesignation() != null ? emp.getDesignation() : "");
                table.addCell(emp.getDepartment() != null ? emp.getDepartment() : "");
                table.addCell(Boolean.TRUE.equals(emp.getActive()) ? "Yes" : "No");
            }

            document.add(table);
            document.close();

        } catch (Exception e) {
            throw new RuntimeException("Error generating PDF: " + e.getMessage());
        }
    }

    private void addHeader(PdfPTable table, String headerTitle) {
        Font font = new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD);
        PdfPCell header = new PdfPCell(new Phrase(headerTitle, font));
        header.setHorizontalAlignment(Element.ALIGN_CENTER);
        header.setBackgroundColor(BaseColor.LIGHT_GRAY);
        header.setPadding(5);
        table.addCell(header);
    }

    // ---------------------- DATA REPORT WITH PAGINATION ----------------------
    public Map employeeDataReport(String inputEncryptedString, Map<String, String> headerMap) {
        try {
            ObjectMapper objectMapper = new ObjectMapper().configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
            APIRequestValidation requestValidation =
                    apiRequestValidationService.requestValidation(headerMap);

            if (requestValidation.isInvalid()) {
                return requestValidation.getMap();
            }
            //  encrypt-decrypt
            String inputDecryptedString = appUtils.decryptedString(inputEncryptedString);
            APIActionInput input = objectMapper.readValue(inputDecryptedString, APIActionInput.class);

            if (input.getName() == null || input.getName().isBlank()) {
                input.setName(null);
            }
            if (input.getUuids() == null || input.getUuids().isEmpty()) {
                input.setUuids(null);
            }
            if (input.getPage() > 0) {
                input.setPage(input.getPage() - 1);
            }

            Pageable pageable = PageRequest.of(input.getPage(), input.getSize());

            Page<Map> employeePage = employeeRepository.findDataReport(input.getName(), input.getUuids(), pageable);

            if (employeePage == null || employeePage.isEmpty()) {
                return controllerUtils.successResponseEmptyData("No employees found");
            }
            Map<String, Object> employeeMap = new HashMap<>();
            employeeMap.put("data", employeePage);
            employeeMap.put("currentPage", employeePage.getNumber() + 1);
            employeeMap.put("totalPages", employeePage.getTotalPages());
            employeeMap.put("totalRecords", employeePage.getTotalElements());
            if (employeePage.getNumber() + 1 > employeePage.getTotalPages()) {
                return controllerUtils.failedResponse("Page number exceeds ");
            }
            return controllerUtils.successResponse(employeeMap);

        } catch (Exception e) {
            String inputDecryptedString = appUtils.decryptedString(inputEncryptedString);
            errorLogService.saveErrorLog("EmployeeService/employeePage", "inputDecryptedString", "", e.getMessage(), "server");
            return controllerUtils.failedResponse("" + e.getMessage());
        }
    }
}
//    public void deleteByUuidIn(List<String> uuids) {
//        int deletedCount = employeeRepository.deleteByUuidIn(uuids);
//        System.out.println("Deleted rows: " + deletedCount);
//    }
//}


//                        // ================= FETCH DATA =================
//                        Page<Employee> employeePage;
//                        if (input.getIds() != null && !input.getIds().isEmpty()) {
//                            employeePage = employeeRepository.findByUuidsIn(input.getIds(), pageable);
//                        } else {
//                            employeePage = employeeRepository.findByNameContainingIgnoreCase(input.getName(), pageable);
//                        }
//
//                        if (employeePage.isEmpty()) {
//                            return controllerUtils.failedResponse("No Data Found");
//                        }
//
//                        // ================= MAP TO DTO =================
//                        List<EmployeeReportDto> employeeDtoList = employeePage.getContent()
//                                .stream()
//                                .map(emp -> {
//                                    EmployeeReportDto dto = new EmployeeReportDto();
//                                    dto.setId(Long.valueOf(emp.getId()));
//                                    dto.setUuid(emp.getUuid());
//                                    dto.setName(emp.getName());
//                                    dto.setEmail(emp.getEmail());
//                                    dto.setMobile(emp.getMobile());
//                                    dto.setDesignation(emp.getDesignation());
//                                    dto.setDepartment(emp.getDepartment());
//                                    dto.setActive(emp.isActive());
//                                dto.setCreatedAt(emp.getCreatedAt() != null ? appUtils.convertDateToString(LocalDateTime.parse((emp.getCreatedAt()))) : null);
//                                dto.setUpdatedAt(emp.getUpdatedAt() != null ? appUtils.convertDateToString(LocalDateTime.parse((emp.getUpdatedAt()))) : null);
//                                    return dto;
//                                }).toList();
//
//                        // ================= WRAP PAGINATION =================
//                        DataReportResponse<EmployeeReportDto> reportResponse = new DataReportResponse<>();
//                        reportResponse.setData(employeeDtoList);
//                        reportResponse.setTotalRecords(employeePage.getTotalElements());
//                        reportResponse.setTotalPages(employeePage.getTotalPages());
//                        reportResponse.setCurrentPage(employeePage.getNumber() + 1);
//
//                        // ================= WRAP FINAL API RESPONSE =================
//                        ApiResponse<DataReportResponse<EmployeeReportDto>> finalResponse = new ApiResponse<>();
//                        finalResponse.setMssg("Success");
//                        finalResponse.setStatus(1);
//                        finalResponse.setContent(reportResponse);
//
//                        // ================= RETURN AS MAP =================
//                        return new ObjectMapper().convertValue(finalResponse, Map.class);
//
//                    } catch (Exception e) {
//                        errorLogService.saveErrorLog(
//                                "EmployeeService/employeeDataReport",
//                                input != null ? (input.getIds() != null ? input.getIds().toString() : input.getName()) : "",
//                                "",
//                                e.getMessage(),
//                                "server"
//                        );
//                        return controllerUtils.failedResponse("Error: " + e.getMessage());
//                    }
//                }
//
//
//            }
//


//    public Map<String, Object> uploadExcel(MultipartFile file, Map<String, String> headerMap) {
//        try {
//            List<Employee> employeesToSave = new ArrayList<>();
//            List<Map<String, Object>> responseList = new ArrayList<>();
//
//            XSSFWorkbook workbook = new XSSFWorkbook(file.getInputStream());
//            XSSFSheet sheet = workbook.getSheetAt(0);
//
//            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
//                Row row = sheet.getRow(i);
//                if (row == null) continue;
//
//                String name = getCellValueAsString(row.getCell(0));
//                String email = getCellValueAsString(row.getCell(1));
//                String mobile = getCellValueAsString(row.getCell(2));
//                String designation = getCellValueAsString(row.getCell(3));
//                String department = getCellValueAsString(row.getCell(4));
//                String activeVal = getCellValueAsString(row.getCell(5));
//
//                if (name.isBlank() || email.isBlank()) continue;
//
//                boolean active = "yes".equalsIgnoreCase(activeVal) || "true".equalsIgnoreCase(activeVal);
//
//                List<Employee> existingEmps = employeeRepository.findAllByEmail(email);
//
//                if (!existingEmps.isEmpty()) {
//                    for (Employee existingEmp : existingEmps) {
//                        existingEmp.setName(name);
//                        existingEmp.setMobile(mobile);
//                        existingEmp.setDesignation(designation);
//                        existingEmp.setDepartment(department);
//                        existingEmp.setActive(active);
//                        existingEmp.setUpdatedAt(LocalDateTime.now());
//                        employeesToSave.add(existingEmp);
//                    }
//                } else {
//                    Employee emp = new Employee();
//                    emp.setUuid(appUtils.generateUUID());
//                    emp.setName(name);
//                    emp.setEmail(email);
//                    emp.setMobile(mobile);
//                    emp.setDesignation(designation);
//                    emp.setDepartment(department);
//                    emp.setActive(active);
//                    emp.setCreatedAt(LocalDateTime.now());
//                    emp.setUpdatedAt(LocalDateTime.now());
//                    employeesToSave.add(emp);
//                }
//            }
//
//            workbook.close();
//
//            List<Employee> savedEmployees = employeeRepository.saveAll(employeesToSave);
//
//            // 🔹 Convert entity → response format
//            for (Employee emp : savedEmployees) {
//                Map<String, Object> empMap = new HashMap<>();
//                empMap.put("id", emp.getId());
//                empMap.put("uuid", emp.getUuid());
//                empMap.put("name", emp.getName());
//                empMap.put("email", emp.getEmail());
//                empMap.put("mobile", emp.getMobile());
//                empMap.put("designation", emp.getDesignation());
//                empMap.put("department", emp.getDepartment());
//                empMap.put("active", emp.isActive());
//                empMap.put("createdAt", emp.getCreatedAt());
//                empMap.put("updatedAt", emp.getUpdatedAt());
//                responseList.add(empMap);
//            }
//
//            return Map.of(
//                    "status", 1,
//                    "mssg", "Excel Uploaded Successfully",
//                    "totalRecords", responseList.size(),
//                    "content", responseList
//            );
//
//        } catch (Exception e) {
//            e.printStackTrace();
//            return Map.of(
//                    "status", 0,
//                    "mssg", "Failed to upload Excel",
//                    "error", e.getMessage()
//            );
//        }
//    }



//
//    public Map<String, Object> employeeDataReport(APIActionInput input) {
//        try {
//            if (input == null ||
//                    ((input.getIds() == null || input.getIds().isEmpty())
//                            && (input.getName() == null || input.getName().isBlank()))) {
//                return controllerUtils.failedResponse("No search criteria provided");
//            }
//
//            int page = (input.getPage() != null && input.getPage() > 0) ? input.getPage() - 1 : 0;
//            int size = (input.getSize() != null && input.getSize() > 0) ? input.getSize() : 10;
//            Pageable pageable = PageRequest.of(page, size);
//
//            Page<Employee> employeePage;
//
//            // --- Search by UUIDs if provided ---
//            if (input.getIds() != null && !input.getIds().isEmpty()) {
//                employeePage = employeeRepository.findByUuidsIn(input.getIds(), pageable);
//
//                // --- Search by name if provided ---
//            } else {
//                employeePage = employeeRepository.findByNameContainingIgnoreCase(input.getName(), pageable);
//            }
//
//            if (employeePage.isEmpty()) {
//                return controllerUtils.failedResponse("No Data Found");
//            }
//
//            // --- Format employees for response ---
//            List<Map<String, Object>> formattedEmployees = new ArrayList<>();
//            for (Employee emp : employeePage.getContent()) {
//                Map<String, Object> empMap = new HashMap<>();
//                empMap.put("id", emp.getId());
//                empMap.put("uuid", emp.getUuid());
//                empMap.put("name", emp.getName());
//                empMap.put("email", emp.getEmail());
//                empMap.put("mobile", emp.getMobile());
//                empMap.put("designation", emp.getDesignation());
//                empMap.put("department", emp.getDepartment());
//                empMap.put("active", emp.isActive());
//                empMap.put("createdAt",
//                        emp.getCreatedAt() != null ? appUtils.convertDateToString(emp.getCreatedAt()) : null);
//                empMap.put("updatedAt",
//                        emp.getUpdatedAt() != null ? appUtils.convertDateToString(emp.getUpdatedAt()) : null);
//                formattedEmployees.add(empMap);
//            }
//
//            // --- Pagination info ---
//            Map<String, Object> pagination = new HashMap<>();
//            pagination.put("pageNumber", employeePage.getNumber() + 1);
//            pagination.put("pageSize", employeePage.getSize());
//            pagination.put("totalElements", employeePage.getTotalElements());
//            pagination.put("totalPages", employeePage.getTotalPages());
//            pagination.put("elementsOnPage", employeePage.getNumberOfElements());
//
//            // --- Final response ---
//            Map<String, Object> responseMap = new HashMap<>();
//            responseMap.put("status", 1);
//            responseMap.put("mssg", "Success");
//            responseMap.put("content", formattedEmployees);
//            responseMap.put("pagination", pagination);
//
//            return responseMap;
//
//        } catch (Exception e) {
//            errorLogService.saveErrorLog(
//                    "EmployeeService/employeeDataReport",
//                    input != null ? (input.getIds() != null ? input.getIds().toString() : input.getName()) : "",
//                    "",
//                    e.getMessage(),
//                    "server"
//            );
//            return controllerUtils.failedResponse("Error: " + e.getMessage());
//        }
//    }

//    public Map<String, Object> employeeDataReport(APIActionInput input) {
//
//        try {
//            // ================= API VALIDATION =================
//            if (input == null) {
//                return controllerUtils.failedResponse("Request body missing");
//            }
//
//            if ((input.getIds() == null || input.getIds().isEmpty())
//                    && (input.getName() == null || input.getName().isBlank())) {
//                return controllerUtils.failedResponse("No search criteria provided");
//            }
//
//            // ================= DECRYPT INPUT =================
//            List<String> decryptedIds = null;
//            String decryptedName = null;
//
//            if (input.getIds() != null && !input.getIds().isEmpty()) {
//                decryptedIds = new ArrayList<>();
//                for (String id : input.getIds()) {
//                    try {
//                        decryptedIds.add(cryptoUtil.decrypt(id));
//                    } catch (Exception ignore) {
//                        decryptedIds.add(id); // already plain
//                    }
//                }
//
//            }
//            if (input.getName() != null && !input.getName().isBlank()) {
//                decryptedName = input.getName();
//                try {
//                    decryptedName = cryptoUtil.decrypt(input.getName());
//                } catch (Exception ignore) {
//                    // value is plain text, use as-is
//                }
//            }
//
//
//            int page = (input.getPage() != null && input.getPage() > 0)
//                    ? input.getPage() - 1 : 0;
//            int size = (input.getSize() != null && input.getSize() > 0)
//                    ? input.getSize() : 10;
//
//            Pageable pageable = PageRequest.of(page, size);
//
//            // ================= BUSINESS LOGIC =================
//            Page<Employee> employeePage;
//
//            if (decryptedIds != null && !decryptedIds.isEmpty()) {
//                employeePage = employeeRepository
//                        .findByUuidsIn(decryptedIds, pageable);
//            } else {
//                employeePage = employeeRepository
//                        .findByNameContainingIgnoreCase(decryptedName, pageable);
//            }
//
//            if (employeePage.isEmpty()) {
//                return controllerUtils.failedResponse("No Data Found");
//            }
//
//            // ================= FORMAT RESPONSE =================
//            List<Map<String, Object>> encryptedEmployees = new ArrayList<>();
//
//            for (Employee emp : employeePage.getContent()) {
//                Map<String, Object> empMap = new HashMap<>();
//                empMap.put("id", cryptoUtil.encrypt(String.valueOf(emp.getId())));
//                empMap.put("uuid", cryptoUtil.encrypt(emp.getUuid()));
//                empMap.put("name", cryptoUtil.encrypt(emp.getName()));
//                empMap.put("email", cryptoUtil.encrypt(emp.getEmail()));
//                empMap.put("mobile", cryptoUtil.encrypt(emp.getMobile()));
//                empMap.put("designation", cryptoUtil.encrypt(emp.getDesignation()));
//                empMap.put("department", cryptoUtil.encrypt(emp.getDepartment()));
//                empMap.put("active", emp.isActive());
//
//                encryptedEmployees.add(empMap);
//            }
//
//            Map<String, Object> pagination = new HashMap<>();
//            pagination.put("pageNumber", employeePage.getNumber() + 1);
//            pagination.put("pageSize", employeePage.getSize());
//            pagination.put("totalElements", employeePage.getTotalElements());
//            pagination.put("totalPages", employeePage.getTotalPages());
//
//            // ================= FINAL RESPONSE =================
//            Map<String, Object> response = new HashMap<>();
//            response.put("status", 1);
//            response.put("mssg", "Success");
//            response.put("content", encryptedEmployees);
//            response.put("pagination", pagination);
//
//            return response;
//
//        } catch (Exception e) {
//            errorLogService.saveErrorLog(
//                    "EmployeeService/employeeDataReport",
//                    "ENCRYPTED_INPUT",
//                    "",
//                    e.getMessage(),
//                    "server"
//            );
//            e.printStackTrace();
//            return controllerUtils.failedResponse(e.getMessage());
//
//        }
//    }

    //    public Map<String, Object> employeeDataReport(APIActionInput input) {
//        try {
//            if (input == null || input.getIds() == null || input.getIds().isEmpty()) {
//                return controllerUtils.failedResponse("No employee IDs provided");
//            }
//
//            int page = (input.getPage() != null && input.getPage() > 0)
//                    ? input.getPage() - 1 : 0;
//
//            int size = (input.getSize() != null && input.getSize() > 0)
//                    ? input.getSize() : 10;
//
//            Pageable pageable = PageRequest.of(page, size);
//
//            Page<Employee> employeePage =
//                    employeeRepository.findByUuidsIn(input.getIds(), pageable);
//
//            if (employeePage.isEmpty()) {
//                return controllerUtils.failedResponse("No Data Found");
//            }
//
//            List<Map<String, Object>> formattedEmployees = new ArrayList<>();
//
//            for (Employee emp : employeePage.getContent()) {
//                Map<String, Object> empMap = new HashMap<>();
//                empMap.put("id", emp.getId());
//                empMap.put("uuid", emp.getUuid());
//                empMap.put("name", emp.getName());
//                empMap.put("email", emp.getEmail());
//                empMap.put("mobile", emp.getMobile());
//                empMap.put("designation", emp.getDesignation());
//                empMap.put("department", emp.getDepartment());
//                empMap.put("active", emp.isActive());
//                empMap.put("createdAt",
//                        emp.getCreatedAt() != null ? appUtils.convertDateToString(emp.getCreatedAt()) : null);
//                empMap.put("updatedAt",
//                        emp.getUpdatedAt() != null ? appUtils.convertDateToString(emp.getUpdatedAt()) : null);
//
//                formattedEmployees.add(empMap);
//            }
//
//            Map<String, Object> pagination = new HashMap<>();
//            pagination.put("pageNumber", employeePage.getNumber() + 1);
//            pagination.put("pageSize", employeePage.getSize());
//            pagination.put("totalElements", employeePage.getTotalElements());
//            pagination.put("totalPages", employeePage.getTotalPages());
//            pagination.put("elementsOnPage", employeePage.getNumberOfElements());
//
//            Map<String, Object> responseMap = new HashMap<>();
//            responseMap.put("status", 1);
//            responseMap.put("mssg", "Success");
//            responseMap.put("content", formattedEmployees);
//            responseMap.put("pagination", pagination);
//
//            return responseMap;
//
//        } catch (Exception e) {
//            errorLogService.saveErrorLog(
//                    "EmployeeService/employeeDataReport",
//                    input != null ? input.getIds().toString() : "",
//                    "",
//                    e.getMessage(),
//                    "server"
//            );
//            return controllerUtils.failedResponse("Error: " + e.getMessage());
//        }
//    }
//    private String getCellValueAsString(Cell cell) {
//
//        if (cell == null) return null;
//
//        switch (cell.getCellType()) {
//
//            case STRING:
//                return cell.getStringCellValue().trim();
//
//            case NUMERIC:
//                if (DateUtil.isCellDateFormatted(cell)) {
//                    return new SimpleDateFormat("yyyy-MM-dd")
//                            .format(cell.getDateCellValue());
//                }
//                return String.valueOf((long) cell.getNumericCellValue());
//
//            case BOOLEAN:
//                return String.valueOf(cell.getBooleanCellValue());
//
//            case FORMULA:
//                return cell.getCellFormula();
//
//            default:
//                return "";
//        }
//    }

//    @Transactional
//    public Map deleteBulkById(String inputEncryptedString, Map<String, String> headerMap) {
//        try {
//            ObjectMapper objectMapper = new ObjectMapper()
//                    .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
//
//            APIRequestValidation requestValidation =
//                    apiRequestValidationService.requestValidation(headerMap);
//
//            if (requestValidation.isInvalid()) {
//                return requestValidation.getMap();
//            }
//
//            String inputDecryptedString = appUtils.decryptedString(inputEncryptedString);
//
//            if (appUtils.isNull(inputDecryptedString)) {
//                return controllerUtils.failedResponse("Invalid Data");
//            }
//
//            APIActionInput apiActionInput =
//                    objectMapper.readValue(inputDecryptedString, APIActionInput.class);
//
//            if (apiActionInput == null
//                    || apiActionInput.getIds() == null
//                    || apiActionInput.getIds().isEmpty()) {
//                return controllerUtils.failedResponse("Ids is empty");
//            }
//
//            // Convert ids
//            List<Long> employeeIds = apiActionInput.getIds()
//                    .stream()
//                    .map(Long::valueOf)
//                    .toList();
//
//            // FETCH before delete
//            List<Employee> employeesToDelete =
//                    employeeRepository.findByIdIn(employeeIds);
//
//            if (employeesToDelete.isEmpty()) {
//                return controllerUtils.failedResponse("No employees found to delete");
//            }
//
//            //  DELETE
//            employeeRepository.deleteByIdIn(employeeIds);
//
//            //  Prepare response data
//            List<Long> deletedIds = employeesToDelete
//                    .stream()
//                    .map(Employee::getId)
//                    .toList();
//
//            Map<String, Object> response = new HashMap<>();
//            response.put("status", 1);
//            response.put("mssg", "Employees deleted successfully");
//            response.put("deletedCount", deletedIds.size());
//            response.put("deletedIds", deletedIds);
//            response.put("deletedData", employeesToDelete); // optional
//
//            return response;
//
//        } catch (Exception e) {
//            errorLogService.saveErrorLog(
//                    "EmployeeService/deleteBulkById",
//                    inputEncryptedString,
//                    "",
//                    e.getMessage(),
//                    "server"
//            );
//            return controllerUtils.failedResponse("" + e.getMessage());
//        }
//    }



//}