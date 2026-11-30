package com.nexora.nexora.digisolutions.repository;

import com.nexora.nexora.digisolutions.entity.CustomerEnquiry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import java.util.List;

public interface CustomerEnquiryRepository extends JpaRepository<CustomerEnquiry, Long>, JpaSpecificationExecutor<CustomerEnquiry> {
    long countByLeadStatus(String leadStatus);
    List<CustomerEnquiry> findByExcelSyncStatusOrGoogleSheetsSyncStatus(String excelStatus, String googleStatus);
}
