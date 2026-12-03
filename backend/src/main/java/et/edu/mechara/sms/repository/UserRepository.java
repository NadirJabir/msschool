package et.edu.mechara.sms.repository;

import et.edu.mechara.sms.domain.UserEntity;
import et.edu.mechara.sms.domain.Role;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<UserEntity, Long> {
    Optional<UserEntity> findByUsername(String username);
    boolean existsByUsername(String username);
    Page<UserEntity> findByRole(Role role, Pageable pageable);
    long countByRoleAndEnabledTrue(Role role);
}
