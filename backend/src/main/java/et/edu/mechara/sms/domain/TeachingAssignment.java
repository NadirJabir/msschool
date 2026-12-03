package et.edu.mechara.sms.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "teaching_assignments")
public class TeachingAssignment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @Column(name = "teacher_id", nullable = false)
    public Long teacherId;
    @Column(name = "subject_id", nullable = false)
    public Long subjectId;
    @Column(name = "section_id", nullable = false)
    public Long sectionId;
    @Column(name = "academic_year_id", nullable = false)
    public Long academicYearId;
    @Column(name = "created_at", insertable = false, updatable = false)
    public Instant createdAt;
    public TeachingAssignment() {}
}
