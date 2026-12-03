package et.edu.mechara.sms.repository;

import et.edu.mechara.sms.domain.Subject;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SubjectRepository extends JpaRepository<Subject, Long> {}
