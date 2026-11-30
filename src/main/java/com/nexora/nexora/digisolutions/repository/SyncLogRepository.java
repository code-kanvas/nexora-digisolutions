package com.nexora.nexora.digisolutions.repository;

import com.nexora.nexora.digisolutions.entity.SyncLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SyncLogRepository extends JpaRepository<SyncLog, Long> {
}
