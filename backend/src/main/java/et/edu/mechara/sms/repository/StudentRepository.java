package et.edu.mechara.sms.repository;

import et.edu.mechara.sms.domain.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByUserId(Long userId);
    Optional<Student> findByStudentNumber(String studentNumber);
    List<Student> findBySectionIdAndActiveTrue(Long sectionId);
    boolean existsBySectionId(Long sectionId);
}
