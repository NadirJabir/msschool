package et.edu.mechara.sms.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "sections")
public class Section {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @Column(nullable = false, length = 80)
    public String name;
    @Column(nullable = false)
    public short grade;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 30)
    public SchoolStream stream;
    @Column(name = "academic_year_id", nullable = false)
    public Long academicYearId;
    @Column(name = "created_at", insertable = false, updatable = false)
    public Instant createdAt;
    public Section() {}
}
