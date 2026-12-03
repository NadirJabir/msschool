package et.edu.mechara.sms.repository;

import et.edu.mechara.sms.domain.Assessment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AssessmentRepository extends JpaRepository<Assessment, Long> {
    List<Assessment> findByAssignmentId(Long assignmentId);
    boolean existsByAssignmentId(Long assignmentId);
    Page<Assessment> findAll(Pageable pageable);
}
