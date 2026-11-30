package com.nexora.nexora.digisolutions.config;

import com.nexora.nexora.digisolutions.service.EnquiryService;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

@Configuration
@EnableScheduling
public class AppSchedulingConfig {
    private final EnquiryService enquiryService;
    public AppSchedulingConfig(EnquiryService enquiryService) { this.enquiryService = enquiryService; }

    @Scheduled(fixedDelay = 300000)
    public void retryFailedSynchronizations() { enquiryService.synchronizePending(); }
}
