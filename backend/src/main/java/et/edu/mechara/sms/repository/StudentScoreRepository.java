package et.edu.mechara.sms.repository;

import et.edu.mechara.sms.domain.StudentScore;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface StudentScoreRepository extends JpaRepository<StudentScore, Long> {
    Optional<StudentScore> findByAssessmentIdAndStudentId(Long assessmentId, Long studentId);
    List<StudentScore> findByStudentId(Long studentId);
    Page<StudentScore> findAll(Pageable pageable);
    boolean existsByAssessmentId(Long assessmentId);
    boolean existsByAssessmentIdAndStudentId(Long assessmentId, Long studentId);
    List<StudentScore> findByAssessmentId(Long assessmentId);
}
