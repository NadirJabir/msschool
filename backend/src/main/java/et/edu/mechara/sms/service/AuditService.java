package et.edu.mechara.sms.service;

import et.edu.mechara.sms.domain.AuditLog;
import et.edu.mechara.sms.repository.UserRepository;
import et.edu.mechara.sms.repository.AuditLogRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import java.util.Map;

@Service
public class AuditService {
    private final AuditLogRepository auditLogs;
    private final UserRepository users;

    public AuditService(AuditLogRepository auditLogs, UserRepository users) {
        this.auditLogs = auditLogs;
        this.users = users;
    }

    public void record(String action, String entityType, Long entityId, Map<String, Object> details) {
        AuditLog log = new AuditLog();
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()
                && authentication.getName() != null && !authentication.getName().equals("anonymousUser")) {
            log.actorUserId = users.findByUsername(authentication.getName()).map(user -> user.id).orElse(null);
        }
        log.action = action;
        log.entityType = entityType;
        log.entityId = entityId;
        log.details = details == null ? Map.of() : details;
        auditLogs.save(log);
    }

}
