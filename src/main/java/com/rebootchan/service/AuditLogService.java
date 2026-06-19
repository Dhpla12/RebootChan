package com.rebootchan.service;

import com.rebootchan.domain.Actor;
import com.rebootchan.domain.AuditLog;
import com.rebootchan.domain.UserAccount;
import com.rebootchan.repository.AuditLogRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    public AuditLogService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @Transactional
    public void log(UserAccount userAccount, Actor actor, String action, String targetType, String targetId, String summary) {
        AuditLog auditLog = new AuditLog();
        auditLog.setUserAccount(userAccount);
        auditLog.setActor(actor);
        auditLog.setAction(action);
        auditLog.setTargetType(targetType);
        auditLog.setTargetId(targetId);
        auditLog.setSummary(summary);
        auditLogRepository.save(auditLog);
    }
}
