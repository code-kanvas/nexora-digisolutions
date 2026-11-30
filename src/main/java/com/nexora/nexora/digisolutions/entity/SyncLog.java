package com.nexora.nexora.digisolutions.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "sync_logs")
public class SyncLog {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long enquiryId;
    private String syncType;
    private String status;
    @Column(length = 4000)
    private String details;
    private LocalDateTime attemptedAt = LocalDateTime.now();

    public SyncLog() {}
    public SyncLog(Long enquiryId, String syncType, String status, String details) {
        this.enquiryId = enquiryId; this.syncType = syncType; this.status = status; this.details = details;
    }
    public Long getId() { return id; }
    public Long getEnquiryId() { return enquiryId; }
    public String getSyncType() { return syncType; }
    public String getStatus() { return status; }
    public String getDetails() { return details; }
    public LocalDateTime getAttemptedAt() { return attemptedAt; }
}
