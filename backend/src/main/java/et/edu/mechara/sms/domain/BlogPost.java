package et.edu.mechara.sms.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "blog_posts")
public class BlogPost {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @Column(nullable = false, unique = true, length = 180)
    public String slug;
    @Column(name = "title_en", nullable = false, length = 200)
    public String titleEn;
    @Column(name = "title_om", length = 200)
    public String titleOm;
    @Column(name = "title_am", length = 200)
    public String titleAm;
    @Column(name = "excerpt_en", length = 500)
    public String excerptEn;
    @Column(name = "excerpt_om", length = 500)
    public String excerptOm;
    @Column(name = "excerpt_am", length = 500)
    public String excerptAm;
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

    public BlogPost() {}
}
