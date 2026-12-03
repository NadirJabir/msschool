package et.edu.mechara.sms.domain;

import jakarta.persistence.*;
import org.hibernate.annotations.UpdateTimestamp;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "student_scores")
public class StudentScore {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @Column(name = "assessment_id", nullable = false)
    public Long assessmentId;
    @Column(name = "student_id", nullable = false)
    public Long studentId;
    @Column(name = "raw_score", nullable = false, precision = 10, scale = 2)
    public BigDecimal rawScore;
    @Column(length = 500)
    public String remarks;
    @Column(name = "entered_by", nullable = false)
    public Long enteredBy;
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    public Instant updatedAt;
    public StudentScore() {}
}
