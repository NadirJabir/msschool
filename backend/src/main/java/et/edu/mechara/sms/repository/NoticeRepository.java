package et.edu.mechara.sms.repository;

import et.edu.mechara.sms.domain.Notice;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NoticeRepository extends JpaRepository<Notice, Long> {
    Page<Notice> findByPublishedTrue(Pageable pageable);
    Page<Notice> findByPublishedTrueAndCategoryIgnoreCase(String category, Pageable pageable);
}
