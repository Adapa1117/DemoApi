package com.example.demoapi.service;

import com.example.demoapi.entity.Employee;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.ss.util.CellRangeAddress;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class EmployeeReportExcelService {

    public byte[] generateExcel(List<Employee> employees) throws Exception {

        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Employee Report");

        int rowNum = 0;

        // ================= ROW 0 : TITLE + COMPANY =================
        Row row0 = sheet.createRow(rowNum++);
        row0.createCell(0).setCellValue("EMPLOYEE DATA REPORT");
        row0.createCell(6).setCellValue("MindCoin Services Pvt. Ltd.");

        sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 4));// mergecells for proper alignment
        sheet.addMergedRegion(new CellRangeAddress(0, 0, 6, 7));

        // ================= ROW 1 : SUB HEADERS =================
        Row row1 = sheet.createRow(rowNum++);
        row1.createCell(0).setCellValue("EMPLOYEE DETAILS");
        row1.createCell(6).setCellValue("STATUS DETAILS");

        sheet.addMergedRegion(new CellRangeAddress(1, 1, 0, 5));
        sheet.addMergedRegion(new CellRangeAddress(1, 1, 6, 7));

        // ================= ROW 2 : COLUMN HEADERS =================
        Row headerRow = sheet.createRow(rowNum++);

        String[] headers = {
                "S.No", "Name", "Email", "Mobile",
                "Designation", "Department",
                "Status", "Created Date"
        };

        for (int i = 0; i < headers.length; i++) {
            headerRow.createCell(i).setCellValue(headers[i]);
        }

        // ================= SPLIT ACTIVE / INACTIVE =================
        List<Employee> activeList = employees.stream()
                .filter(e -> Boolean.TRUE.equals(e.getActive()))
                .toList();

        List<Employee> inactiveList = employees.stream()
                .filter(e -> Boolean.FALSE.equals(e.getActive()))
                .toList();

        int sno = 1;

        // ================= SCH - 1 : ACTIVE =================
        Row sch1Row = sheet.createRow(rowNum++);
        sch1Row.createCell(0).setCellValue("SCH - 1 : ACTIVE EMPLOYEES");
        sheet.addMergedRegion(new CellRangeAddress(rowNum - 1, rowNum - 1, 0, 7));

        Set<String> activeDesignations = new HashSet<>();
        Set<String> activeDepartments = new HashSet<>();

        for (Employee e : activeList) {
            Row row = sheet.createRow(rowNum++);

            row.createCell(0).setCellValue(sno++);
            row.createCell(1).setCellValue(e.getName());
            row.createCell(2).setCellValue(e.getEmail());
            row.createCell(3).setCellValue(e.getMobile());
            row.createCell(4).setCellValue(e.getDesignation());
            row.createCell(5).setCellValue(e.getDepartment());
            row.createCell(6).setCellValue("ACTIVE");
            row.createCell(7).setCellValue(
                    e.getCreatedAt() != null ? e.getCreatedAt().toString() : ""
            );

            if (e.getDesignation() != null) activeDesignations.add(e.getDesignation());
            if (e.getDepartment() != null) activeDepartments.add(e.getDepartment());
        }

        // ----- SCH 1 TOTAL -----
        Row sch1Total = sheet.createRow(rowNum++);
        sch1Total.createCell(0).setCellValue("TOTAL - SCH 1");
        sch1Total.createCell(4).setCellValue(activeDesignations.size());
        sch1Total.createCell(5).setCellValue(activeDepartments.size());
        sch1Total.createCell(6).setCellValue(activeList.size());

        sheet.addMergedRegion(new CellRangeAddress(rowNum - 1, rowNum - 1, 0, 3));

        // ================= SCH - 2 : INACTIVE =================
        Row sch2Row = sheet.createRow(rowNum++);
        sch2Row.createCell(0).setCellValue("SCH - 2 : INACTIVE EMPLOYEES");
        sheet.addMergedRegion(new CellRangeAddress(rowNum - 1, rowNum - 1, 0, 7));

        Set<String> inactiveDesignations = new HashSet<>();
        Set<String> inactiveDepartments = new HashSet<>();

        for (Employee e : inactiveList) {
            Row row = sheet.createRow(rowNum++);

            row.createCell(0).setCellValue(sno++);
            row.createCell(1).setCellValue(e.getName());
            row.createCell(2).setCellValue(e.getEmail());
            row.createCell(3).setCellValue(e.getMobile());
            row.createCell(4).setCellValue(e.getDesignation());
            row.createCell(5).setCellValue(e.getDepartment());
            row.createCell(6).setCellValue("INACTIVE");
            row.createCell(7).setCellValue(
                    e.getCreatedAt() != null ? e.getCreatedAt().toString() : ""
            );

            if (e.getDesignation() != null) inactiveDesignations.add(e.getDesignation());
            if (e.getDepartment() != null) inactiveDepartments.add(e.getDepartment());
        }

        // ----- SCH 2 TOTAL -----
        Row sch2Total = sheet.createRow(rowNum++);
        sch2Total.createCell(0).setCellValue("TOTAL - SCH 2");
        sch2Total.createCell(4).setCellValue(inactiveDesignations.size());
        sch2Total.createCell(5).setCellValue(inactiveDepartments.size());
        sch2Total.createCell(6).setCellValue(inactiveList.size());

        sheet.addMergedRegion(new CellRangeAddress(rowNum - 1, rowNum - 1, 0, 3));

        // ================= GRAND TOTAL =================
        Set<String> allDesignations = new HashSet<>();
        Set<String> allDepartments = new HashSet<>();

        for (Employee e : employees) {
            if (e.getDesignation() != null) allDesignations.add(e.getDesignation());
            if (e.getDepartment() != null) allDepartments.add(e.getDepartment());
        }

        Row grandTotal = sheet.createRow(rowNum++);
        grandTotal.createCell(0).setCellValue("GRAND TOTAL");
        grandTotal.createCell(4).setCellValue(allDesignations.size());
        grandTotal.createCell(5).setCellValue(allDepartments.size());
        grandTotal.createCell(6).setCellValue(employees.size());

        sheet.addMergedRegion(new CellRangeAddress(rowNum - 1, rowNum - 1, 0, 3));

        // ================= OUTPUT =================
        for (int i = 0; i < 8; i++) {
            sheet.autoSizeColumn(i);
        }

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        workbook.write(out);
        workbook.close();

        return out.toByteArray();
    }
}
//Workbook = Design
// ByteArray = Actual file data
//ResponseEntity = Sends file to browser
//
//import com.example.demoapi.entity.Employee;
//import org.apache.poi.ss.usermodel.*;
//import org.apache.poi.xssf.usermodel.XSSFWorkbook;
//import org.apache.poi.ss.util.CellRangeAddress;
//import org.springframework.stereotype.Service;
//
//import java.io.ByteArrayOutputStream;
//import java.util.List;
//
//@Service
//public class EmployeeReportExcelService {
//    public byte[] generateExcel(List<Employee> employees) throws Exception {
//
//        Workbook workbook = new XSSFWorkbook();
//        Sheet sheet = workbook.createSheet("Employee Report");
//
//        int rowNum = 0;
//
//        // ===== STYLES =====
//        CellStyle titleStyle = workbook.createCellStyle();
//        Font titleFont = workbook.createFont();
//        titleFont.setBold(true);
//        titleFont.setFontHeightInPoints((short) 14);
//        titleStyle.setFont(titleFont);
//        titleStyle.setAlignment(HorizontalAlignment.CENTER);
//
//        CellStyle metaStyle = workbook.createCellStyle();
//        Font metaFont = workbook.createFont();
//        metaFont.setFontHeightInPoints((short) 9);
//        metaStyle.setFont(metaFont);
//
//        CellStyle groupHeaderStyle = workbook.createCellStyle();
//        Font groupFont = workbook.createFont();
//        groupFont.setBold(true);
//        groupFont.setColor(IndexedColors.WHITE.getIndex());
//        groupHeaderStyle.setFont(groupFont);
//        groupHeaderStyle.setAlignment(HorizontalAlignment.CENTER);
//        groupHeaderStyle.setFillForegroundColor(IndexedColors.ORANGE.getIndex());
//        groupHeaderStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
//
//        CellStyle statusHeaderStyle = workbook.createCellStyle();
//        statusHeaderStyle.cloneStyleFrom(groupHeaderStyle);
//        statusHeaderStyle.setFillForegroundColor(IndexedColors.GREEN.getIndex());
//
//        CellStyle headerStyle = workbook.createCellStyle();
//        Font headerFont = workbook.createFont();
//        headerFont.setBold(true);
//        headerStyle.setFont(headerFont);
//        headerStyle.setAlignment(HorizontalAlignment.CENTER);
//        headerStyle.setFillForegroundColor(IndexedColors.TEAL.getIndex());
//        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
//
//        CellStyle noWrapStyle = workbook.createCellStyle();
//        noWrapStyle.setWrapText(false);
//
//
//        // ===== TITLE =====
//        Row titleRow = sheet.createRow(rowNum++);
//        Cell titleCell = titleRow.createCell(0);
//        titleCell.setCellValue("EMPLOYEE DATA REPORT");
//        titleCell.setCellStyle(titleStyle);
//        sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 7));
//
//        // ===== METADATA =====
//        Row metaRow = sheet.createRow(rowNum++);
//        metaRow.createCell(0).setCellValue("Created By: Admin | Date Range: 01-01-2026 TO 31-01-2026");
//        metaRow.getCell(0).setCellStyle(metaStyle);
//
//        metaRow.createCell(5).setCellValue(
//                "MindCoin Services Pvt. Ltd. | Downloaded On: " + java.time.LocalDateTime.now());
//        metaRow.getCell(5).setCellStyle(metaStyle);
//
//        // ===== GROUP HEADERS =====
//        Row groupRow = sheet.createRow(rowNum++);
//        groupRow.createCell(0).setCellValue("EMPLOYEE DETAILS");
//        groupRow.getCell(0).setCellStyle(groupHeaderStyle);
//        sheet.addMergedRegion(new CellRangeAddress(rowNum - 1, rowNum - 1, 0, 5));
//
//        groupRow.createCell(6).setCellValue("STATUS DETAILS");
//        groupRow.getCell(6).setCellStyle(statusHeaderStyle);
//        sheet.addMergedRegion(new CellRangeAddress(rowNum - 1, rowNum - 1, 6, 7));
//
//        // ===== COLUMN HEADERS =====
//        Row headerRow = sheet.createRow(rowNum++);
//        String[] headers = {
//                "S.No", "Name", "Email", "Mobile",
//                "Designation", "Department", "Status", "Created Date"
//        };
//
//        for (int i = 0; i < headers.length; i++) {
//            Cell cell = headerRow.createCell(i);
//            cell.setCellValue(headers[i]);
//            cell.setCellStyle(headerStyle);
//            sheet.autoSizeColumn(i);
//        }
//
//        // ===== DATA =====
//        int i = 1;
//        for (Employee e : employees) {
//            Row row = sheet.createRow(rowNum++);
//            row.createCell(0).setCellValue(i++);
//            row.createCell(1).setCellValue(e.getName());
//            row.createCell(2).setCellValue(e.getEmail());
//            row.createCell(3).setCellValue(e.getMobile());
//            row.createCell(4).setCellValue(e.getDesignation());
//            row.createCell(5).setCellValue(e.getDepartment() != null ? e.getDepartment() : "-");
//            row.createCell(6).setCellValue(e.isActive() ? "ACTIVE" : "INACTIVE");
//            Cell dateCell = row.createCell(7);
//            dateCell.setCellValue(
//                    e.getCreatedAt() != null
//                            ? e.getCreatedAt().toLocalDate().toString()
//                            : "-"
//            );
//            dateCell.setCellStyle(noWrapStyle);
//
//        }
//        sheet.setColumnWidth(5, 20 * 256);   // Department
//        sheet.setColumnWidth(0, 8 * 256);    // S.No
//        sheet.setColumnWidth(6, 12 * 256);// Status
//        sheet.setColumnWidth(7, 16 * 256); // Created Date
//
//        ByteArrayOutputStream out = new ByteArrayOutputStream();
//        workbook.write(out);
//        workbook.close();
//
//        return out.toByteArray();
//    }

//
//    public byte[] generateExcel(List<Employee> employees) throws Exception {
//
//        Workbook workbook = new XSSFWorkbook();
//        Sheet sheet = workbook.createSheet("Employee Report");
//
//        // ===== SUB HEADERS (ROW 0) =====
//        Row subHeaderRow = sheet.createRow(0);
//
//        Cell empCell = subHeaderRow.createCell(0);
//        empCell.setCellValue("EMPLOYEE DETAILS");
//        sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 5));
//
//        Cell statusCell = subHeaderRow.createCell(6);
//        statusCell.setCellValue("STATUS DETAILS");
//        sheet.addMergedRegion(new CellRangeAddress(0, 0, 6, 7));
//
//        // ===== COLUMN HEADERS (ROW 1) =====
//        Row headerRow = sheet.createRow(1);
//
//        String[] headers = {
//                "S.No", "Name", "Email", "Mobile",
//                "Designation", "Department",
//                "Status", "Created Date"
//        };
//
//        for (int i = 0; i < headers.length; i++) {
//            headerRow.createCell(i).setCellValue(headers[i]);
//        }
//
//        // ===== DATA (ROW 2+) =====
//        int rowNum = 2;
//        int sno = 1;
//
//        for (Employee e : employees) {
//            Row row = sheet.createRow(rowNum++);
//
//            row.createCell(0).setCellValue(sno++);
//            row.createCell(1).setCellValue(e.getName());
//            row.createCell(2).setCellValue(e.getEmail());
//            row.createCell(3).setCellValue(e.getMobile());
//            row.createCell(4).setCellValue(e.getDesignation());
//            row.createCell(5).setCellValue(e.getDepartment());
//            row.createCell(6).setCellValue(e.isActive() ? "ACTIVE" : "INACTIVE");
//            row.createCell(7).setCellValue(
//                    e.getCreatedAt() != null ? e.getCreatedAt().toString() : ""
//            );
//        }
//
//        ByteArrayOutputStream out = new ByteArrayOutputStream();
//        workbook.write(out);
//        workbook.close();
//
//        return out.toByteArray();
//    }
//}

//
//@Service
//public class EmployeeReportExcelService {
//
//    public byte[] generateExcel(List<Employee> employees) throws Exception {
//
//        Workbook workbook = new XSSFWorkbook();
//        Sheet sheet = workbook.createSheet("Employee Report");
//
//        // ===== TOP HEADER (TEXT INSTEAD OF LOGOS) =====
//        Row row0 = sheet.createRow(0);
//        row0.setHeightInPoints(25);
//
//        Cell c0 = row0.createCell(0);
//        c0.setCellValue("EMPLOYEE DATA REPORT");
//
//        Cell c5 = row0.createCell(5);
//        c5.setCellValue("MindCoin Services Pvt. Ltd.");
//
//// Merge like PDF layout
//        sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 4));
//        sheet.addMergedRegion(new CellRangeAddress(0, 0, 5, 7));
//
//        // ===== SUB HEADERS (ROW 0) =====
//        Row subHeaderRow = sheet.createRow(0);
//
//        Cell empCell = subHeaderRow.createCell(0);
//        empCell.setCellValue("EMPLOYEE DETAILS");
//        sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 5));
//
//        Cell statusCell = subHeaderRow.createCell(6);
//        statusCell.setCellValue("STATUS DETAILS");
//        sheet.addMergedRegion(new CellRangeAddress(0, 0, 6, 7));
//
//        // ===== COLUMN HEADERS (ROW 1) =====
//        Row headerRow = sheet.createRow(1);
//
//        String[] headers = {
//                "S.No", "Name", "Email", "Mobile",
//                "Designation", "Department",
//                "Status", "Created Date"
//        };
//
//        for (int i = 0; i < headers.length; i++) {
//            headerRow.createCell(i).setCellValue(headers[i]);
//        }
//
//        // ===== DATA (ROW 2+) =====
//        int rowNum = 2;
//        int sno = 1;
//
//        for (Employee e : employees) {
//            Row row = sheet.createRow(rowNum++);
//
//            row.createCell(0).setCellValue(sno++);
//            row.createCell(1).setCellValue(e.getName());
//            row.createCell(2).setCellValue(e.getEmail());
//            row.createCell(3).setCellValue(e.getMobile());
//            row.createCell(4).setCellValue(e.getDesignation());
//            row.createCell(5).setCellValue(e.getDepartment());
//            row.createCell(6).setCellValue(e.isActive() ? "ACTIVE" : "INACTIVE");
//            row.createCell(7).setCellValue(
//                    e.getCreatedAt() != null ? e.getCreatedAt().toString() : ""
//            );
//        }
//
//        ByteArrayOutputStream out = new ByteArrayOutputStream();
//        workbook.write(out);
//        workbook.close();
//
//        return out.toByteArray();
//    }
//}
