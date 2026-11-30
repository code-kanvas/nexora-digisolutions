package com.nexora.nexora.digisolutions.repository;

import com.nexora.nexora.digisolutions.entity.WhatsAppMessage;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WhatsAppMessageRepository extends JpaRepository<WhatsAppMessage, Long> {
}
