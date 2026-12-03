package et.edu.mechara.sms.repository;

import et.edu.mechara.sms.domain.TeachingAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface TeachingAssignmentRepository extends JpaRepository<TeachingAssignment, Long> {
    List<TeachingAssignment> findByTeacherId(Long teacherId);
    List<TeachingAssignment> findByTeacherIdAndAcademicYearId(Long teacherId, Long academicYearId);
    Optional<TeachingAssignment> findByIdAndTeacherId(Long id, Long teacherId);
    boolean existsByTeacherIdAndSectionId(Long teacherId, Long sectionId);
    boolean existsBySectionId(Long sectionId);
    boolean existsByAcademicYearId(Long academicYearId);
    boolean existsBySubjectId(Long subjectId);
}
