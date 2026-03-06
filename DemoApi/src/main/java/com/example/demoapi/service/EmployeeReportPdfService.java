package com.example.demoapi.service;

import com.example.demoapi.entity.Employee;
import com.lowagie.text.*;
import com.lowagie.text.pdf.*;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Service
public class EmployeeReportPdfService {

    public byte[] generatePdf(List<Employee> employees) throws Exception {

        Document document = new Document(PageSize.A4.rotate());
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PdfWriter.getInstance(document, out);
        document.open();
//        addTopHeader(document, employees);

        /* ================= HEADER (LOGOS + TITLE) ================= */
        PdfPTable header = new PdfPTable(3);
        header.setWidthPercentage(100);
        header.setWidths(new float[]{2, 6, 2});

        Image projectLogo = Image.getInstance("src/main/resources/static/images/project_logo.png");
        projectLogo.scaleToFit(45, 45);
        PdfPCell pLogo = new PdfPCell(projectLogo);
        pLogo.setBorder(0);
        pLogo.setHorizontalAlignment(Element.ALIGN_LEFT);
        pLogo.setVerticalAlignment(Element.ALIGN_MIDDLE);
        pLogo.setPaddingTop(6f);
        pLogo.setPaddingBottom(0f);
        header.addCell(pLogo);

        PdfPCell title = new PdfPCell(
                new Phrase("EMPLOYEE DATA REPORT", new Font(Font.HELVETICA, 13, Font.BOLD))
        );
        title.setBorder(0);
        title.setHorizontalAlignment(Element.ALIGN_CENTER);
        title.setVerticalAlignment(Element.ALIGN_MIDDLE);
        header.addCell(title);

        Image companyLogo = Image.getInstance("src/main/resources/static/images/company_logo.png");
        companyLogo.scaleToFit(45, 45);
        PdfPCell right = new PdfPCell();
        right.setBorder(0);
        right.setPaddingTop(4f);
        right.setHorizontalAlignment(Element.ALIGN_RIGHT);
        right.setVerticalAlignment(Element.ALIGN_MIDDLE);
        right.addElement(companyLogo);
        right.addElement(new Paragraph("MindCoin Services Pvt. Ltd.", bold()));
        right.addElement(new Paragraph("Total Records : " + employees.size(), normal()));
        header.addCell(right);

        header.setSpacingAfter(2f);
        document.add(header);


        /* ================= META ================= */
        PdfPTable meta = new PdfPTable(1);
        meta.setWidthPercentage(100);
        meta.setSpacingAfter(0f);
        meta.addCell(noBorderLeft("Created By      : Admin"));
        meta.addCell(noBorderLeft("Date Range     : 01-01-2026 TO 31-12-2026"));
        meta.addCell(noBorderLeft("Downloaded On  : " + LocalDateTime.now()));
        document.add(meta);
        document.add(new Paragraph(""));



        /* ================= MAIN TABLE ================= */
        PdfPTable table = new PdfPTable(8);
        table.setWidthPercentage(100);

        table.addCell(groupHeader("S.NO"));
        table.addCell(groupHeader("EMPLOYEE DETAILS", 5));
        table.addCell(groupHeader("STATUS DETAILS", 2));

        addSubHeaders(table);

        int sNo = 1;
        int active = 0;
        int inactive = 0;

        Set<String> activeDepartments = new HashSet<>();
        Set<String> activeDesignations = new HashSet<>();

        Set<String> inactiveDepartments = new HashSet<>();
        Set<String> inactiveDesignations = new HashSet<>();

        // --- SCH-1 Active ---
        table.addCell(sectionCell("SCH - 1 : ACTIVE EMPLOYEES"));
        for (Employee e : employees) {
            if (Boolean.TRUE.equals(e.getActive())) {
                addEmployeeRow(table, sNo++, e);
                active++;
                activeDepartments.add(Objects.requireNonNullElse(e.getDepartment(), "-"));
                activeDesignations.add(Objects.requireNonNullElse(e.getDesignation(), "-"));
            }
        }
        // ===== SCH-1 COLUMN-WISE TOTALS =====
        table.addCell(textCell("GRAND TOTAL"));
// Columns 1–4 (S.No, Name, Email, Mobile)
        for (int i = 0; i < 3; i++) {
            table.addCell(emptyTotalCell());
        }

// Column 5 → Designation (unique count)
        table.addCell(totalBoldCell(activeDesignations.size()));

// Column 6 → Department (unique count)
        table.addCell(totalBoldCell(activeDepartments.size()));

// Column 7 → Status (active count)
        table.addCell(totalBoldCell(active));

// Column 8 → Created Date (empty)
        table.addCell(emptyTotalCell());

//        table.addCell(scheduleTotal("TOTAL ACTIVE : " + active
//                + " | Departments: " + activeDepartments.size()
//                + " | Designations: " + activeDesignations.size()));

        // --- SCH-2 Inactive ---
        table.addCell(sectionCell("SCH - 2 : INACTIVE EMPLOYEES"));
        for (Employee e : employees) {
            if (!Boolean.TRUE.equals(e.getActive())) {
                addEmployeeRow(table, sNo++, e);
                inactive++;
                inactiveDepartments.add(Objects.requireNonNullElse(e.getDepartment(), "-"));
                inactiveDesignations.add(Objects.requireNonNullElse(e.getDesignation(), "-"));
            }
        }
        // ===== SCH-2 COLUMN-WISE TOTALS =====
        table.addCell(textCell("GRAND TOTAL"));

        for (int i = 0; i < 3; i++) {
            table.addCell(emptyTotalCell());
        }
        table.addCell(totalBoldCell(inactiveDesignations.size()));
        table.addCell(totalBoldCell(inactiveDepartments.size()));
        table.addCell(totalBoldCell(inactive));
        table.addCell(emptyTotalCell());

//        table.addCell(scheduleTotal("TOTAL INACTIVE : " + inactive
//                + " | Departments: " + inactiveDepartments.size()
//                + " | Designations: " + inactiveDesignations.size()));

        /* ================= DESCRIPTION + TOTAL (ATTACHED) ================= */
        PdfPCell descHeader = new PdfPCell(new Phrase("DESCRIPTION", bold()));
        descHeader.setColspan(6);
        descHeader.setPadding(6);

        PdfPCell totalHeader = new PdfPCell(new Phrase("TOTAL", bold()));
        totalHeader.setColspan(2);
        totalHeader.setPadding(6);

        table.addCell(descHeader);
        table.addCell(totalHeader);

        // Unique Departments
        table.addCell(descCell(" Departments Count"));
        table.addCell(totalCell(activeDepartments.size() + inactiveDepartments.size()));

        // Unique Designations
        table.addCell(descCell("Designations Count"));
        table.addCell(totalCell(activeDesignations.size() + inactiveDesignations.size()));


        // Active employees
        table.addCell(descCell("Active Employees"));
        table.addCell(totalCell(active));

        // Inactive employees
        table.addCell(descCell("Inactive Employees"));
        table.addCell(totalCell(inactive));

         // Grand Total
        table.addCell(descCell("Grand Total Of Employees"));
        table.addCell(totalCell(employees.size()));

        table.setSpacingBefore(2f);
        document.add(table);
        document.close();
        return out.toByteArray();
    }

    /* ================= HELPER METHODS ================= */
    private void addSubHeaders(PdfPTable table) {
        table.addCell(headerCell("S.No"));
        table.addCell(headerCell("Name"));
        table.addCell(headerCell("Email"));
        table.addCell(headerCell("Mobile"));
        table.addCell(headerCell("Designation"));
        table.addCell(headerCell("Department"));
        table.addCell(headerCell("Status"));
        table.addCell(headerCell("Created Date"));
    }
    private PdfPCell emptyTotalCell() {
        PdfPCell c = new PdfPCell(new Phrase(""));
        c.setPadding(5);
        return c;
    }


    private PdfPCell totalBoldCell(int value) {
        PdfPCell c = new PdfPCell(new Phrase(String.valueOf(value), bold()));
        c.setHorizontalAlignment(Element.ALIGN_CENTER);
        c.setPadding(5);
        return c;
    }


    private void addEmployeeRow(PdfPTable table, int sNo, Employee e) {
        table.addCell(textCell(String.valueOf(sNo)));
        table.addCell(textCell(e.getName()));
        table.addCell(textCell(e.getEmail()));
        table.addCell(textCell(e.getMobile()));
        table.addCell(textCell(e.getDesignation()));
        table.addCell(textCell(e.getDepartment() == null ? "-" : e.getDepartment()));
        table.addCell(textCell(Boolean.TRUE.equals(e.getActive()) ? "ACTIVE" : "INACTIVE"));//No autoboxing
        table.addCell(textCell(e.getCreatedAt() == null ? "-" : e.getCreatedAt().toString()));
    }

    private PdfPCell groupHeader(String text) { return groupHeader(text, 1); }
    private PdfPCell groupHeader(String text, int span) {
        PdfPCell c = new PdfPCell(new Phrase(text, bold()));
        c.setColspan(span);
        c.setHorizontalAlignment(Element.ALIGN_CENTER);
        c.setPadding(5);
        return c;
    }

    private PdfPCell sectionCell(String text) {
        PdfPCell c = new PdfPCell(new Phrase(text, bold()));
        c.setColspan(8);
        c.setPadding(6);
        return c;
    }

    private PdfPCell scheduleTotal(String text) {
        PdfPCell c = new PdfPCell(new Phrase(text, bold()));
        c.setColspan(8);
        c.setHorizontalAlignment(Element.ALIGN_RIGHT);
        c.setPadding(6);
        return c;
    }

    private PdfPCell headerCell(String text) {
        PdfPCell c = new PdfPCell(new Phrase(text, bold()));
        c.setHorizontalAlignment(Element.ALIGN_CENTER);
        c.setPadding(5);
        return c;
    }

    private PdfPCell textCell(String text) {
        PdfPCell c = new PdfPCell(new Phrase(text, normal()));
        c.setPadding(5);
        return c;
    }

    private PdfPCell descCell(String text) {
        PdfPCell c = new PdfPCell(new Phrase(text, normal()));
        c.setColspan(6);
        c.setPadding(5);
        return c;
    }

    private PdfPCell totalCell(int val) {
        PdfPCell c = new PdfPCell(new Phrase(String.valueOf(val), bold()));
        c.setColspan(2);
        c.setHorizontalAlignment(Element.ALIGN_RIGHT);
        c.setPadding(5);
        return c;
    }

    private PdfPCell noBorderLeft(String text) {
        PdfPCell c = new PdfPCell(new Phrase(text, normal()));
        c.setBorder(0);
        c.setHorizontalAlignment(Element.ALIGN_LEFT);
        c.setPaddingTop(2f);
        c.setPadding(0f);
        return c;
    }

    private Font bold() { return new Font(Font.HELVETICA, 9, Font.BOLD); }
    private Font normal() { return new Font(Font.HELVETICA, 9); }

}
//
//import com.example.demoapi.entity.BugTechnician;
//import com.example.demoapi.entity.Employee;
//import com.itextpdf.io.font.constants.StandardFonts;
//import com.itextpdf.io.image.ImageDataFactory;
//import com.itextpdf.kernel.colors.Color;
//import com.itextpdf.kernel.colors.DeviceRgb;
//import com.itextpdf.kernel.font.PdfFont;
//import com.itextpdf.kernel.font.PdfFontFactory;
//import com.itextpdf.kernel.geom.PageSize;
//import com.itextpdf.kernel.pdf.PdfDocument;
//import com.itextpdf.kernel.pdf.PdfWriter;
//import com.itextpdf.kernel.pdf.canvas.PdfCanvas;
//import com.itextpdf.layout.Document;
//import com.itextpdf.layout.element.Image;
//import org.springframework.stereotype.Service;
//
//import java.io.ByteArrayOutputStream;
//import java.io.InputStream;
//import java.time.LocalDate;
//import java.time.format.DateTimeFormatter;
//import java.util.List;
//
//@Service
//public class EmployeeReportPdfService {
//
//    // ── Colors ────────────────────────────────────────────────────────────────
//    private static final Color WHITE       = new DeviceRgb(0xFF, 0xFF, 0xFF);
//    private static final Color LIGHT_GRAY  = new DeviceRgb(0xF8, 0xF9, 0xFC);
//    private static final Color BORDER      = new DeviceRgb(0xDD, 0xE3, 0xED);
//    private static final Color TEXT_DARK   = new DeviceRgb(0x1E, 0x29, 0x3B);
//    private static final Color TEXT_MED    = new DeviceRgb(0x64, 0x74, 0x8B);
//    private static final Color C_BLUE      = new DeviceRgb(0x25, 0x63, 0xEB);
//    private static final Color C_GREEN     = new DeviceRgb(0x16, 0xA3, 0x4A);
//    private static final Color C_RED       = new DeviceRgb(0xDC, 0x26, 0x26);
//    private static final Color C_TEAL      = new DeviceRgb(0x08, 0x91, 0xB2);
//    private static final Color C_ORANGE    = new DeviceRgb(0xEA, 0x58, 0x0C);
//    private static final Color C_PURPLE    = new DeviceRgb(0x7C, 0x3A, 0xED);
//    private static final Color C_SLATE     = new DeviceRgb(0x64, 0x74, 0x8B);
//    private static final Color HDR_BG      = new DeviceRgb(0x1E, 0x3A, 0x5F);
//    private static final Color HDR_BG2     = new DeviceRgb(0x16, 0x32, 0x5A);
//    private static final Color HDR_ACCENT  = new DeviceRgb(0x3B, 0x82, 0xF6);
//    private static final Color GOLD        = new DeviceRgb(0xF5, 0x9E, 0x0B);
//    private static final Color PANEL_TITLE = new DeviceRgb(0xEE, 0xF2, 0xFF);
//
//    // ── Landscape A4 ─────────────────────────────────────────────────────────
//    private static final float PW    = PageSize.A4.getHeight(); // 841.89
//    private static final float PH    = PageSize.A4.getWidth();  // 595.28
//    private static final float M     = 22f;
//    private static final float ROW_H = 14f;
//
//    // Column widths
//    private static final float[] EMP_CW  = { 65f, 118f, 72f, 72f, 60f };
//    private static final float[] TECH_CW = { 72f, 72f, 68f, 162f };       // no Sign Off
//
//    public byte[] generatePdf(List<Employee>      employees,
//                              List<BugTechnician> technicians) throws Exception {
//
//        // ── Stats ─────────────────────────────────────────────────────────────
//        int   totalEmp    = employees.size();
//        int   activeEmp   = (int) employees.stream()
//                .filter(e -> Boolean.TRUE.equals(e.getActive())).count();
//        int   inactiveEmp = totalEmp - activeEmp;
//        long  totalDepts  = employees.stream().map(Employee::getDepartment)
//                .filter(d -> d != null && !d.isBlank()).distinct().count();
//
//        float deptTotal      = Math.max(1f, employees.stream()
//                .filter(e -> e.getDepartment() != null).count());
//        float itCount        = countDept(employees, "IT");
//        float nonItCount     = countDept(employees, "Non IT") + countDept(employees, "NonIT");
//        float voiceCount     = countDept(employees, "Voice");
//        float recruiterCount = countDept(employees, "Recruiter") + countDept(employees, "Recuriter");
//
//        float techTotal    = Math.max(1f, technicians.size());
//        float signOnCount  = countStatus(technicians, "SIGN ON");
//        float workingCount = countStatus(technicians, "Working");
//        float signOffCount = countStatus(technicians, "SIGN OFF");
//
//        String today     = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
//        String monthYear = LocalDate.now().format(DateTimeFormatter.ofPattern("MMMM yyyy"));
//
//        // ── PDF setup ─────────────────────────────────────────────────────────
//        ByteArrayOutputStream baos = new ByteArrayOutputStream();
//        PdfDocument pdf      = new PdfDocument(new PdfWriter(baos));
//        Document    document = new Document(pdf, new PageSize(PW, PH));
//        document.setMargins(0, 0, 0, 0);
//
//        // ── Fixed layout heights ───────────────────────────────────────────────
//        float headerH = 62f;
//        float cardH   = 52f;
//        float chartsH = 155f;
//        float footerH = 30f;
//
//        // Y where the table panel title starts on page 1
//        float tblTop = PH - headerH - 10f - cardH - 12f - chartsH - 12f;
//
//        // First data row Y on page 1  (panel title=24, gap, table header=15, gap=3)
//        float firstRowY_P1 = tblTop - 42f;
//
//        // Bottom limit on page 1 (above footer)
//        float bottomLimitP1 = footerH + 6f;
//
//        // How many rows physically fit on page 1
//        int rowsFitP1 = Math.max(1, (int)((firstRowY_P1 - bottomLimitP1) / ROW_H));
//
//        // First data row Y on page 2 (no header — start near top)
//        float firstRowY_P2 = PH - 20f;
//
//        // Bottom limit on page 2 (above footer)
//        float bottomLimitP2 = footerH + 6f;
//
//        // How many rows fit on page 2
//        int rowsFitP2 = Math.max(1, (int)((firstRowY_P2 - bottomLimitP2) / ROW_H));
//
//        // Split data
//        boolean needsP2 = employees.size() > rowsFitP1 || technicians.size() > rowsFitP1;
//        int totalPages  = needsP2 ? 2 : 1;
//
//        int empP1  = needsP2 ? Math.min(employees.size(),   rowsFitP1) : employees.size();
//        int techP1 = needsP2 ? Math.min(technicians.size(), rowsFitP1) : technicians.size();
//
//        float tblW = (PW - 2*M - 10f) / 2f;
//        float rp2X = M + tblW + 10f;
//
//        // ═════════════════════════════════════════════════════════════════════
//        // PAGE 1
//        // ═════════════════════════════════════════════════════════════════════
//        PdfCanvas p1 = new PdfCanvas(pdf.addNewPage());
//
//        // Header
//        drawHeader(p1, document, monthYear, today, headerH);
//
//        // Stat cards
//        float cardY = PH - headerH - 10f;
//        float cardW = (PW - 2*M - 3*8f) / 4f;
//        statCard(p1, M,              cardY-cardH, cardW, cardH, C_BLUE,  totalEmp,        "Total Employees");
//        statCard(p1, M+(cardW+8f),   cardY-cardH, cardW, cardH, C_GREEN, activeEmp,       "Active Employees");
//        statCard(p1, M+2*(cardW+8f), cardY-cardH, cardW, cardH, C_RED,   inactiveEmp,     "Inactive Employees");
//        statCard(p1, M+3*(cardW+8f), cardY-cardH, cardW, cardH, C_TEAL,  (int)totalDepts, "Total Departments");
//
//        // Charts
//        float chartsY = cardY - cardH - 12f;
//        float chartW  = tblW;
//
//        panelTitle(p1, M, chartsY, chartW, chartsH, "Employees by Department");
//        float[] dv = { pct(itCount,deptTotal), pct(nonItCount,deptTotal),
//                pct(voiceCount,deptTotal), pct(recruiterCount,deptTotal) };
//        donut(p1, M+65f, chartsY-chartsH/2f, 48f, dv,
//                new Color[]{C_BLUE, C_GREEN, C_ORANGE, C_PURPLE});
//        legend(p1, M+128f, chartsY-32f,
//                new String[]{"IT","Non IT","Voice","Recruiter"}, dv,
//                new Color[]{C_BLUE, C_GREEN, C_ORANGE, C_PURPLE}, 28f);
//
//        panelTitle(p1, rp2X, chartsY, chartW, chartsH, "Bug Technician Status");
//        float[] tv = { pct(signOnCount,techTotal), pct(workingCount,techTotal),
//                pct(signOffCount,techTotal) };
//        donut(p1, rp2X+65f, chartsY-chartsH/2f, 48f, tv,
//                new Color[]{C_BLUE, C_ORANGE, C_RED});
//        legend(p1, rp2X+128f, chartsY-38f,
//                new String[]{"SIGN ON","Working","SIGN OFF"}, tv,
//                new Color[]{C_BLUE, C_ORANGE, C_RED}, 34f);
//
//        // Table panel boxes — sized exactly to fit rows on page 1
//        float tblH1 = Math.max(42f + empP1*ROW_H + 6f, 42f + techP1*ROW_H + 6f);
//        String[] empCols  = {"Name","Email","Mobile","Department","Designation"};
//        String[] techCols = {"Name","Role","Status","Sign In"};
//
//        panelTitle(p1, M,    tblTop, tblW, tblH1, "Employee List");
//        text(p1, "Total: " + totalEmp, M+tblW-8f, tblTop-14f, false, 7.5f, TEXT_MED, true);
//        tableHeader(p1, M+5f, tblTop-27f, empCols, EMP_CW);
//
//        panelTitle(p1, rp2X, tblTop, tblW, tblH1, "Bug Technician Assignments");
//        text(p1, "Total: " + technicians.size(), rp2X+tblW-8f, tblTop-14f, false, 7.5f, TEXT_MED, true);
//        tableHeader(p1, rp2X+5f, tblTop-27f, techCols, TECH_CW);
//
//        // Employee rows page 1
//        for (int i = 0; i < empP1; i++) {
//            Employee e = employees.get(i);
//            tableRow(p1, M+5f, firstRowY_P1 - i*ROW_H, EMP_CW,
//                    (i%2==0)?LIGHT_GRAY:WHITE, -1, null, null,
//                    nvl(e.getName()), nvl(e.getEmail()), nvl(e.getMobile()),
//                    nvl(e.getDepartment()), nvl(e.getDesignation()));
//        }
//
//        // Tech rows page 1
//        for (int i = 0; i < techP1; i++) {
//            BugTechnician t = technicians.get(i);
//            tableRow(p1, rp2X+5f, firstRowY_P1 - i*ROW_H, TECH_CW,
//                    (i%2==0)?LIGHT_GRAY:WHITE,
//                    2, statusColor(t.getStatus()), statusLabel(t.getStatus()),
//                    nvl(t.getName()), nvl(t.getRole()),
//                    statusLabel(t.getStatus()), cleanDate(t.getSignIn()));
//        }
//
//        // Footer on page 1 only if there is no page 2
//        if (!needsP2) {
//            drawFooter(p1, 1, 1);
//
//        }
//
//        // ═════════════════════════════════════════════════════════════════════
//        // PAGE 2 — ONLY raw rows, no title, no header, no border, no panel box
//        // ═════════════════════════════════════════════════════════════════════
//        if (needsP2) {
//            PdfCanvas p2 = new PdfCanvas(pdf.addNewPage());
//
//            List<Employee>      empRest  = employees.subList(empP1, employees.size());
//            List<BugTechnician> techRest = technicians.subList(techP1, technicians.size());
//
//            // Employee rows continue — stripe index continues from where page 1 left off
//            for (int i = 0; i < empRest.size(); i++) {
//                int absIdx = empP1 + i;
//                Employee e = empRest.get(i);
//                tableRow(p2, M+5f, firstRowY_P2 - i*ROW_H, EMP_CW,
//                        (absIdx%2==0)?LIGHT_GRAY:WHITE, -1, null, null,
//                        nvl(e.getName()), nvl(e.getEmail()), nvl(e.getMobile()),
//                        nvl(e.getDepartment()), nvl(e.getDesignation()));
//            }
//
//            // Tech rows continue — stripe index continues from where page 1 left off
//            for (int i = 0; i < techRest.size(); i++) {
//                int absIdx = techP1 + i;
//                BugTechnician t = techRest.get(i);
//                tableRow(p2, rp2X+5f, firstRowY_P2 - i*ROW_H, TECH_CW,
//                        (absIdx%2==0)?LIGHT_GRAY:WHITE,
//                        2, statusColor(t.getStatus()), statusLabel(t.getStatus()),
//                        nvl(t.getName()), nvl(t.getRole()),
//                        statusLabel(t.getStatus()), cleanDate(t.getSignIn()));
//            }
//
//            drawFooter(p2, 2, 2);
//        }
//
//        document.close();
//        return baos.toByteArray();
//    }
//
//    // ─────────────────────────────────────────────────────────────────────────
//    // HEADER
//    // ─────────────────────────────────────────────────────────────────────────
//    private void drawHeader(PdfCanvas c, Document doc,
//                            String monthYear, String today,
//                            float headerH) throws Exception {
//        c.setFillColor(HDR_BG).rectangle(0, PH-headerH, PW, headerH).fill();
//        c.setFillColor(HDR_BG2).rectangle(PW*0.5f, PH-headerH, PW*0.5f, headerH).fill();
//        c.setFillColor(HDR_ACCENT).rectangle(0, PH-headerH, PW, 3).fill();
//
//        boolean logoLoaded = false;
//        String[] paths = {
//                "/static/images/company_logo.png",
//                "/images/company_logo.png",
//                "static/images/company_logo.png",
//                "images/company_logo.png"
//        };
//        for (String path : paths) {
//            try {
//                InputStream is = getClass().getResourceAsStream(path);
//                if (is == null)
//                    is = Thread.currentThread().getContextClassLoader()
//                            .getResourceAsStream(path.replaceFirst("^/", ""));
//                if (is != null) {
//                    byte[] bytes = is.readAllBytes();
//                    is.close();
//                    if (bytes.length > 0) {
//                        Image img = new Image(ImageDataFactory.create(bytes));
//                        img.setFixedPosition(1, M, PH - headerH + 11)
//                                .setWidth(40).setHeight(40);
//                        doc.add(img);
//                        logoLoaded = true;
//                        break;
//                    }
//                }
//            } catch (Exception ignored) {}
//        }
//        if (!logoLoaded) {
//            c.setFillColor(GOLD).circle(M+20, PH-headerH+31, 18).fill();
//            text(c, "M", M+13, PH-headerH+24, true, 20f, HDR_BG);
//        }
//
//        text(c, "Mindcoin",             M+48, PH-28, true,  18f,  WHITE);
//        text(c, "Private limited", M+48, PH-42, false, 8.5f, GOLD);
//        c.setStrokeColor(GOLD).setLineWidth(1.2f)
//                .moveTo(M+163, PH-12).lineTo(M+163, PH-52).stroke();
//        text(c, "Employee & Technician Monthly Overview Report",
//                M+173, PH-27, true, 14.5f, WHITE);
//        text(c, "Month: " + monthYear + "   -   Generated Date: " + today,
//                M+173, PH-43, false, 8.5f, new DeviceRgb(0x93, 0xC5, 0xFD));
//    }
//
//    // ─────────────────────────────────────────────────────────────────────────
//    // FOOTER
//    // ─────────────────────────────────────────────────────────────────────────
//    private void drawFooter(PdfCanvas c,  int page, int total) throws Exception {
//        c.setFillColor(HDR_BG).rectangle(0, 0, PW, 30).fill();
//        c.setFillColor(HDR_ACCENT).rectangle(0, 30, PW, 2).fill();
//
//        PdfFont reg = PdfFontFactory.createFont(StandardFonts.HELVETICA);
//        float   ty  = 10f;
//
//        // Page n of n — centered
//        String pg = "Page " + page + " of " + total;
//        c.beginText().setFontAndSize(reg, 8f)
//                .setFillColor(new DeviceRgb(0x93, 0xC5, 0xFD))
//                .moveText(PW/2f - reg.getWidth(pg, 8f)/2f, ty).showText(pg).endText();
//
//        // Website — right aligned
//        String site = "www.mindcoin.com";
//        c.beginText().setFontAndSize(reg, 8f).setFillColor(GOLD)
//                .moveText(PW - M - reg.getWidth(site, 8f), ty).showText(site).endText();
//    }
//
//    // ─────────────────────────────────────────────────────────────────────────
//    // STAT CARD
//    // ─────────────────────────────────────────────────────────────────────────
//    private void statCard(PdfCanvas c, float x, float y, float w, float h,
//                          Color color, int value, String label) throws Exception {
//        c.setFillColor(WHITE).setStrokeColor(BORDER).setLineWidth(0.8f)
//                .roundRectangle(x, y, w, h, 8).fillStroke();
//        c.setFillColor(color).roundRectangle(x, y, 5, h, 3).fill();
//        c.setFillColor(color).circle(x+28, y+h/2f, 14).fill();
//        text(c, String.valueOf(value), x+50, y+h/2f+2f,  true,  20f, color);
//        text(c, label,                 x+50, y+h/2f-12f, false, 7.5f, TEXT_MED);
//    }
//
//    // ─────────────────────────────────────────────────────────────────────────
//    // PANEL TITLE
//    // ─────────────────────────────────────────────────────────────────────────
//    private void panelTitle(PdfCanvas c, float x, float y,
//                            float w, float h, String title) throws Exception {
//        c.setFillColor(WHITE).setStrokeColor(BORDER).setLineWidth(0.8f)
//                .roundRectangle(x, y-h, w, h, 8).fillStroke();
//        c.setFillColor(PANEL_TITLE).roundRectangle(x, y-24, w, 24, 8).fill();
//        c.setFillColor(PANEL_TITLE).rectangle(x, y-24, w, 12).fill();
//        c.setFillColor(HDR_ACCENT).roundRectangle(x, y-24, 4, 24, 2).fill();
//        text(c, title, x+12, y-15, true, 10f, TEXT_DARK);
//    }
//
//    // ─────────────────────────────────────────────────────────────────────────
//    // DONUT
//    // ─────────────────────────────────────────────────────────────────────────
//    private void donut(PdfCanvas c, float cx, float cy,
//                       float r, float[] vals, Color[] colors) throws Exception {
//        float total = 0;
//        for (float v : vals) total += v;
//        if (total == 0) return;
//        double start = Math.PI / 2;
//        for (int i = 0; i < vals.length; i++) {
//            if (vals[i] <= 0) continue;
//            double sweep = 2 * Math.PI * vals[i] / total;
//            c.setFillColor(colors[i]).setStrokeColor(WHITE).setLineWidth(2f);
//            wedge(c, cx, cy, r, start, start-sweep);
//            c.fillStroke();
//            if (vals[i] >= 5f) {
//                double mid = start - sweep/2;
//                float  lx  = (float)(cx + r*0.68f * Math.cos(mid));
//                float  ly  = (float)(cy + r*0.68f * Math.sin(mid)) - 3f;
//                PdfFont f  = PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD);
//                String  lbl = (int)(vals[i]) + "%";
//                c.beginText().setFontAndSize(f, 7f).setFillColor(WHITE)
//                        .moveText(lx - f.getWidth(lbl, 7f)/2f, ly).showText(lbl).endText();
//            }
//            start -= sweep;
//        }
//        c.setFillColor(WHITE).circle(cx, cy, r*0.50f).fill();
//    }
//
//    private void wedge(PdfCanvas c, float cx, float cy,
//                       float r, double s, double e) {
//        c.moveTo(cx, cy);
//        for (int i = 0; i <= 40; i++) {
//            double a = s + (e-s)*i/40.0;
//            c.lineTo((float)(cx+r*Math.cos(a)), (float)(cy+r*Math.sin(a)));
//        }
//        c.closePath();
//    }
//
//    // ─────────────────────────────────────────────────────────────────────────
//    // LEGEND
//    // ─────────────────────────────────────────────────────────────────────────
//    private void legend(PdfCanvas c, float x, float y,
//                        String[] labels, float[] vals,
//                        Color[] colors, float gap) throws Exception {
//        for (int i = 0; i < labels.length; i++) {
//            float ly = y - i*gap;
//            c.setFillColor(colors[i]).roundRectangle(x, ly-4, 9, 9, 2).fill();
//            text(c, labels[i],        x+14, ly, false, 8.5f, TEXT_DARK);
//            text(c, (int)vals[i]+"%", x+78, ly, true,  10f,  colors[i]);
//        }
//    }
//
//    // ─────────────────────────────────────────────────────────────────────────
//    // TABLE HEADER
//    // ─────────────────────────────────────────────────────────────────────────
//    private void tableHeader(PdfCanvas c, float x, float y,
//                             String[] cols, float[] widths) throws Exception {
//        c.setFillColor(HDR_BG).rectangle(x, y-15, sum(widths), 15).fill();
//        float cx = x;
//        for (int i = 0; i < cols.length; i++) {
//            text(c, cols[i], cx+5, y-11, true, 8f, WHITE);
//            cx += widths[i];
//        }
//    }
//
//    // ─────────────────────────────────────────────────────────────────────────
//    // TABLE ROW
//    // ─────────────────────────────────────────────────────────────────────────
//    private void tableRow(PdfCanvas c, float x, float y, float[] widths,
//                          Color bg, int badgeIdx, Color badgeColor,
//                          String badgeText, String... values) throws Exception {
//        c.setFillColor(bg).rectangle(x, y-ROW_H, sum(widths), ROW_H).fill();
//        if (y - ROW_H > 40) {   // prevent extra bottom line near footer
//            c.setStrokeColor(BORDER).setLineWidth(0.3f)
//                    .moveTo(x, y-ROW_H)
//                    .lineTo(x+sum(widths), y-ROW_H)
//                    .stroke();
//        }
//        float cx = x;
//        for (int i = 0; i < values.length && i < widths.length; i++) {
//            if (i == badgeIdx && badgeColor != null) {
//                float   bw  = widths[i] - 6f;
//                c.setFillColor(badgeColor)
//                        .roundRectangle(cx+3, y-ROW_H+2, bw, ROW_H-4, 3).fill();
//                PdfFont bf  = PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD);
//                float   tw  = bf.getWidth(badgeText, 7f);
//                c.beginText().setFontAndSize(bf, 7f).setFillColor(WHITE)
//                        .moveText(cx+3+(bw-tw)/2f, y-ROW_H+4.5f).showText(badgeText).endText();
//            } else {
//                String val = clipText(nvl(values[i]), widths[i]-8f, 8f);
//                text(c, val, cx+5, y-ROW_H+3.5f, false, 8f, TEXT_DARK);
//            }
//            cx += widths[i];
//        }
//    }
//
//    // ─────────────────────────────────────────────────────────────────────────
//    // TEXT
//    // ─────────────────────────────────────────────────────────────────────────
//    private void text(PdfCanvas c, String t, float x, float y,
//                      boolean bold, float size, Color color) throws Exception {
//        text(c, t, x, y, bold, size, color, false);
//    }
//
//    private void text(PdfCanvas c, String t, float x, float y,
//                      boolean bold, float size, Color color,
//                      boolean rightAlign) throws Exception {
//        if (t == null || t.isBlank()) return;
//        PdfFont font = PdfFontFactory.createFont(
//                bold ? StandardFonts.HELVETICA_BOLD : StandardFonts.HELVETICA);
//        float drawX = rightAlign ? x - font.getWidth(t, size) : x;
//        c.beginText().setFontAndSize(font, size).setFillColor(color)
//                .moveText(drawX, y).showText(t).endText();
//    }
//
//    // ─────────────────────────────────────────────────────────────────────────
//    // UTILS
//    // ─────────────────────────────────────────────────────────────────────────
//    private float sum(float[] a) { float s=0; for(float v:a) s+=v; return s; }
//
//    private float pct(float count, float total) {
//        return total == 0 ? 0 : Math.round(count * 100f / total);
//    }
//
//    private float countDept(List<Employee> list, String dept) {
//        return list.stream().filter(e -> dept.equalsIgnoreCase(e.getDepartment())).count();
//    }
//
//    private float countStatus(List<BugTechnician> list, String status) {
//        return list.stream().filter(t -> status.equalsIgnoreCase(t.getStatus())).count();
//    }
//
//    private String nvl(String v) { return v != null ? v : ""; }
//
//    private String cleanDate(String val) {
//        if (val == null || val.isBlank() || "string".equalsIgnoreCase(val.trim())) return "";
//        return val;
//    }
//
//    private String statusLabel(String s) {
//        if (s == null) return "";
//        return switch (s.trim().toUpperCase()) {
//            case "SIGN ON"  -> "SIGN ON";
//            case "SIGN OFF" -> "SIGN OFF";
//            case "WORKING"  -> "Working";
//            default         -> s.trim();
//        };
//    }
//
//    private Color statusColor(String s) {
//        if (s == null) return C_SLATE;
//        return switch (s.trim().toUpperCase()) {
//            case "SIGN ON"  -> C_GREEN;
//            case "WORKING"  -> C_ORANGE;
//            case "SIGN OFF" -> C_RED;
//            default         -> C_SLATE;
//        };
//    }
//
//    private String clipText(String text, float maxW, float size) throws Exception {
//        if (text == null) return "";
//        PdfFont f = PdfFontFactory.createFont(StandardFonts.HELVETICA);
//        if (f.getWidth(text, size) <= maxW) return text;
//        while (text.length() > 1 && f.getWidth(text+"…", size) > maxW)
//            text = text.substring(0, text.length()-1);
//        return text + "…";
//    }
//}
//
//import com.example.demoapi.entity.BugTechnician;
//import com.example.demoapi.entity.Employee;
//import com.lowagie.text.*;
//import com.lowagie.text.Font;
//import com.lowagie.text.Image;
//import com.lowagie.text.Rectangle;
//import com.lowagie.text.pdf.*;
//import org.springframework.stereotype.Service;
//
//import java.awt.*;
//import java.io.ByteArrayOutputStream;
//import java.text.SimpleDateFormat;
//import java.util.Date;
//import java.util.List;
//import java.util.Map;
//import java.util.stream.Collectors;
//
//@Service
//public class EmployeeReportPdfService {
//
//    /* ─────────────────────────── COLOURS ─────────────────────────── */
//    private static final Color NAVY        = new Color(41,  76,  130);  // dark blue — header, section titles
//    private static final Color GREEN_DARK  = new Color(39,  150,  72);  // green — active / kpi
//    private static final Color RED_DARK    = new Color(231,  76,  60);  // red — inactive / kpi
//    private static final Color ORANGE      = new Color(243, 156,  18);  // orange — inactive status badge
//    private static final Color COL_HDR_BG  = new Color(230, 230, 230);  // grey — column headers
//    private static final Color ROW_ALT_BG  = new Color(245, 248, 255);  // light blue-white — zebra rows
//    private static final Color BORDER      = new Color(200, 200, 200);  // light grey borders
//    private static final Color BLUE_BTN    = new Color(41,  128, 185);  // blue — view button
//    private static final Color GREEN_BTN   = new Color(39,  174,  96);  // green — download button
//    private static final Color SIGN_ON_CLR = new Color(39,  174,  96);  // green text — sign on
//    private static final Color SIGN_OFF_CLR= new Color(231,  76,  60);  // red text — sign off
//
//    /* ─────────────────────────── ENTRY POINT ─────────────────────── */
//    public byte[] generatePdf(List<Employee> employees, List<BugTechnician> technicians) throws Exception {
//
//        ByteArrayOutputStream out = new ByteArrayOutputStream();
//        Document doc = new Document(PageSize.A4.rotate(), 30, 30, 30, 30);
//        PdfWriter writer = PdfWriter.getInstance(doc, out);
//        writer.setPageEvent(new Footer());
//        doc.open();
//
//        // ── HEADER ──
//        addHeader(doc);
//
//        // ── OUTER WRAPPER — KPI + main section in ONE table, no page break between them ──
//        PdfPTable outer = new PdfPTable(1);
//        outer.setWidthPercentage(100);
//        outer.setSplitRows(true);
//        outer.setSplitLate(false);
//
//        // Row 1 — KPI cards
//        PdfPCell kpiRow = new PdfPCell();
//        kpiRow.setBorder(Rectangle.NO_BORDER);
//        kpiRow.setPadding(0f);
//        kpiRow.setPaddingBottom(8f);
//        kpiRow.addElement(buildKpiTable(employees));
//        outer.addCell(kpiRow);
//
//        // Row 2 — Employee list (left) + Dept chart + Bug tech (right)
//        PdfPCell mainRow = new PdfPCell();
//        mainRow.setBorder(Rectangle.NO_BORDER);
//        mainRow.setPadding(0f);
//        mainRow.addElement(buildMainTable(employees, technicians));
//        outer.addCell(mainRow);
//
//        doc.add(outer);
//
//        // ── BOTTOM BUTTONS ──
//        addBottomButtons(doc);
//
//        doc.close();
//        return out.toByteArray();
//    }
//
//    /* ═══════════════════════════ HEADER ════════════════════════════ */
//    private void addHeader(Document doc) throws Exception {
//
//        PdfPTable head = new PdfPTable(3);
//        head.setWidthPercentage(100);
//        head.setWidths(new float[]{1.5f, 4f, 1.5f});
//        head.setSpacingAfter(10f);
//
//        // LEFT — logo + company name
//        PdfPCell left = new PdfPCell();
//        left.setBorder(Rectangle.NO_BORDER);
//        left.setVerticalAlignment(Element.ALIGN_MIDDLE);
//        try {
//            Image logo = Image.getInstance("src/main/resources/static/images/project_logo.png");
//            logo.scaleToFit(40, 40);
//            left.addElement(logo);
//        } catch (Exception ignored) {}
//        Paragraph compLabel = new Paragraph("Company Logo", new Font(Font.HELVETICA, 9, Font.BOLD, NAVY));
//        compLabel.setAlignment(Element.ALIGN_LEFT);
//        left.addElement(compLabel);
//        head.addCell(left);
//
//        // CENTRE — main title
//        PdfPCell mid = new PdfPCell();
//        mid.setBorder(Rectangle.NO_BORDER);
//        mid.setHorizontalAlignment(Element.ALIGN_CENTER);
//        mid.setVerticalAlignment(Element.ALIGN_MIDDLE);
//        Paragraph title = new Paragraph("Employee Dashboard Report",
//                new Font(Font.HELVETICA, 20, Font.BOLD, NAVY));
//        title.setAlignment(Element.ALIGN_CENTER);
//        mid.addElement(title);
//        head.addCell(mid);
//
//        // RIGHT — date
//        PdfPCell right = new PdfPCell();
//        right.setBorder(Rectangle.NO_BORDER);
//        right.setHorizontalAlignment(Element.ALIGN_RIGHT);
//        right.setVerticalAlignment(Element.ALIGN_MIDDLE);
//        Paragraph dateP = new Paragraph("Date: " + date(),
//                new Font(Font.HELVETICA, 10, Font.NORMAL, Color.DARK_GRAY));
//        dateP.setAlignment(Element.ALIGN_RIGHT);
//        right.addElement(dateP);
//        head.addCell(right);
//
//        doc.add(head);
//
//        // Horizontal divider line
//        PdfPTable divider = new PdfPTable(1);
//        divider.setWidthPercentage(100);
//        divider.setSpacingAfter(10f);
//        PdfPCell line = new PdfPCell(new Phrase(" "));
//        line.setBackgroundColor(NAVY);
//        line.setFixedHeight(2f);
//        line.setBorder(Rectangle.NO_BORDER);
//        divider.addCell(line);
//        doc.add(divider);
//    }
//
//    /* ═══════════════════════ KPI CARDS ══════════════════════════════ */
//    private PdfPTable buildKpiTable(List<Employee> employees) {
//
//        long total    = employees.size();
//        long active   = employees.stream().filter(e -> Boolean.TRUE.equals(e.getActive())).count();
//        long inactive = total - active;
//        long depts    = employees.stream().map(e -> e.getDepartment() != null ? e.getDepartment() : "")
//                .distinct().filter(d -> !d.isBlank()).count();
//
//        PdfPTable kpi = new PdfPTable(4);
//        kpi.setWidthPercentage(100);
//        kpi.setSpacingAfter(10f);
//
//        kpi.addCell(kpiCard("Total Employees",    String.valueOf(total),    NAVY));
//        kpi.addCell(kpiCard("Active Employees",   String.valueOf(active),   GREEN_DARK));
//        kpi.addCell(kpiCard("Inactive Employees", String.valueOf(inactive), RED_DARK));
//        kpi.addCell(kpiCard("Departments",        String.valueOf(depts),    new Color(100, 120, 150)));
//
//        return kpi;
//    }
//
//    private PdfPCell kpiCard(String label, String value, Color color) {
//        PdfPTable card = new PdfPTable(1);
//        card.setWidthPercentage(100);
//
//        // Label row — colored bg, white text
//        PdfPCell labelCell = new PdfPCell(new Phrase(label,
//                new Font(Font.HELVETICA, 9, Font.BOLD, Color.WHITE)));
//        labelCell.setBackgroundColor(color);
//        labelCell.setPadding(6f);
//        labelCell.setHorizontalAlignment(Element.ALIGN_CENTER);
//        labelCell.setBorder(Rectangle.NO_BORDER);
//        card.addCell(labelCell);
//
//        // Value row — white bg, big bold number
//        PdfPCell valueCell = new PdfPCell(new Phrase(value,
//                new Font(Font.HELVETICA, 22, Font.BOLD, color)));
//        valueCell.setPadding(8f);
//        valueCell.setHorizontalAlignment(Element.ALIGN_CENTER);
//        valueCell.setBorderColor(color);
//        card.addCell(valueCell);
//
//        PdfPCell outer = new PdfPCell();
//        outer.addElement(card);
//        outer.setPadding(4f);
//        outer.setBorderColor(new Color(220, 220, 220));
//        return outer;
//    }
//
//    /* ═══════════════════════ MAIN SECTION ═══════════════════════════
//       Left col (60%): Employee List table
//       Right col (40%): Department bar chart + Bug Technician table
//    ═══════════════════════════════════════════════════════════════════ */
//    private PdfPTable buildMainTable( List<Employee> employees,
//                                List<BugTechnician> technicians) throws Exception {
//
//        PdfPTable main = new PdfPTable(new float[]{3f, 2f});
//        main.setWidthPercentage(100);
//        main.setSpacingAfter(10f);
//
//        // LEFT — Employee List table
//        PdfPCell leftCell = new PdfPCell();
//        leftCell.setBorder(Rectangle.NO_BORDER);
//        leftCell.setPadding(4f);
//        leftCell.addElement(buildEmployeeListTable(employees));
//        main.addCell(leftCell);
//
//        // RIGHT — Dept chart + Bug Technician table stacked
//        PdfPCell rightCell = new PdfPCell();
//        rightCell.setBorder(Rectangle.NO_BORDER);
//        rightCell.setPadding(4f);
//        rightCell.addElement(buildDeptChart(employees));
//        rightCell.addElement(buildBugTechTable(technicians));
//        main.addCell(rightCell);
//
//        return main;
//    }
//
//    /* ─────────────── EMPLOYEE LIST TABLE ──────────────────────────── */
//    private PdfPTable buildEmployeeListTable(List<Employee> employees) {
//        PdfPTable t = new PdfPTable(7);
//        t.setWidthPercentage(100);
//        try { t.setWidths(new float[]{0.5f, 1.2f, 1.5f, 1.2f, 1.2f, 1f, 1f}); } catch (Exception ignored) {}
//        t.setSpacingAfter(8f);
//
//        // Section heading spanning all columns
//        PdfPCell heading = new PdfPCell(new Phrase("  Employee List",
//                new Font(Font.HELVETICA, 10, Font.BOLD, Color.WHITE)));
//        heading.setColspan(7);
//        heading.setBackgroundColor(NAVY);
//        heading.setPadding(6f);
//        heading.setBorder(Rectangle.NO_BORDER);
//        t.addCell(heading);
//
//        // Column headers
//        t.addCell(th("S.No"));
//        t.addCell(th("Name"));
//        t.addCell(th("Email"));
//        t.addCell(th("Department"));
//        t.addCell(th("Designation"));
//        t.addCell(th("Status"));
//        t.addCell(th("Created By"));
//
//        int i = 1;
//        for (Employee e : employees) {
//            boolean alt = (i % 2 == 0);
//            t.addCell(td(String.valueOf(i), alt));
//            t.addCell(td(safe(e.getName()), alt));
//            t.addCell(td(safe(e.getEmail()), alt));
//            t.addCell(td(safe(e.getDepartment()), alt));
//            t.addCell(td(safe(e.getDesignation()), alt));
//            t.addCell(statusBadgeCell(Boolean.TRUE.equals(e.getActive()), alt));
//            t.addCell(td(safe(e.getCreatedBy()), alt));
//            i++;
//        }
//        return t;
//    }
//
//    /* ─────────────── DEPARTMENT BAR CHART ─────────────────────────── */
//    private PdfPTable buildDeptChart(List<Employee> employees) {
//        // Title
//        PdfPTable wrapper = new PdfPTable(1);
//        wrapper.setWidthPercentage(100);
//        wrapper.setSpacingAfter(8f);
//
//        PdfPCell title = new PdfPCell(new Phrase("Employees per Department",
//                new Font(Font.HELVETICA, 9, Font.BOLD, Color.DARK_GRAY)));
//        title.setBorder(Rectangle.NO_BORDER);
//        title.setPaddingBottom(4f);
//        wrapper.addCell(title);
//
//        // Count per department
//        Map<String, Long> deptMap = employees.stream()
//                .filter(e -> e.getDepartment() != null && !e.getDepartment().isBlank())
//                .collect(Collectors.groupingBy(
//                        e -> e.getDepartment().trim().toLowerCase(),
//                        Collectors.counting()));
//
//        if (deptMap.isEmpty()) {
//            PdfPCell empty = new PdfPCell(new Phrase("No department data", normal()));
//            empty.setBorder(Rectangle.NO_BORDER);
//            wrapper.addCell(empty);
//            return wrapper;
//        }
//
//        long max = deptMap.values().stream().mapToLong(Long::longValue).max().orElse(1);
//
//        // Draw bars as table rows
//        PdfPTable chart = new PdfPTable(new float[]{1.2f, 3f, 0.4f});
//        chart.setWidthPercentage(100);
//
//        for (Map.Entry<String, Long> entry : deptMap.entrySet()) {
//            // Dept name
//            PdfPCell deptName = new PdfPCell(new Phrase(
//                    entry.getKey().substring(0,1).toUpperCase() + entry.getKey().substring(1)));
//            deptName.setBorder(Rectangle.NO_BORDER);
//            deptName.setVerticalAlignment(Element.ALIGN_MIDDLE);
//            deptName.setPadding(2f);
//            chart.addCell(deptName);
//
//            // Bar — width proportional to count
//            float barPct = (float) entry.getValue() / max * 100f;
//            PdfPTable barWrapper = new PdfPTable(new float[]{barPct, 100f - barPct < 1 ? 1f : 100f - barPct});
//            barWrapper.setWidthPercentage(100);
//            PdfPCell bar = new PdfPCell(new Phrase(" "));
//            bar.setBackgroundColor(NAVY);
//            bar.setFixedHeight(12f);
//            bar.setBorder(Rectangle.NO_BORDER);
//            barWrapper.addCell(bar);
//            PdfPCell empty = new PdfPCell(new Phrase(" "));
//            empty.setBorder(Rectangle.NO_BORDER);
//            barWrapper.addCell(empty);
//            PdfPCell barCell = new PdfPCell();
//            barCell.addElement(barWrapper);
//            barCell.setBorder(Rectangle.NO_BORDER);
//            barCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
//            barCell.setPadding(2f);
//            chart.addCell(barCell);
//
//            // Count number
//            PdfPCell countCell = new PdfPCell(new Phrase(String.valueOf(entry.getValue()),
//                    new Font(Font.HELVETICA, 8, Font.BOLD)));
//            countCell.setBorder(Rectangle.NO_BORDER);
//            countCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
//            countCell.setPadding(2f);
//            chart.addCell(countCell);
//        }
//
//        PdfPCell chartCell = new PdfPCell();
//        chartCell.addElement(chart);
//        chartCell.setBorder(Rectangle.BOX);
//        chartCell.setBorderColor(BORDER);
//        chartCell.setPadding(6f);
//        wrapper.addCell(chartCell);
//
//        return wrapper;
//    }
//
//    /* ─────────────── BUG TECHNICIAN TABLE ─────────────────────────── */
//    private PdfPTable buildBugTechTable(List<BugTechnician> list) {
//        // 4 columns only — S.No | Name | Role | Status | Sign In
//        PdfPTable t = new PdfPTable(5);
//        t.setWidthPercentage(100);
//        try { t.setWidths(new float[]{0.4f, 1.3f, 1.0f, 0.9f, 1.2f}); } catch (Exception ignored) {}
//
//        // Section heading
//        PdfPCell heading = new PdfPCell(new Phrase("  Bug Technician Assignments",
//                new Font(Font.HELVETICA, 9, Font.BOLD, Color.WHITE)));
//        heading.setColspan(5);
//        heading.setBackgroundColor(NAVY);
//        heading.setPadding(5f);
//        heading.setBorder(Rectangle.NO_BORDER);
//        t.addCell(heading);
//
//        t.addCell(th("S.No"));
//        t.addCell(th("Name"));
//        t.addCell(th("Role"));
//        t.addCell(th("Status"));
//        t.addCell(th("Sign In"));   // time when technician was added via addUpdate
//
//        int i = 1;
//        for (BugTechnician bt : list) {
//            boolean alt = (i % 2 == 0);
//            t.addCell(tdSmall(String.valueOf(i), alt));
//            t.addCell(tdSmall(safe(bt.getName()), alt));
//            t.addCell(tdSmall(safe(bt.getRole()), alt));
//            t.addCell(signStatusCell(safe(bt.getStatus()), alt));
//            t.addCell(tdSmall(safe(bt.getSignIn()), alt));  // auto-set signIn from controller
//            i++;
//        }
//        return t;
//    }
//
//    /* ─────────────── BOTTOM BUTTONS ───────────────────────────────── */
//    private void addBottomButtons(Document doc) throws Exception {
//        PdfPTable btns = new PdfPTable(3);
//        btns.setWidthPercentage(60);
//        btns.setHorizontalAlignment(Element.ALIGN_CENTER);
//        btns.setSpacingBefore(16f);
//        try { btns.setWidths(new float[]{2f, 0.3f, 2f}); } catch (Exception ignored) {}
//
//        // Go to Employee Portal button
//        Chunk portalChunk = new Chunk("  \uD83D\uDDC2  Go to Employee Portal  ", btnFont(Color.WHITE));
//        portalChunk.setAnchor("http://localhost:8080/swagger-ui/index.html");
//        PdfPCell portalBtn = new PdfPCell(new Phrase(portalChunk));
//        portalBtn.setBackgroundColor(BLUE_BTN);
//        portalBtn.setPadding(8f);
//        portalBtn.setBorder(Rectangle.NO_BORDER);
//        portalBtn.setHorizontalAlignment(Element.ALIGN_CENTER);
//        btns.addCell(portalBtn);
//
//        // Spacer
//        PdfPCell spacer = new PdfPCell(new Phrase(" "));
//        spacer.setBorder(Rectangle.NO_BORDER);
//        btns.addCell(spacer);
//
//        // Download Excel button
//        Chunk excelChunk = new Chunk("  \u2B07  Download Excel  ", btnFont(Color.WHITE));
//        excelChunk.setAnchor("http://localhost:8080/employee/sampleEmployeeExcelFileDownload");
//        PdfPCell excelBtn = new PdfPCell(new Phrase(excelChunk));
//        excelBtn.setBackgroundColor(GREEN_BTN);
//        excelBtn.setPadding(8f);
//        excelBtn.setBorder(Rectangle.NO_BORDER);
//        excelBtn.setHorizontalAlignment(Element.ALIGN_CENTER);
//        btns.addCell(excelBtn);
//
//        doc.add(btns);
//    }
//
//    /* ─────────────── STATUS BADGE CELL ────────────────────────────── */
//    private PdfPCell statusBadgeCell(boolean active, boolean alt) {
//        Color bg   = active ? new Color(41, 128, 185) : ORANGE;
//        String txt = active ? "Active" : "Inactive";
//
//        PdfPCell outer = new PdfPCell();
//        outer.setBorderColor(BORDER);
//        outer.setPadding(3f);
//        if (alt) outer.setBackgroundColor(ROW_ALT_BG);
//
//        PdfPTable bw = new PdfPTable(1);
//        bw.setWidthPercentage(80f);
//        bw.setHorizontalAlignment(Element.ALIGN_CENTER);
//        PdfPCell inner = new PdfPCell(new Phrase(txt,
//                new Font(Font.HELVETICA, 8, Font.BOLD, Color.WHITE)));
//        inner.setBackgroundColor(bg);
//        inner.setHorizontalAlignment(Element.ALIGN_CENTER);
//        inner.setBorder(Rectangle.NO_BORDER);
//        inner.setPadding(3f);
//        bw.addCell(inner);
//        outer.addElement(bw);
//        return outer;
//    }
//
//    /* ─────────────── SIGN ON / SIGN OFF TEXT CELL ──────────────────── */
//    private PdfPCell signStatusCell(String status, boolean alt) {
//        Color c = status.equalsIgnoreCase("SIGN ON") ? SIGN_ON_CLR :
//                status.equalsIgnoreCase("SIGN OFF") ? SIGN_OFF_CLR : Color.BLACK;
//        PdfPCell cell = new PdfPCell(new Phrase(status,
//                new Font(Font.HELVETICA, 8, Font.BOLD, c)));
//        cell.setPadding(3f);
//        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
//        cell.setBorderColor(BORDER);
//        if (alt) cell.setBackgroundColor(ROW_ALT_BG);
//        return cell;
//    }
//
//    /* ─────────────── VIEW BUTTON ───────────────────────────────────── */
//    private PdfPCell viewBtn(String imageUrl) {
//        PdfPCell outer = new PdfPCell();
//        outer.setBorderColor(BORDER);
//        outer.setPadding(3f);
//
//        if (imageUrl == null || imageUrl.isBlank()) {
//            outer.addElement(new Phrase("-", normal()));
//            return outer;
//        }
//
//        Chunk chunk = new Chunk("  \uD83D\uDD12 View  ",
//                new Font(Font.HELVETICA, 8, Font.BOLD, Color.WHITE));
//        chunk.setAnchor(imageUrl);
//        PdfPCell btn = new PdfPCell(new Phrase(chunk));
//        btn.setBackgroundColor(BLUE_BTN);
//        btn.setBorder(Rectangle.NO_BORDER);
//        btn.setPadding(3f);
//        btn.setHorizontalAlignment(Element.ALIGN_CENTER);
//
//        PdfPTable bw = new PdfPTable(1);
//        bw.setWidthPercentage(100f);
//        bw.addCell(btn);
//
//        outer.addElement(bw);
//        return outer;
//    }
//
//    /* ─────────────── TABLE HELPERS ────────────────────────────────── */
//    // Column header cell
//    private PdfPCell th(String text) {
//        PdfPCell c = new PdfPCell(new Phrase(text,
//                new Font(Font.HELVETICA, 9, Font.BOLD)));
//        c.setBackgroundColor(COL_HDR_BG);
//        c.setPadding(4f);
//        c.setHorizontalAlignment(Element.ALIGN_CENTER);
//        c.setBorderColor(BORDER);
//        return c;
//    }
//
//    // Normal data cell
//    private PdfPCell td(String text, boolean alt) {
//        PdfPCell c = new PdfPCell(new Phrase(text, normal()));
//        c.setPadding(4f);
//        c.setBorderColor(BORDER);
//        if (alt) c.setBackgroundColor(ROW_ALT_BG);
//        return c;
//    }
//
//    // Small data cell for right-side tables
//    private PdfPCell tdSmall(String text, boolean alt) {
//        PdfPCell c = new PdfPCell(new Phrase(text,
//                new Font(Font.HELVETICA, 8)));
//        c.setPadding(3f);
//        c.setBorderColor(BORDER);
//        if (alt) c.setBackgroundColor(ROW_ALT_BG);
//        return c;
//    }
//
//    /* ─────────────── FONTS ─────────────────────────────────────────── */
//    private Font normal()          { return new Font(Font.HELVETICA, 9); }
//    private Font btnFont(Color c)  { return new Font(Font.HELVETICA, 10, Font.BOLD, c); }
//
//    /* ─────────────── DATE ──────────────────────────────────────────── */
//    private String date() { return new SimpleDateFormat("dd/MM/yyyy").format(new Date()); }
//
//    /* ─────────────── NULL-SAFE ─────────────────────────────────────── */
//    private String safe(String s) { return (s == null || s.isBlank()) ? "-" : s; }
//
//    /* ─────────────── FOOTER ────────────────────────────────────────── */
//    class Footer extends PdfPageEventHelper {
//        public void onEndPage(PdfWriter writer, Document doc) {
//            float centerX = (doc.right() + doc.left()) / 2;
//            float bottomY = doc.bottom() - 10;
//
//            // Page number
//            ColumnText.showTextAligned(writer.getDirectContent(),
//                    Element.ALIGN_CENTER,
//                    new Phrase("Page " + writer.getPageNumber() + " of  |  www.companysite.com",
//                            new Font(Font.HELVETICA, 8, Font.NORMAL, Color.GRAY)),
//                    centerX, bottomY, 0);
//        }
//    }
//}
//import com.example.demoapi.entity.BugTechnician;
//import com.example.demoapi.entity.Employee;
//import com.lowagie.text.*;
//import com.lowagie.text.Font;
//import com.lowagie.text.Image;
//import com.lowagie.text.Rectangle;
//import com.lowagie.text.pdf.*;
//import org.springframework.stereotype.Service;
//
//import java.awt.*;
//import java.io.ByteArrayOutputStream;
//import java.text.SimpleDateFormat;
//import java.time.Duration;
//import java.time.LocalTime;
//import java.time.format.DateTimeFormatter;
//import java.util.Date;
//import java.util.List;
//
//@Service
//public class EmployeeReportPdfService {
//
//    /* ─────────────────────────── COLOURS ─────────────────────────── */
//    private static final Color COL_HDR_BG  = new Color(220, 220, 220);  // grey  — column headers & section bars
//    private static final Color ROW_ALT_BG  = new Color(245, 245, 245);  // light — zebra stripe rows
//    private static final Color BORDER      = new Color(180, 180, 180);  // grey  — all table borders
//    private static final Color GREEN       = new Color(39,  174,  96);  // green — ACTIVE badge
//    private static final Color RED         = new Color(231,  76,  60);  // red   — INACTIVE badge
//    private static final Color BADGE_GREEN = new Color(46,  204, 113);  // green — RUNNING badge
//    private static final Color BLUE_BTN    = new Color(41,  128, 185);  // blue  — View File / View Map buttons
//    private static final Color ACCENT_LINE = new Color(139,  90,  43);  // brown — vertical bar left of headings
//    private static final Color LABEL_BG    = new Color(210, 210, 210);  // grey  — info block label cells
//    private static final Color VALUE_BG    = new Color(255, 255, 255);  // white — info block value cells
//
//    /* ─────────────────────────── ENTRY POINT ─────────────────────── */
//    public byte[] generatePdf(List<Employee> employees, List<BugTechnician> technicians) throws Exception {
//
//        ByteArrayOutputStream out = new ByteArrayOutputStream();
//        Document doc = new Document(PageSize.A4.rotate(), 25, 25, 35, 35);
//        PdfWriter writer = PdfWriter.getInstance(doc, out);
//        writer.setPageEvent(new Footer());
//
//        doc.open();
//
//        addHeader(doc);
//        doc.add(Chunk.NEWLINE);
//
//        addBasicInfo(doc, employees);
//        addContactInfo(doc, employees);
//        addJobInfo(doc, employees);
//        addAuditInfo(doc, employees);
//        addBugTechnicianInfo(doc, technicians);
//
//        // Thank You — after last table ends, not in footer
//        Paragraph thankYou = new Paragraph("Thank You",
//                new Font(Font.HELVETICA, 9, Font.ITALIC, new Color(100, 100, 100)));
//        thankYou.setAlignment(Element.ALIGN_CENTER);
//        thankYou.setSpacingBefore(10f);
//        doc.add(thankYou);
//
//        doc.close();
//        return out.toByteArray();
//    }
//
//    /* ═══════════════════════════ HEADER ════════════════════════════ */
//    private void addHeader(Document doc) throws Exception {
//
//        PdfPTable head = new PdfPTable(3);
//        head.setWidthPercentage(100);
//        head.setWidths(new float[]{1, 3, 1});
//
//        // LEFT — project logo + "Employee" below, mirrors right side exactly
//        PdfPCell left = new PdfPCell();
//        left.setBorder(Rectangle.NO_BORDER);
//        left.setVerticalAlignment(Element.ALIGN_TOP);
//        left.setHorizontalAlignment(Element.ALIGN_LEFT);
//        try {
//            Image projLogo = Image.getInstance("src/main/resources/static/images/project_logo.png");
//            projLogo.scaleToFit(55, 55);
//            projLogo.setAlignment(Image.ALIGN_LEFT);
//            left.addElement(projLogo);
//        } catch (Exception ignored) {}
//        Paragraph empLabel = new Paragraph("Employee", bold());
//        empLabel.setAlignment(Element.ALIGN_LEFT);
//        left.addElement(empLabel);
//        head.addCell(left);
//
//        // CENTRE — report title + city
//        PdfPCell mid = new PdfPCell();
//        mid.setBorder(Rectangle.NO_BORDER);
//        mid.setHorizontalAlignment(Element.ALIGN_CENTER);
//        mid.setVerticalAlignment(Element.ALIGN_MIDDLE);
//        Paragraph title = new Paragraph("EMPLOYEE SUMMARY REPORT", title());
//        title.setAlignment(Element.ALIGN_CENTER);
//        Paragraph city = new Paragraph("Hyderabad", sub());
//        city.setAlignment(Element.ALIGN_CENTER);
//        mid.addElement(title);
//        mid.addElement(city);
//        head.addCell(mid);
//
//        // RIGHT — company logo right-aligned above company name + date
//        PdfPCell right = new PdfPCell();
//        right.setBorder(Rectangle.NO_BORDER);
//        right.setHorizontalAlignment(Element.ALIGN_RIGHT);
//        right.setVerticalAlignment(Element.ALIGN_TOP);
//        try {
//            Image compLogo = Image.getInstance("src/main/resources/static/images/company_logo.png");
//            compLogo.scaleToFit(55, 55);
//            compLogo.setAlignment(Image.ALIGN_RIGHT);
//            right.addElement(compLogo);
//        } catch (Exception ignored) {}
//        Paragraph compName = new Paragraph("MindCoin Services Pvt Ltd", bold());
//        compName.setAlignment(Element.ALIGN_RIGHT);
//        Paragraph createdDate = new Paragraph("Created Date : " + date(), normal());
//        createdDate.setAlignment(Element.ALIGN_RIGHT);
//        right.addElement(compName);
//        right.addElement(createdDate);
//        head.addCell(right);
//
//        doc.add(head);
//    }
//
//    /* ═══════════════════════════════════════════════════════════════════
//       REPORT INFO BLOCK
//       FIX: 4-column layout — grey label | white value | grey label | white value
//             Last row: Location + View Map on left | Status + RUNNING on right
//    ═══════════════════════════════════════════════════════════════════ */
//    private PdfPTable reportInfoBlock() {
//
//        // 4 columns: label | value | label | value
//        PdfPTable table = new PdfPTable(new float[]{1.2f, 2f, 1.2f, 2f});
//        table.setWidthPercentage(100);
//        table.setSpacingBefore(3f);
//        table.setSpacingAfter(2f);
//
//        // Row 1: Created By | Admin | Time | 03:18 pm
//        table.addCell(labelCell("Created By"));
//        table.addCell(valueCell("Admin"));
//        table.addCell(labelCell("Time"));
//        table.addCell(valueCell(time()));
//
//        // Row 2: From Date | 01-02-2026 | To Date | today
//        table.addCell(labelCell("From Date"));
//        table.addCell(valueCell("01-02-2026"));
//        table.addCell(labelCell("To Date"));
//        table.addCell(valueCell(date()));
//
//        // Row 3 LEFT: Location label | "Hyderabad  [View Map]"
//        table.addCell(labelCell("Location"));
//
//        // Location value cell — text + blue View Map button side by side
//        PdfPCell locValueCell = new PdfPCell();
//        locValueCell.setBackgroundColor(VALUE_BG);
//        locValueCell.setBorderColor(BORDER);
//        locValueCell.setPadding(4f);
//        PdfPTable locInner = new PdfPTable(new float[]{2.5f, 1f});
//        locInner.setWidthPercentage(100);
//        PdfPCell locText = new PdfPCell(new Phrase("Hyderabad", normal()));
//        locText.setBorder(Rectangle.NO_BORDER);
//        locText.setVerticalAlignment(Element.ALIGN_MIDDLE);
//        locInner.addCell(locText);
//        // Clickable View Map button
//        Chunk mapChunk = new Chunk("  View Map  ", white());
//        mapChunk.setAnchor("https://www.google.com/maps/place/Hyderabad,+Telangana");
//        PdfPCell mapBtn = new PdfPCell(new Phrase(mapChunk));
//        mapBtn.setBackgroundColor(BLUE_BTN);
//        mapBtn.setBorderColor(BORDER);
//        mapBtn.setPadding(3f);
//        mapBtn.setHorizontalAlignment(Element.ALIGN_CENTER);
//        mapBtn.setVerticalAlignment(Element.ALIGN_MIDDLE);
//        locInner.addCell(mapBtn);
//        locValueCell.addElement(locInner);
//        table.addCell(locValueCell);
//
//        // Row 3 RIGHT: Status label | RUNNING badge
//        table.addCell(labelCell("Status"));
//
//        // Status value cell — RUNNING badge button-sized
//        PdfPCell statusValueCell = new PdfPCell();
//        statusValueCell.setBackgroundColor(VALUE_BG);
//        statusValueCell.setBorderColor(BORDER);
//        statusValueCell.setPadding(4f);
//        PdfPTable statusInner = new PdfPTable(new float[]{1f, 2f});
//        statusInner.setWidthPercentage(100);
//        PdfPCell runningBadge = new PdfPCell(new Phrase("  RUNNING  ", white()));
//        runningBadge.setBackgroundColor(BADGE_GREEN);
//        runningBadge.setBorderColor(BORDER);
//        runningBadge.setPadding(3f);
//        runningBadge.setHorizontalAlignment(Element.ALIGN_CENTER);
//        statusInner.addCell(runningBadge);
//        PdfPCell statusEmpty = new PdfPCell(new Phrase(""));
//        statusEmpty.setBorder(Rectangle.NO_BORDER);
//        statusInner.addCell(statusEmpty);
//        statusValueCell.addElement(statusInner);
//        table.addCell(statusValueCell);
//
//        return table;
//    }
//
//    /* ═══════════════════════ SECTION 2 — BASIC ══════════════════════ */
//    private void addBasicInfo(Document doc, List<Employee> list) throws Exception {
//
//        doc.add(sectionBar("1.  Report Information"));
//        doc.add(reportInfoBlock());
//
//        doc.add(sectionBar("2.  Basic Information"));
//
//        PdfPTable t = table(5);
//        t.addCell(colHeader("S.No"));
//        t.addCell(colHeader("Date Time"));
//        t.addCell(colHeader("UUID"));
//        t.addCell(colHeader("Name"));
//        t.addCell(colHeader("Status"));
//
//        int i = 1;
//        for (Employee e : list) {
//            boolean alt = (i % 2 == 0);
//            t.addCell(dataCell(String.valueOf(i), alt));
//            t.addCell(dataCell(now(), alt));
//            t.addCell(dataCell(safe(e.getUuid()), alt));
//            t.addCell(dataCell(safe(e.getName()), alt));
//            t.addCell(activeBadge(Boolean.TRUE.equals(e.getActive())));
//            i++;
//        }
//        doc.add(t);
//    }
//
//    /* ═══════════════════════ SECTION 3 — CONTACT ════════════════════ */
//    private void addContactInfo(Document doc, List<Employee> list) throws Exception {
//
//        doc.add(sectionBar("3.  Contact Information"));
//
//        PdfPTable t = table(5);
//        t.addCell(colHeader("S.No"));
//        t.addCell(colHeader("Date Time"));
//        t.addCell(colHeader("Email"));
//        t.addCell(colHeader("Mobile"));
//        t.addCell(colHeader("Status"));
//
//        int i = 1;
//        for (Employee e : list) {
//            boolean alt = (i % 2 == 0);
//            t.addCell(dataCell(String.valueOf(i), alt));
//            t.addCell(dataCell(now(), alt));
//            t.addCell(dataCell(safe(e.getEmail()), alt));
//            t.addCell(dataCell(safe(e.getMobile()), alt));
//            t.addCell(activeBadge(Boolean.TRUE.equals(e.getActive())));
//            i++;
//        }
//        doc.add(t);
//    }
//
//    /* ═══════════════════════ SECTION 4 — JOB ════════════════════════ */
//    private void addJobInfo(Document doc, List<Employee> list) throws Exception {
//
//        doc.add(sectionBar("4.  Job Information"));
//
//        PdfPTable t = table(5);
//        t.addCell(colHeader("S.No"));
//        t.addCell(colHeader("Date Time"));
//        t.addCell(colHeader("Department"));
//        t.addCell(colHeader("Designation"));
//        t.addCell(colHeader("Status"));
//
//        int i = 1;
//        for (Employee e : list) {
//            String dept  = safe(e.getDepartment());
//            String desig = safe(e.getDesignation());
//            if (dept.equals("-") && desig.equals("-")) { i++; continue; }
//            boolean alt = (i % 2 == 0);
//            t.addCell(dataCell(String.valueOf(i), alt));
//            t.addCell(dataCell(now(), alt));
//            t.addCell(dataCell(dept, alt));
//            t.addCell(dataCell(desig, alt));
//            t.addCell(activeBadge(Boolean.TRUE.equals(e.getActive())));
//            i++;
//        }
//        doc.add(t);
//    }
//
//    /* ═══════════════════════ SECTION 5 — AUDIT ══════════════════════ */
//    private void addAuditInfo(Document doc, List<Employee> list) throws Exception {
//
//        doc.add(sectionBar("5.  Audit Information"));
//
//        PdfPTable t = table(6);
//        t.addCell(colHeader("S.No"));
//        t.addCell(colHeader("Date Time"));
//        t.addCell(colHeader("Created At"));
//        t.addCell(colHeader("Updated At"));
//        t.addCell(colHeader("Created By"));
//        t.addCell(colHeader("Status"));
//
//        int i = 1;
//        for (Employee e : list) {
//            boolean alt = (i % 2 == 0);
//            t.addCell(dataCell(String.valueOf(i), alt));
//            t.addCell(dataCell(now(), alt));
//            t.addCell(dataCell(safe(e.getCreatedAt()), alt));
//            t.addCell(dataCell(safe(e.getUpdatedAt()), alt));
//            t.addCell(dataCell(safe(e.getCreatedBy()), alt));
//            t.addCell(activeBadge(Boolean.TRUE.equals(e.getActive())));
//            i++;
//        }
//        doc.add(t);
//    }
//
//    // ═══════════════════════ SECTION 6 — BUG TECHNICIAN ═════════════
//
//    private void addBugTechnicianInfo(Document doc, List<BugTechnician> list) throws Exception {
//
//        doc.add(sectionBar("6.  Bug Technician Information"));
//
//        PdfPTable t = table(10);
//        // Column widths — give more space to name, less to buttons
//        t.setWidths(new float[]{0.4f, 1.5f, 1.2f, 1.0f, 0.9f, 1.3f, 0.9f, 1.3f, 0.9f, 1.0f});
//
//        t.addCell(colHeader("S.No"));
//        t.addCell(colHeader("Date Time"));
//        t.addCell(colHeader("Name"));
//        t.addCell(colHeader("Role"));
//        t.addCell(colHeader("Status"));
//        t.addCell(colHeader("Sign In"));
//        t.addCell(colHeader("Sign In Img"));
//        t.addCell(colHeader("Sign Off"));
//        t.addCell(colHeader("Sign Off Img"));
//        t.addCell(colHeader("Duration"));
//
//        int i = 1;
//        for (BugTechnician bt : list) {
//            boolean alt = (i % 2 == 0);
//            t.addCell(dataCell(String.valueOf(i), alt));
//            t.addCell(dataCell(now(), alt));
//            t.addCell(dataCell(safe(bt.getName()), alt));
//            t.addCell(dataCell(safe(bt.getRole()), alt));
//            t.addCell(statusTextCell(safe(bt.getStatus()),alt));
//            t.addCell(dataCell(safe(bt.getSignIn()), alt));
//            t.addCell(viewFileBtn(bt.getSignInImg()));
//            t.addCell(dataCell(safe(bt.getSignOff()), alt));
//            t.addCell(viewFileBtn(bt.getSignOffImg()));
////            t.addCell(dataCell(safe(bt.getDuration()), alt));
//            String duration = "-";
//
//            if (bt.getSignIn() != null && bt.getSignOff() != null
//                    && !bt.getSignIn().equals("-")
//                    && !bt.getSignOff().equals("-")) {
//
//                try {
//                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm:ss");
//
//                    LocalTime signIn = LocalTime.parse(bt.getSignIn(), formatter);
//                    LocalTime signOff = LocalTime.parse(bt.getSignOff(), formatter);
//
//                    Duration diff = Duration.between(signIn, signOff);
//
//                    long hours = diff.toHours();
//                    long minutes = diff.toMinutes() % 60;
//                    long seconds = diff.getSeconds() % 60;
//
//                    duration = String.format("%02d:%02d:%02d", hours, minutes, seconds);
//
//                } catch (Exception e) {
//                    duration = "-";
//                }
//            }
//
//            t.addCell(dataCell(duration, alt));
//            i++;
//        }
//        doc.add(t);
//    }
//
//    /* ─────────────── STATUS TEXT CELL — plain, no button ──────────── */
//    // FIX: no badge/button — just colored bold text inside normal cell
//    private PdfPCell statusTextCell(String status, boolean alt) {
//        Color textColor;
//        if (status.equalsIgnoreCase("SIGN ON"))       textColor = GREEN;
//        else if (status.equalsIgnoreCase("SIGN OFF"))  textColor = RED;
//        else                                            textColor = Color.BLACK;
//
//        Font f = new Font(Font.HELVETICA, 9, Font.BOLD, textColor);
//        PdfPCell c = new PdfPCell(new Phrase(status, f));
//        c.setPadding(4f);
//        c.setHorizontalAlignment(Element.ALIGN_CENTER);
//        c.setBorderColor(BORDER);
//        if (alt) c.setBackgroundColor(ROW_ALT_BG);
//        return c;
//    }
//    /* ─────────────── VIEW FILE BUTTON — blue, links to image ───────── */
//    private PdfPCell viewFileBtn(String imageUrl) {
//        PdfPCell outer = new PdfPCell();
//        outer.setBorderColor(BORDER);
//        outer.setPadding(3f);
//
//        if (imageUrl == null || imageUrl.isBlank()) {
//            outer.addElement(new Phrase("-", normal()));
//            return outer;
//        }
//
//        PdfPTable btnWrapper = new PdfPTable(1);
//        btnWrapper.setWidthPercentage(85f);
//        btnWrapper.setHorizontalAlignment(Element.ALIGN_CENTER);
//
//        Chunk fileChunk = new Chunk("  View File  ", white());
//        fileChunk.setAnchor(imageUrl);   // clicking opens the image URL
//
//        PdfPCell btnCell = new PdfPCell(new Phrase(fileChunk));
//        btnCell.setBackgroundColor(BLUE_BTN);
//        btnCell.setBorderColor(BORDER);
//        btnCell.setPadding(4f);
//        btnCell.setHorizontalAlignment(Element.ALIGN_CENTER);
//        btnWrapper.addCell(btnCell);
//
//        outer.addElement(btnWrapper);
//        return outer;
//    }
//    /* ─────────────── SECTION TITLE BAR ────────────────────────────── */
//    private PdfPTable sectionBar(String text) {
//        PdfPTable wrapper = new PdfPTable(new float[]{0.5f, 99.5f});
//        wrapper.setWidthPercentage(100);
//        wrapper.setSpacingBefore(5f);
//        wrapper.setSpacingAfter(0f);
//
//        // Brown vertical bar on left
//        PdfPCell accentBar = new PdfPCell(new Phrase(" "));
//        accentBar.setBackgroundColor(ACCENT_LINE);
//        accentBar.setBorder(Rectangle.NO_BORDER);
//        accentBar.setPadding(0f);
//        wrapper.addCell(accentBar);
//
//        // Grey background, black bold, no border
//        PdfPCell heading = new PdfPCell(new Phrase("  " + text, blackBold()));
//        heading.setBackgroundColor(COL_HDR_BG);
//        heading.setPadding(5f);
//        heading.setBorder(Rectangle.NO_BORDER);
//        wrapper.addCell(heading);
//
//        return wrapper;
//    }
//
//    /* ─────────────── LABEL CELL — grey, bold (info block) ─────────── */
//    private PdfPCell labelCell(String text) {
//        PdfPCell c = new PdfPCell(new Phrase(text, bold()));
//        c.setBackgroundColor(LABEL_BG);
//        c.setPadding(5f);
//        c.setBorderColor(BORDER);
//        c.setVerticalAlignment(Element.ALIGN_MIDDLE);
//        return c;
//    }
//
//    /* ─────────────── VALUE CELL — white, normal (info block) ──────── */
//    private PdfPCell valueCell(String text) {
//        PdfPCell c = new PdfPCell(new Phrase(text, normal()));
//        c.setBackgroundColor(VALUE_BG);
//        c.setPadding(5f);
//        c.setBorderColor(BORDER);
//        c.setVerticalAlignment(Element.ALIGN_MIDDLE);
//        return c;
//    }
//
//    /* ─────────────── COLUMN HEADER ────────────────────────────────── */
//    private PdfPCell colHeader(String text) {
//        PdfPCell c = new PdfPCell(new Phrase(text, bold()));
//        c.setBackgroundColor(COL_HDR_BG);
//        c.setPadding(4f);
//        c.setHorizontalAlignment(Element.ALIGN_CENTER);
//        c.setBorderColor(BORDER);
//        return c;
//    }
//
//    /* ─────────────── DATA CELL ─────────────────────────────────────── */
//    private PdfPCell dataCell(String text, boolean alt) {
//        PdfPCell c = new PdfPCell(new Phrase(text, normal()));
//        c.setPadding(4f);
//        c.setHorizontalAlignment(Element.ALIGN_LEFT);
//        c.setBorderColor(BORDER);
//        if (alt) c.setBackgroundColor(ROW_ALT_BG);
//        return c;
//    }
//
//    /* ─────────────── ACTIVE / INACTIVE BADGE ──────────────────────── */
//    private PdfPCell activeBadge(boolean active) {
//        Color color = active ? GREEN : RED;
//        String txt  = active ? "ACTIVE" : "INACTIVE";
//
//        PdfPCell outer = new PdfPCell();
//        outer.setBorderColor(BORDER);
//        outer.setPadding(3f);
//
//        PdfPTable bw = new PdfPTable(1);
//        bw.setWidthPercentage(55f);
//        bw.setHorizontalAlignment(Element.ALIGN_CENTER);
//
//        PdfPCell inner = new PdfPCell(new Phrase("  " + txt + "  ", white()));
//        inner.setBackgroundColor(color);
//        inner.setHorizontalAlignment(Element.ALIGN_CENTER);
//        inner.setBorderColor(BORDER);
//        inner.setPadding(4f);
//        bw.addCell(inner);
//
//        outer.addElement(bw);
//        return outer;
//    }
//
//    /* ─────────────── TABLE BASE ────────────────────────────────────── */
//    private PdfPTable table(int cols) {
//        PdfPTable t = new PdfPTable(cols);
//        t.setWidthPercentage(100);
//        t.setSpacingAfter(2f);
//        t.setSpacingBefore(3f);
//        return t;
//    }
//
//    /* ─────────────── FONTS ─────────────────────────────────────────── */
//    private Font title()      { return new Font(Font.HELVETICA, 14, Font.BOLD); }
//    private Font sub()        { return new Font(Font.HELVETICA, 10); }
//    private Font bold()       { return new Font(Font.HELVETICA, 9,  Font.BOLD); }
//    private Font normal()     { return new Font(Font.HELVETICA, 9); }
//    private Font white()      { return new Font(Font.HELVETICA, 9,  Font.BOLD,  Color.WHITE); }
//    private Font blackBold()  { return new Font(Font.HELVETICA, 10, Font.BOLD,  Color.BLACK); }
//
//    /* ─────────────── DATE / TIME ───────────────────────────────────── */
//    private String date() { return new SimpleDateFormat("dd-MM-yyyy").format(new Date()); }
//    private String time() { return new SimpleDateFormat("hh:mm a").format(new Date()); }
//    private String now()  { return new SimpleDateFormat("dd-MM-yyyy HH:mm:ss").format(new Date()); }
//
//    /* ─────────────── NULL-SAFE ─────────────────────────────────────── */
//    private String safe(String s) { return (s == null || s.isBlank()) ? "-" : s; }
//
//    /* ─────────────── FOOTER — page number only ─────────────────────── */
//    class Footer extends PdfPageEventHelper {
//        public void onEndPage(PdfWriter writer, Document doc) {
//            ColumnText.showTextAligned(
//                    writer.getDirectContent(),
//                    Element.ALIGN_CENTER,
//                    new Phrase("Page " + writer.getPageNumber(), normal()),
//                    (doc.right() + doc.left()) / 2,
//                    doc.bottom() - 10, 0);
//        }
//    }
//}


//
//import com.example.demoapi.entity.Employee;
//import com.lowagie.text.*;
//import com.lowagie.text.pdf.*;
//import org.springframework.stereotype.Service;
//
//import java.awt.Color;
//import java.io.ByteArrayOutputStream;
//import java.util.List;
//
//@Service
//public class EmployeeReportPdfService {
//
//    public byte[] generatePdf(List<Employee> employees) throws Exception {
//
//        Document document = new Document(PageSize.A4.rotate(), 20, 20, 20, 20);
//        ByteArrayOutputStream out = new ByteArrayOutputStream();
//        PdfWriter.getInstance(document, out);
//
//        document.open();
//// ===== TOP HEADER (LOGOS + METADATA + MAIN TITLE) =====
//        PdfPTable headerTable = new PdfPTable(3);
//        headerTable.setWidthPercentage(100);
//        headerTable.setWidths(new float[]{4, 4, 3}); // left, center, right columns
//
//// ----- LEFT BLOCK (Project Logo + Created By + Date Range) -----
//        PdfPTable leftBlock = new PdfPTable(1);
//        leftBlock.setWidthPercentage(100);
//
//// Project Logo
//        Image projectLogo = Image.getInstance(getClass().getClassLoader().getResource("static/images/project_logo.png"));
//        projectLogo.scaleToFit(50, 50);
//        PdfPCell projectLogoCell = new PdfPCell(projectLogo, false);
//        projectLogoCell.setBorder(Rectangle.NO_BORDER);
//        projectLogoCell.setHorizontalAlignment(Element.ALIGN_LEFT);
//        projectLogoCell.setVerticalAlignment(Element.ALIGN_BOTTOM);
//        projectLogoCell.setPaddingBottom(4);   // pushes logo closer to table
//        leftBlock.addCell(projectLogoCell);
//
//// Created By
//        Font metaFont = new Font(Font.HELVETICA, 9);
//        PdfPCell createdByCell = new PdfPCell(new Phrase("Created By : Admin", metaFont));
//        createdByCell.setBorder(Rectangle.NO_BORDER);
//        createdByCell.setHorizontalAlignment(Element.ALIGN_LEFT);
//        createdByCell.setPaddingTop(2);
//        leftBlock.addCell(createdByCell);
//
//// Date Range
//        PdfPCell dateRangeCell = new PdfPCell(new Phrase("Date Range : 01-01-2026 TO 31-01-2026", metaFont));
//        dateRangeCell.setBorder(Rectangle.NO_BORDER);
//        dateRangeCell.setHorizontalAlignment(Element.ALIGN_LEFT);
//        dateRangeCell.setNoWrap(true);
//        leftBlock.addCell(dateRangeCell);
//
//        PdfPCell leftCell = new PdfPCell(leftBlock);
//        leftCell.setBorder(Rectangle.NO_BORDER);
//        leftCell.setHorizontalAlignment(Element.ALIGN_BOTTOM);
//        headerTable.addCell(leftCell);
//
//// ----- CENTER BLOCK (Title) -----
//        Font titleFont = new Font(Font.HELVETICA, 14, Font.BOLD);
//        PdfPCell titleCell = new PdfPCell(new Phrase("EMPLOYEE DATA REPORT", titleFont));
//        titleCell.setBorder(Rectangle.NO_BORDER);
//        titleCell.setHorizontalAlignment(Element.ALIGN_CENTER);
//        titleCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
//        headerTable.addCell(titleCell);
//
//// ----- RIGHT BLOCK (Company Logo + Company Name + Downloaded On) -----
//        PdfPTable rightBlock = new PdfPTable(1);
//        rightBlock.setWidthPercentage(100);
//
//// Company Logo
//        Image companyLogo = Image.getInstance(getClass().getClassLoader().getResource("static/images/company_logo.png"));
//        companyLogo.scaleToFit(50, 50);
//        PdfPCell companyLogoCell = new PdfPCell(companyLogo, false);
//        companyLogoCell.setBorder(Rectangle.NO_BORDER);
//        companyLogoCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
//        companyLogoCell.setVerticalAlignment(Element.ALIGN_BOTTOM);
//        companyLogoCell.setPaddingBottom(4);
//        rightBlock.addCell(companyLogoCell);
//
//// Company Name
//        PdfPCell companyNameCell = new PdfPCell(new Phrase("MindCoin Services Pvt. Ltd.", metaFont));
//        companyNameCell.setBorder(Rectangle.NO_BORDER);
//        companyNameCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
//        companyNameCell.setNoWrap(true);
//        rightBlock.addCell(companyNameCell);
//
//// Downloaded On
//        PdfPCell downloadedCell = new PdfPCell(new Phrase("Downloaded On : " + java.time.LocalDateTime.now(), metaFont));
//        downloadedCell.setBorder(Rectangle.NO_BORDER);
//        downloadedCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
//        rightBlock.addCell(downloadedCell);
//
//        PdfPCell rightCell = new PdfPCell(rightBlock);
//        rightCell.setBorder(Rectangle.NO_BORDER);
//        rightCell.setVerticalAlignment(Element.ALIGN_BOTTOM);
//        headerTable.addCell(rightCell);
//
//// Add the header table to document
//        document.add(headerTable);
//
//// Add some spacing before subheaders
//        document.add(new Paragraph(" "));
//
//        // ===== METADATA (Created By, Date Range, Company) =====
//        PdfPTable metaTable = new PdfPTable(2);
//        metaTable.setWidthPercentage(100);
//        metaTable.setWidths(new float[]{70, 30});
//
//
//        document.add(metaTable);
//
//
//        // ===== SUB HEADERS (GROUP HEADERS WITH COLOR) =====
//        PdfPTable subHeaderTable = new PdfPTable(8);
//        subHeaderTable.setWidthPercentage(100);
//
//        Font groupFont = new Font(Font.HELVETICA, 10, Font.BOLD, Color.WHITE);
//
//        PdfPCell empHeader = new PdfPCell(new Phrase("EMPLOYEE DETAILS", groupFont));
//        empHeader.setColspan(6);
//        empHeader.setBackgroundColor(new Color(243, 156, 18)); // ORANGE
//        empHeader.setHorizontalAlignment(Element.ALIGN_CENTER);
//        empHeader.setPadding(6);
//        empHeader.setPaddingTop(4);
//       empHeader.setPaddingBottom(4);
//        subHeaderTable.addCell(empHeader);
//
//        PdfPCell statusHeader = new PdfPCell(new Phrase("STATUS DETAILS", groupFont));
//        statusHeader.setColspan(2);
//        statusHeader.setBackgroundColor(new Color(46, 204, 113)); // GREEN
//        statusHeader.setHorizontalAlignment(Element.ALIGN_CENTER);
//        statusHeader.setPadding(6);
//        subHeaderTable.addCell(statusHeader);
//
//        document.add(subHeaderTable);
//
//        // ===== COLUMN HEADERS =====
//        PdfPTable table = new PdfPTable(8);
//        table.setWidthPercentage(100);
//
//        addHeader(table, "S.No");
//        addHeader(table, "Name");
//        addHeader(table, "Email");
//        addHeader(table, "Mobile");
//        addHeader(table, "Designation");
//        addHeader(table, "Department");
//        addHeader(table, "Status");
//        addHeader(table, "Created Date");
//
//        // ===== DATA =====
//        int i = 1;
//        for (Employee e : employees) {
//            table.addCell(String.valueOf(i++));
//            table.addCell(e.getName());
//            table.addCell(e.getEmail());
//            table.addCell(e.getMobile());
//            table.addCell(e.getDesignation());
//            table.addCell(e.getDepartment() != null ? e.getDepartment() : "-");
//            table.addCell(e.isActive() ? "ACTIVE" : "INACTIVE");
//            table.addCell(e.getCreatedAt() != null ? e.getCreatedAt().toString() : "-");
//        }
//
//        document.add(table);
//        document.close();
//
//        return out.toByteArray();
//    }
//
//    private void addHeader(PdfPTable table, String text) {
//        PdfPCell cell = new PdfPCell(new Phrase(text));
//        cell.setBackgroundColor(new Color(20, 200, 210)); // light grey
//        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
//        cell.setPadding(5);
//        table.addCell(cell);
//    }
//
//    private PdfPCell noBorderLeft(String text, Font font) {
//        PdfPCell cell = new PdfPCell(new Phrase(text, font));
//        cell.setBorder(0);
//        cell.setHorizontalAlignment(Element.ALIGN_LEFT);
//        return cell;
//    }
//}

//package com.example.demoapi.service;
//
//import com.example.demoapi.entity.Employee;
//import com.lowagie.text.*;
//import com.lowagie.text.pdf.*;
//import org.springframework.stereotype.Service;
//
//import java.io.ByteArrayOutputStream;
//import java.time.LocalDateTime;
//import java.util.List;
//import java.util.Objects;
//
//@Service
//public class EmployeeReportPdfService {
//
//    public byte[] generatePdf(List<Employee> employees) throws Exception {
//
//        Document document = new Document(PageSize.A4.rotate());
//        ByteArrayOutputStream out = new ByteArrayOutputStream();
//        PdfWriter.getInstance(document, out);
//        document.open();
//
//        /* ================= HEADER (LOGOS + TITLE) ================= */
//        PdfPTable header = new PdfPTable(3);
//        header.setWidthPercentage(100);
//        header.setWidths(new float[]{2, 6, 2});
//
//        Image projectLogo = Image.getInstance("src/main/resources/static/images/project_logo.png");
//        projectLogo.scaleToFit(45, 45);
//        PdfPCell pLogo = new PdfPCell(projectLogo);
//        pLogo.setBorder(0);
//        pLogo.setVerticalAlignment(Element.ALIGN_MIDDLE);
//        pLogo.setPaddingBottom(10);
//        header.addCell(pLogo);
//
//        PdfPCell title = new PdfPCell(
//                new Phrase("EMPLOYEE DATA REPORT", new Font(Font.HELVETICA, 13, Font.BOLD))
//        );
//        title.setBorder(0);
//        title.setHorizontalAlignment(Element.ALIGN_CENTER);
//        title.setVerticalAlignment(Element.ALIGN_MIDDLE);
//        header.addCell(title);
//
//        PdfPTable companyBlock = new PdfPTable(1);
//        companyBlock.addCell(noBorderRight("MindCoin Services Pvt. Ltd.", bold()));
//        companyBlock.addCell(noBorderRight("Total Records : " + employees.size(), normal()));
//
//        Image companyLogo = Image.getInstance(
//                "src/main/resources/static/images/company_logo.png"
//        );
//        companyLogo.scaleToFit(45, 45);
//
//        PdfPCell right = new PdfPCell();
//        right.setBorder(0);
//        right.setPaddingBottom(10);
//        right.setHorizontalAlignment(Element.ALIGN_RIGHT);
//
//// logo
//        right.addElement(companyLogo);
//
//// company name
//        right.addElement(new Paragraph(
//                "MindCoin Services Pvt. Ltd.",
//                new Font(Font.HELVETICA, 8, Font.BOLD)
//        ));
//
//// total records
//        right.addElement(new Paragraph(
//                "Total Records : " + employees.size(),
//                new Font(Font.HELVETICA, 8)
//        ));
//
//        header.addCell(right);
//
//        document.add(header);
//
//        document.add(new Paragraph(" "));
//
//        /* ================= META ================= */
//        PdfPTable meta = new PdfPTable(1);
//        meta.setWidthPercentage(100);
//        meta.setSpacingAfter(5);
//        meta.addCell(noBorderLeft("Created By      : Admin"));
//        meta.addCell(noBorderLeft("Date Range     : 01-01-2026 TO 31-01-2026"));
//        meta.addCell(noBorderLeft("Downloaded On  : " + LocalDateTime.now()));
//        document.add(meta);
//
//        document.add(new Paragraph(""));
//
//        /* ================= MAIN TABLE ================= */
//        PdfPTable table = new PdfPTable(8);
//        table.setWidthPercentage(100);
//
//        table.addCell(groupHeader("S.NO"));
//        table.addCell(groupHeader("EMPLOYEE DETAILS", 5));
//        table.addCell(groupHeader("STATUS DETAILS", 2));
//
//        addSubHeaders(table);
//
//        int sNo = 1;
//        int active = 0;
//        int inactive = 0;
//
//        table.addCell(sectionCell("SCH - 1 : ACTIVE EMPLOYEES"));
//        for (Employee e : employees) {
//            if (Boolean.TRUE.equals(e.getActive())) {
//                addEmployeeRow(table, sNo++, e);
//                active++;
//            }
//        }
//        table.addCell(scheduleTotal("TOTAL ACTIVE : " + active));
//
//        table.addCell(sectionCell("SCH - 2 : INACTIVE EMPLOYEES"));
//        for (Employee e : employees) {
//            if (!Boolean.TRUE.equals(e.getActive())) {
//                addEmployeeRow(table, sNo++, e);
//                inactive++;
//            }
//        }
//        table.addCell(scheduleTotal("TOTAL INACTIVE : " + inactive));
//
//        /* ================= DESCRIPTION + TOTAL (ATTACHED) ================= */
//        PdfPCell descHeader = new PdfPCell(new Phrase("DESCRIPTION", bold()));
//        descHeader.setColspan(6);
//        descHeader.setPadding(6);
//
//        PdfPCell totalHeader = new PdfPCell(new Phrase("TOTAL", bold()));
//        totalHeader.setColspan(2);
//        totalHeader.setPadding(6);
//
//        table.addCell(descHeader);
//        table.addCell(totalHeader);
//
//        table.addCell(descCell("Active Employees"));
//        table.addCell(totalCell(active));
//
//        table.addCell(descCell("Inactive Employees"));
//        table.addCell(totalCell(inactive));
//
//        table.addCell(descCell("Grand Total"));
//        table.addCell(totalCell(employees.size()));
//
//        document.add(table);
//
//        document.close();
//        return out.toByteArray();
//    }
//
//    /* ================= HELPER METHODS ================= */
//
//
//
//    private void addSubHeaders(PdfPTable table) {
//        table.addCell(headerCell("S.No"));
//        table.addCell(headerCell("Name"));
//        table.addCell(headerCell("Email"));
//        table.addCell(headerCell("Mobile"));
//        table.addCell(headerCell("Designation"));
//        table.addCell(headerCell("Department"));
//        table.addCell(headerCell("Status"));
//        table.addCell(headerCell("Created Date"));
//    }
//
//    private void addEmployeeRow(PdfPTable table, int sNo, Employee e) {
//        table.addCell(textCell(String.valueOf(sNo)));
//        table.addCell(textCell(e.getName()));
//        table.addCell(textCell(e.getEmail()));
//        table.addCell(textCell(e.getMobile()));
//        table.addCell(textCell(e.getDesignation()));
//        table.addCell(textCell(e.getDepartment() == null ? "-" : e.getDepartment()));
//        table.addCell(textCell(e.getActive() ? "ACTIVE" : "INACTIVE"));
//        table.addCell(textCell(e.getCreatedAt() == null ? "-" : e.getCreatedAt().toString()));
//    }
//
//    private PdfPCell groupHeader(String text) {
//        return groupHeader(text, 1);
//    }
//
//    private PdfPCell groupHeader(String text, int span) {
//        PdfPCell c = new PdfPCell(new Phrase(text, bold()));
//        c.setColspan(span);
//        c.setHorizontalAlignment(Element.ALIGN_CENTER);
//        c.setPadding(5);
//        return c;
//    }
//
//    private PdfPCell sectionCell(String text) {
//        PdfPCell c = new PdfPCell(new Phrase(text, bold()));
//        c.setColspan(8);
//        c.setPadding(6);
//        return c;
//    }
//
//    private PdfPCell scheduleTotal(String text) {
//        PdfPCell c = new PdfPCell(new Phrase(text, bold()));
//        c.setColspan(8);
//        c.setHorizontalAlignment(Element.ALIGN_RIGHT);
//        c.setPadding(6);
//        return c;
//    }
//
//    private PdfPCell headerCell(String text) {
//        PdfPCell c = new PdfPCell(new Phrase(text, bold()));
//        c.setHorizontalAlignment(Element.ALIGN_CENTER);
//        c.setPadding(5);
//        return c;
//    }
//
//    private PdfPCell textCell(String text) {
//        PdfPCell c = new PdfPCell(new Phrase(text, normal()));
//        c.setPadding(5);
//        return c;
//    }
//
//    private PdfPCell descCell(String text) {
//        PdfPCell c = new PdfPCell(new Phrase(text, normal()));
//        c.setColspan(6);
//        c.setPadding(5);
//        return c;
//    }
//
//    private PdfPCell totalCell(int val) {
//        PdfPCell c = new PdfPCell(new Phrase(String.valueOf(val), bold()));
//        c.setColspan(2);
//        c.setHorizontalAlignment(Element.ALIGN_RIGHT);
//        c.setPadding(5);
//        return c;
//    }
//
//    private PdfPCell noBorderLeft(String text) {
//        PdfPCell c = new PdfPCell(new Phrase(text, normal()));
//        c.setBorder(0);
//        c.setHorizontalAlignment(Element.ALIGN_LEFT);
//        return c;
//    }
//
//    private PdfPCell noBorderRight(String text, Font f) {
//        PdfPCell c = new PdfPCell(new Phrase(text, f));
//        c.setBorder(0);
//        c.setHorizontalAlignment(Element.ALIGN_RIGHT);
//        return c;
//    }
//
//    private Font bold() {
//        return new Font(Font.HELVETICA, 9, Font.BOLD);
//    }
//
//    private Font normal() {
//        return new Font(Font.HELVETICA, 9);
//    }
//
//}

