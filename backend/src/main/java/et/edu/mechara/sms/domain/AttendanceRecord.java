package et.edu.mechara.sms.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "attendance_records")
public class AttendanceRecord {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @Column(name = "student_id", nullable = false)
    public Long studentId;
    @Column(name = "section_id", nullable = false)
    public Long sectionId;
    @Column(name = "attendance_date", nullable = false)
    public LocalDate attendanceDate;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20)
    public AttendanceStatus status;
    @Column(name = "recorded_by", nullable = false)
    public Long recordedBy;
    @Column(length = 500)
    public String note;
    @Column(name = "created_at", insertable = false, updatable = false)
    public Instant createdAt;
    public AttendanceRecord() {}
}
