package com.nexora.nexora.digisolutions.integration.excel;

import com.nexora.nexora.digisolutions.entity.CustomerEnquiry;
import com.nexora.nexora.digisolutions.repository.CustomerEnquiryRepository;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.*;
import java.nio.file.*;
import java.time.format.DateTimeFormatter;

@Service
public class ExcelReportService {
    private final CustomerEnquiryRepository repository;
    private final Path reportPath;

    public ExcelReportService(CustomerEnquiryRepository repository,
                              @Value("${nexora.excel.path:./reports/Nexora_Customer_Enquiries.xlsx}") String path) {
        this.repository = repository;
        this.reportPath = Paths.get(path).toAbsolutePath();
    }

    public synchronized void rebuild() throws IOException {
        Files.createDirectories(reportPath.getParent());
        try (Workbook workbook = new XSSFWorkbook();
             OutputStream output = Files.newOutputStream(reportPath, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
            Sheet sheet = workbook.createSheet("Customer Enquiries");
            String[] headers = {"Enquiry ID","Date","Time","Customer Name","Phone Number","Email","Service Required","Message","Enquiry Source","Lead Status"};
            Row header = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) header.createCell(i).setCellValue(headers[i]);
            DateTimeFormatter date = DateTimeFormatter.ISO_LOCAL_DATE;
            DateTimeFormatter time = DateTimeFormatter.ofPattern("HH:mm:ss");
            int rowNo = 1;
            for (CustomerEnquiry e : repository.findAll()) {
                Row row = sheet.createRow(rowNo++);
                row.createCell(0).setCellValue(e.getId() == null ? "" : e.getId().toString());
                row.createCell(1).setCellValue(e.getCreatedAt() == null ? "" : date.format(e.getCreatedAt()));
                row.createCell(2).setCellValue(e.getCreatedAt() == null ? "" : time.format(e.getCreatedAt()));
                row.createCell(3).setCellValue(value(e.getCustomerName()));
                row.createCell(4).setCellValue(value(e.getPhoneNumber()));
                row.createCell(5).setCellValue(value(e.getEmail()));
                row.createCell(6).setCellValue(value(e.getServiceRequired()));
                row.createCell(7).setCellValue(value(e.getMessage()));
                row.createCell(8).setCellValue(value(e.getEnquirySource()));
                row.createCell(9).setCellValue(value(e.getLeadStatus()));
            }
            for (int i = 0; i < headers.length; i++) sheet.autoSizeColumn(i);
            workbook.write(output);
        }
    }

    public Path getReportPath() { return reportPath; }
    private String value(String value) { return value == null ? "" : value; }
}
