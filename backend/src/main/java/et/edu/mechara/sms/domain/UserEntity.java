package et.edu.mechara.sms.domain;

import jakarta.persistence.*;
import org.hibernate.annotations.UpdateTimestamp;
import java.time.Instant;
import java.util.Locale;

@Entity
@Table(name = "users")
public class UserEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @Column(nullable = false, unique = true, length = 80)
    public String username;
    @Column(name = "password_hash", nullable = false, length = 100)
    public String passwordHash;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 30)
    public Role role;
    @Column(nullable = false)
    public boolean enabled = true;
    @Column(name = "created_at", insertable = false, updatable = false)
    public Instant createdAt;
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    public Instant updatedAt;
    protected UserEntity() {}
    public UserEntity(String username, String passwordHash, Role role) {
        this.username = username; this.passwordHash = passwordHash; this.role = role;
    }
    public String formattedUserNumber() {
        return id == null ? null : String.format(Locale.ROOT, "%04d", id);
    }
}
