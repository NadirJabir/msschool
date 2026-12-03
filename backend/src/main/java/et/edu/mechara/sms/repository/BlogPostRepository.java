package et.edu.mechara.sms.repository;

import et.edu.mechara.sms.domain.BlogPost;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface BlogPostRepository extends JpaRepository<BlogPost, Long> {
    boolean existsBySlug(String slug);
    boolean existsBySlugAndIdNot(String slug, Long id);
    Optional<BlogPost> findBySlugAndPublishedTrue(String slug);
    Page<BlogPost> findByPublishedTrue(Pageable pageable);
}
