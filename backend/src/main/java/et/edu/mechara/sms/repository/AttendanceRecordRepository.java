package et.edu.mechara.sms.repository;

import et.edu.mechara.sms.domain.AttendanceRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AttendanceRecordRepository extends JpaRepository<AttendanceRecord, Long> {
    Optional<AttendanceRecord> findByStudentIdAndAttendanceDate(Long studentId, LocalDate attendanceDate);
    List<AttendanceRecord> findByStudentId(Long studentId);
    boolean existsBySectionId(Long sectionId);
    Page<AttendanceRecord> findAll(Pageable pageable);
    boolean existsByStudentId(Long studentId);
}
