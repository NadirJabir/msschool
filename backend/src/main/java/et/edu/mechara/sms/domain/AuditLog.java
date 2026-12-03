package et.edu.mechara.sms.domain;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.time.Instant;
import java.util.Map;

@Entity
@Table(name = "audit_logs")
public class AuditLog {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @Column(name = "actor_user_id")
    public Long actorUserId;
    @Column(nullable = false, length = 100)
    public String action;
    @Column(name = "entity_type", nullable = false, length = 100)
    public String entityType;
    @Column(name = "entity_id")
    public Long entityId;
    @JdbcTypeCode(SqlTypes.JSON) @Column(nullable = false, columnDefinition = "jsonb")
    public Map<String, Object> details = Map.of();
    @Column(name = "occurred_at", insertable = false, updatable = false)
    public Instant occurredAt;
    public AuditLog() {}
}
