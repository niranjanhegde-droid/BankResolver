
package com.bankresolve.controller;

import com.bankresolve.dao.AdminDAO;
import com.bankresolve.dao.ReportDAO;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

@WebServlet("/admin/reports/export")
public class ReportExportServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private record Section(
            String title,
            String[] headers,
            String[] keys,
            List<Map<String, Object>> rows
    ) {}

    private static Map<String, Object> kv(String key, Object value) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("metric", key);
        map.put("value", value);
        return map;
    }

    private List<Section> sections() throws Exception {

        AdminDAO adminDAO = new AdminDAO();
        ReportDAO reportDAO = new ReportDAO();

        Map<String, Object> stats = adminDAO.stats();
        Map<String, Object> sla = reportDAO.sla();
        Map<String, Object> feedback = reportDAO.feedbackStats();

        List<Map<String, Object>> summary = new ArrayList<>();

        summary.add(kv("Total complaints", stats.get("total")));
        summary.add(kv("Open", stats.get("open_c")));
        summary.add(kv("Assigned", stats.get("assigned")));
        summary.add(kv("In progress", stats.get("in_progress")));
        summary.add(kv("Resolved", stats.get("resolved")));
        summary.add(kv("Escalated", stats.get("escalated")));
        summary.add(kv("Overdue", stats.get("overdue")));
        summary.add(kv("Customers", stats.get("customers")));
        summary.add(kv("Support officers", stats.get("officers")));
        summary.add(kv("Avg resolution (hours)", stats.get("avg_hours")));
        summary.add(kv("Resolved on time", sla.get("on_time")));
        summary.add(kv("Resolved late", sla.get("late")));
        summary.add(kv("Feedback received", feedback.get("total")));
        summary.add(kv("Average rating (1-5)", feedback.get("avg_rating")));

        String[] labelValue = {"label", "value"};

        List<Section> sections = new ArrayList<>();

        sections.add(new Section(
                "Summary",
                new String[]{"Metric", "Value"},
                new String[]{"metric", "value"},
                summary
        ));

        sections.add(new Section(
                "By category",
                new String[]{"Category", "Complaints"},
                labelValue,
                adminDAO.byCategory()
        ));

        sections.add(new Section(
                "By status",
                new String[]{"Status", "Complaints"},
                labelValue,
                adminDAO.byStatus()
        ));

        sections.add(new Section(
                "By priority",
                new String[]{"Priority", "Complaints"},
                labelValue,
                reportDAO.byPriority()
        ));

        sections.add(new Section(
                "Avg resolution hours",
                new String[]{"Category", "Hours"},
                labelValue,
                reportDAO.avgResolutionByCategory()
        ));

        sections.add(new Section(
                "Officer performance",
                new String[]{"Officer", "Resolved", "Avg hours"},
                new String[]{"officer", "resolved", "avg_hours"},
                reportDAO.officerPerformance()
        ));

        sections.add(new Section(
                "Complaints",
                new String[]{
                    "Reference",
                    "Title",
                    "Category",
                    "Priority",
                    "Status",
                    "Officer"
                },
                new String[]{
                    "reference_no",
                    "title",
                    "category",
                    "priority",
                    "status",
                    "officer"
                },
                adminDAO.complaints(null, null, null)
        ));

        return sections;
    }

    private static String str(Object value) {
        return value == null ? "" : value.toString();
    }

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws IOException {

        boolean xlsx = "xlsx".equalsIgnoreCase(
                request.getParameter("format")
        );

        List<Section> reportSections;

        try {
            reportSections = sections();
        } catch (Exception e) {
            getServletContext().log(
                    "BankResolve report generation failed",
                    e
            );
            response.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Unable to generate the report."
            );
            return;
        }

        String fileName = "bankresolve-report-"
                + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);

        if (xlsx) {
            exportExcel(response, reportSections, fileName);
        } else {
            exportPDF(response, reportSections, fileName);
        }
    }

    private void exportExcel(
            HttpServletResponse response,
            List<Section> sections,
            String fileName
    ) throws IOException {

        response.setContentType(
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
        );

        response.setHeader(
                "Content-Disposition",
                "attachment; filename=\"" + fileName + ".xlsx\""
        );

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {

            CellStyle headerStyle = workbook.createCellStyle();

            org.apache.poi.ss.usermodel.Font headerFont =
                    workbook.createFont();

            headerFont.setBold(true);
            headerStyle.setFont(headerFont);

            for (Section section : sections) {

                Sheet sheet = workbook.createSheet(section.title());

                Row headerRow = sheet.createRow(0);

                for (int i = 0; i < section.headers().length; i++) {

                    Cell cell = headerRow.createCell(i);

                    cell.setCellValue(section.headers()[i]);
                    cell.setCellStyle(headerStyle);

                    sheet.setColumnWidth(
                            i,
                            6000
                    );
                }

                int rowNumber = 1;

                for (Map<String, Object> data : section.rows()) {

                    Row row = sheet.createRow(rowNumber++);

                    for (int i = 0; i < section.keys().length; i++) {

                        Object value = data.get(section.keys()[i]);

                        Cell cell = row.createCell(i);

                        if (value instanceof Number) {
                            cell.setCellValue(
                                    ((Number) value).doubleValue()
                            );
                        } else {
                            cell.setCellValue(str(value));
                        }
                    }
                }
            }

            workbook.write(response.getOutputStream());

        } catch (Exception e) {

            getServletContext().log(
                    "Excel report export failed",
                    e
            );

            if (!response.isCommitted()) {
                response.reset();
                response.sendError(
                        HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                        "Unable to export Excel report."
                );
            }
        }
    }

    private void exportPDF(
            HttpServletResponse response,
            List<Section> sections,
            String fileName
    ) throws IOException {

        response.setContentType("application/pdf");

        response.setHeader(
                "Content-Disposition",
                "attachment; filename=\"" + fileName + ".pdf\""
        );

        Font titleFont = FontFactory.getFont(
                FontFactory.HELVETICA_BOLD,
                18
        );

        Font headingFont = FontFactory.getFont(
                FontFactory.HELVETICA_BOLD,
                13
        );

        Font bodyFont = FontFactory.getFont(
                FontFactory.HELVETICA,
                9
        );

        Font headerFont = FontFactory.getFont(
                FontFactory.HELVETICA_BOLD,
                9
        );

        Document document = new Document(
                PageSize.A4,
                36,
                36,
                36,
                36
        );

        try {

            PdfWriter.getInstance(
                    document,
                    response.getOutputStream()
            );

            document.open();

            document.add(
                    new Paragraph(
                            "BankResolve - Complaint Report",
                            titleFont
                    )
            );

            document.add(
                    new Paragraph(
                            "Generated "
                            + LocalDateTime.now().format(
                                    DateTimeFormatter.ofPattern(
                                            "yyyy-MM-dd HH:mm"
                                    )
                            )
                            + " (educational simulation, fictional data)",
                            bodyFont
                    )
            );

            for (Section section : sections) {

                Paragraph heading = new Paragraph(
                        section.title(),
                        headingFont
                );

                heading.setSpacingBefore(14);

                document.add(heading);

                PdfPTable table = new PdfPTable(
                        section.keys().length
                );

                table.setWidthPercentage(100);
                table.setSpacingBefore(6);

                for (String header : section.headers()) {

                    PdfPCell cell = new PdfPCell(
                            new Phrase(header, headerFont)
                    );

                    cell.setBackgroundColor(
                            new java.awt.Color(220, 230, 250)
                    );

                    table.addCell(cell);
                }

                for (Map<String, Object> row : section.rows()) {

                    for (String key : section.keys()) {

                        PdfPCell cell = new PdfPCell(
                                new Phrase(
                                        str(row.get(key)),
                                        bodyFont
                                )
                        );

                        table.addCell(cell);
                    }
                }

                document.add(table);
            }

        } catch (DocumentException e) {

            throw new IOException(
                    "Unable to generate PDF report.",
                    e
            );

        } finally {

            if (document.isOpen()) {
                document.close();
            }
        }
    }
}
