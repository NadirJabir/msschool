package et.edu.mechara.sms.repository;

import et.edu.mechara.sms.domain.AcademicYear;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface AcademicYearRepository extends JpaRepository<AcademicYear, Long> {
    Optional<AcademicYear> findByCurrentTrue();
    @Modifying
    @Query("update AcademicYear y set y.current = false where y.current = true and y.id <> :id")
    int clearCurrentExcept(@Param("id") Long id);
}
