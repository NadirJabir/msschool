package et.edu.mechara.sms.repository;

import et.edu.mechara.sms.domain.ParentStudent;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ParentStudentRepository extends JpaRepository<ParentStudent, ParentStudent.Key> {
    List<ParentStudent> findByParentUserId(Long parentUserId);
    boolean existsByParentUserIdAndStudentId(Long parentUserId, Long studentId);
}
