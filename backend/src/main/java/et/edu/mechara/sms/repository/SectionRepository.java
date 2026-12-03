package et.edu.mechara.sms.repository;

import et.edu.mechara.sms.domain.Section;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SectionRepository extends JpaRepository<Section, Long> {
    List<Section> findByAcademicYearIdAndGrade(Long academicYearId, short grade);
    boolean existsByAcademicYearId(Long academicYearId);
}
