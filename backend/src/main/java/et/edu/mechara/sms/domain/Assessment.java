package et.edu.mechara.sms.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "assessments")
public class Assessment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @Column(name = "assignment_id", nullable = false)
    public Long assignmentId;
    @Column(nullable = false, length = 120)
    public String title;
    @Column(nullable = false)
    public short term;
    @Column(nullable = false, precision = 7, scale = 4)
    public BigDecimal weight;
    @Column(name = "max_raw_score", nullable = false, precision = 10, scale = 2)
    public BigDecimal maxRawScore;
    @Column(name = "is_locked", nullable = false)
    public boolean locked;
    @Column(name = "created_at", insertable = false, updatable = false)
    public Instant createdAt;
    public Assessment() {}
}
