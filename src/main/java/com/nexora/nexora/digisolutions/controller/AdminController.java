package com.nexora.nexora.digisolutions.controller;

import com.nexora.nexora.digisolutions.entity.CustomerEnquiry;
import com.nexora.nexora.digisolutions.integration.excel.ExcelReportService;
import com.nexora.nexora.digisolutions.repository.CustomerEnquiryRepository;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Controller
@RequestMapping("/admin")
public class AdminController {
    private final CustomerEnquiryRepository repository;
    private final ExcelReportService excelService;

    public AdminController(CustomerEnquiryRepository repository, ExcelReportService excelService) {
        this.repository = repository; this.excelService = excelService;
    }

    @GetMapping("/login")
    public String login() { return "admin-login"; }

    @GetMapping({"/", "/dashboard"})
    public String dashboard(@RequestParam(required = false) String search,
                            @RequestParam(required = false) String status,
                            @RequestParam(required = false) String service,
                            @RequestParam(required = false) String source,
                            Model model) {
        java.util.List<CustomerEnquiry> enquiries = repository.findAll().stream()
            .filter(e -> search == null || search.isBlank() ||
                (e.getCustomerName() + " " + e.getPhoneNumber() + " " + e.getEmail())
                    .toLowerCase().contains(search.toLowerCase()))
            .filter(e -> status == null || status.isBlank() || status.equalsIgnoreCase(e.getLeadStatus()))
            .filter(e -> service == null || service.isBlank() || service.equalsIgnoreCase(e.getServiceRequired()))
            .filter(e -> source == null || source.isBlank() || source.equalsIgnoreCase(e.getEnquirySource()))
            .sorted((a,b) -> b.getCreatedAt().compareTo(a.getCreatedAt()))
            .toList();
        model.addAttribute("enquiries", enquiries);
        model.addAttribute("total", repository.count());
        model.addAttribute("newCount", repository.countByLeadStatus("NEW"));
        model.addAttribute("contactedCount", repository.countByLeadStatus("CONTACTED"));
        model.addAttribute("interestedCount", repository.countByLeadStatus("INTERESTED"));
        model.addAttribute("convertedCount", repository.countByLeadStatus("CONVERTED"));
        model.addAttribute("closedCount", repository.countByLeadStatus("CLOSED"));
        return "admin-dashboard";
    }

    @PostMapping("/enquiries/{id}/status")
    public String updateStatus(@PathVariable Long id, @RequestParam String status) {
        repository.findById(id).ifPresent(enquiry -> {
            enquiry.setLeadStatus(status);
            repository.save(enquiry);
        });
        return "redirect:/admin/dashboard";
    }

    @GetMapping("/enquiries/excel")
    public ResponseEntity<Resource> excelReport() throws IOException {
        excelService.rebuild();
        Resource resource = new FileSystemResource(excelService.getReportPath());
        if (!resource.exists()) return ResponseEntity.notFound().build();
        String filename = URLEncoder.encode(resource.getFilename(), StandardCharsets.UTF_8);
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
            .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
            .body(resource);
    }
}
