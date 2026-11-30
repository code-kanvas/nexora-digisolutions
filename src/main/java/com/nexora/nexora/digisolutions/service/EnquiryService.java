package com.nexora.nexora.digisolutions.service;

import com.nexora.nexora.digisolutions.dto.EnquiryRequest;
import com.nexora.nexora.digisolutions.entity.CustomerEnquiry;
import com.nexora.nexora.digisolutions.integration.email.EmailNotificationService;
import com.nexora.nexora.digisolutions.integration.excel.ExcelReportService;
import com.nexora.nexora.digisolutions.integration.google.GoogleSheetsService;
import com.nexora.nexora.digisolutions.repository.CustomerEnquiryRepository;
import com.nexora.nexora.digisolutions.repository.SyncLogRepository;
import com.nexora.nexora.digisolutions.entity.SyncLog;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EnquiryService {
    private final CustomerEnquiryRepository repository;
    private final ExcelReportService excelReportService;
    private final GoogleSheetsService googleSheetsService;
    private final EmailNotificationService emailService;
    private final SyncLogRepository syncLogRepository;

    public EnquiryService(CustomerEnquiryRepository repository, ExcelReportService excelReportService,
                          GoogleSheetsService googleSheetsService, EmailNotificationService emailService,
                          SyncLogRepository syncLogRepository) {
        this.repository = repository;
        this.excelReportService = excelReportService;
        this.googleSheetsService = googleSheetsService;
        this.emailService = emailService;
        this.syncLogRepository = syncLogRepository;
    }

    @Transactional
    public CustomerEnquiry create(EnquiryRequest request, String source) {
        CustomerEnquiry enquiry = new CustomerEnquiry();
        enquiry.setCustomerName(request.getFullName().trim());
        enquiry.setPhoneNumber(request.getPhoneNumber().trim());
        enquiry.setEmail(request.getEmailAddress().trim());
        enquiry.setServiceRequired(request.getServiceRequired().trim());
        enquiry.setMessage(request.getMessage().trim());
        enquiry.setEnquirySource(source);
        enquiry.setLeadStatus("NEW");
        enquiry = repository.saveAndFlush(enquiry);
        runSynchronizations(enquiry);
        return enquiry;
    }

    public void runSynchronizations(CustomerEnquiry enquiry) {
        try {
            excelReportService.rebuild();
            enquiry.setExcelSyncStatus("SYNCED");
            syncLogRepository.save(new SyncLog(enquiry.getId(), "EXCEL", "SUCCESS", "Report updated"));
        } catch (Exception ex) {
            enquiry.setExcelSyncStatus("FAILED");
            syncLogRepository.save(new SyncLog(enquiry.getId(), "EXCEL", "FAILED", ex.getMessage()));
        }
        try {
            googleSheetsService.append(enquiry);
            enquiry.setGoogleSheetsSyncStatus("SYNCED");
            syncLogRepository.save(new SyncLog(enquiry.getId(), "GOOGLE_SHEETS", "SUCCESS", "Row appended"));
        } catch (Exception ex) {
            enquiry.setGoogleSheetsSyncStatus("PENDING");
            syncLogRepository.save(new SyncLog(enquiry.getId(), "GOOGLE_SHEETS", "FAILED", ex.getMessage()));
        }
        try {
            emailService.send(enquiry);
        } catch (Exception ex) {
            syncLogRepository.save(new SyncLog(enquiry.getId(), "EMAIL", "FAILED", ex.getMessage()));
        }
        repository.save(enquiry);
    }

    public void synchronizePending() {
        for (CustomerEnquiry enquiry : repository.findByExcelSyncStatusOrGoogleSheetsSyncStatus("FAILED", "PENDING")) {
            runSynchronizations(enquiry);
        }
    }
}
