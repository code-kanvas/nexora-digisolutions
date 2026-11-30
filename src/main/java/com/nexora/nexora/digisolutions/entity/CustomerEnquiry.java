package com.nexora.nexora.digisolutions.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "customer_enquiries", indexes = {
    @Index(name = "idx_enquiry_phone", columnList = "phoneNumber"),
    @Index(name = "idx_enquiry_status", columnList = "leadStatus"),
    @Index(name = "idx_enquiry_created", columnList = "createdAt")
})
public class CustomerEnquiry {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank @Size(max = 120)
    private String customerName;
    @NotBlank @Pattern(regexp = "^[+]?[0-9 ()-]{7,20}$")
    private String phoneNumber;
    @Email @Size(max = 180)
    private String email;
    @Size(max = 120)
    private String serviceRequired;
    @NotBlank @Size(max = 4000)
    @Column(length = 4000)
    private String message;
    @NotBlank @Size(max = 30)
    private String enquirySource;
    @NotBlank @Size(max = 30)
    private String leadStatus = "NEW";
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String excelSyncStatus = "PENDING";
    private String googleSheetsSyncStatus = "PENDING";

    @PrePersist
    void onCreate() { createdAt = updatedAt = LocalDateTime.now(); }
    @PreUpdate
    void onUpdate() { updatedAt = LocalDateTime.now(); }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getServiceRequired() { return serviceRequired; }
    public void setServiceRequired(String serviceRequired) { this.serviceRequired = serviceRequired; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getEnquirySource() { return enquirySource; }
    public void setEnquirySource(String enquirySource) { this.enquirySource = enquirySource; }
    public String getLeadStatus() { return leadStatus; }
    public void setLeadStatus(String leadStatus) { this.leadStatus = leadStatus; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    public String getExcelSyncStatus() { return excelSyncStatus; }
    public void setExcelSyncStatus(String excelSyncStatus) { this.excelSyncStatus = excelSyncStatus; }
    public String getGoogleSheetsSyncStatus() { return googleSheetsSyncStatus; }
    public void setGoogleSheetsSyncStatus(String googleSheetsSyncStatus) { this.googleSheetsSyncStatus = googleSheetsSyncStatus; }
}
