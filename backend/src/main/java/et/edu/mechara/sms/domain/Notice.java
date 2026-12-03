package et.edu.mechara.sms.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "notices")
public class Notice {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @Column(nullable = false, length = 50)
    public String category;
    @Column(name = "title_en", nullable = false, length = 200)
    public String titleEn;
    @Column(name = "title_om", length = 200)
    public String titleOm;
    @Column(name = "title_am", length = 200)
    public String titleAm;
    @Column(name = "body_en", nullable = false, columnDefinition = "text")
    public String bodyEn;
    @Column(name = "body_om", columnDefinition = "text")
    public String bodyOm;
    @Column(name = "body_am", columnDefinition = "text")
    public String bodyAm;
    @Column(nullable = false)
    public boolean published;
    @Column(name = "published_at")
    public Instant publishedAt;
    @Column(name = "created_by")
    public Long createdBy;
    @Column(name = "created_at", insertable = false, updatable = false)
    public Instant createdAt;
    public Notice() {}
}
