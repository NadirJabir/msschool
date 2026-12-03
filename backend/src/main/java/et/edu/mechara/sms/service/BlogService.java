package et.edu.mechara.sms.service;

import et.edu.mechara.sms.domain.BlogPost;
import et.edu.mechara.sms.dto.ApiDtos.BlogPostDetailResponse;
import et.edu.mechara.sms.dto.ApiDtos.BlogPostSummaryResponse;
import et.edu.mechara.sms.dto.ApiDtos.CreateBlogPostRequest;
import et.edu.mechara.sms.exception.ApiException;
import et.edu.mechara.sms.repository.BlogPostRepository;
import et.edu.mechara.sms.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.text.Normalizer;
import java.time.Instant;
import java.util.Locale;
import java.util.Map;

@Service
public class BlogService {
    private final BlogPostRepository blogPosts;
    private final UserRepository users;
    private final AuditService audit;

    public BlogService(BlogPostRepository blogPosts, UserRepository users, AuditService audit) {
        this.blogPosts = blogPosts;
        this.users = users;
        this.audit = audit;
    }

    public Page<BlogPostSummaryResponse> publicPosts(Pageable pageable, String language) {
        return blogPosts.findByPublishedTrue(pageable).map(post -> new BlogPostSummaryResponse(
                post.id, post.slug, localized(post.titleEn, post.titleOm, post.titleAm, language),
                excerpt(post, language), post.publishedAt));
    }

    public BlogPostDetailResponse publicPost(String slug, String language) {
        BlogPost post = blogPosts.findBySlugAndPublishedTrue(slug)
                .orElseThrow(() -> ApiException.notFound("Blog post not found"));
        return new BlogPostDetailResponse(post.id, post.slug,
                localized(post.titleEn, post.titleOm, post.titleAm, language),
                localized(post.excerptEn, post.excerptOm, post.excerptAm, language),
                localized(post.bodyEn, post.bodyOm, post.bodyAm, language), post.publishedAt);
    }

    public Page<BlogPost> adminPosts(Pageable pageable) {
        return blogPosts.findAll(pageable);
    }

    @Transactional
    public BlogPost save(CreateBlogPostRequest request, Long id) {
        BlogPost post = id == null ? new BlogPost()
                : blogPosts.findById(id).orElseThrow(() -> ApiException.notFound("Blog post not found"));
        boolean wasPublished = post.published;
        if (id == null) {
            post.slug = uniqueSlug(request.titleEn(), null);
            String username = SecurityContextHolder.getContext().getAuthentication().getName();
            users.findByUsername(username).ifPresent(user -> post.createdBy = user.id);
        }
        post.titleEn = request.titleEn().trim();
        post.titleOm = cleanOptional(request.titleOm());
        post.titleAm = cleanOptional(request.titleAm());
        post.excerptEn = cleanOptional(request.excerptEn());
        post.excerptOm = cleanOptional(request.excerptOm());
        post.excerptAm = cleanOptional(request.excerptAm());
        post.bodyEn = request.bodyEn().trim();
        post.bodyOm = cleanOptional(request.bodyOm());
        post.bodyAm = cleanOptional(request.bodyAm());
        post.published = request.published();
        if (post.published && (!wasPublished || post.publishedAt == null)) post.publishedAt = Instant.now();

        BlogPost saved = blogPosts.save(post);
        audit.record(id == null ? "BLOG_POST_CREATED" : "BLOG_POST_UPDATED", "BlogPost", saved.id,
                Map.of("slug", saved.slug, "published", saved.published));
        return saved;
    }

    @Transactional
    public void delete(Long id) {
        BlogPost post = blogPosts.findById(id).orElseThrow(() -> ApiException.notFound("Blog post not found"));
        blogPosts.delete(post);
        audit.record("BLOG_POST_DELETED", "BlogPost", id, Map.of("slug", post.slug));
    }

    private String uniqueSlug(String title, Long excludedId) {
        String base = Normalizer.normalize(title, Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("(^-+|-+$)", "");
        if (base.isBlank()) base = "school-blog";
        if (base.length() > 150) base = base.substring(0, 150).replaceAll("-+$", "");
        String candidate = base;
        int suffix = 2;
        while (excludedId == null ? blogPosts.existsBySlug(candidate)
                : blogPosts.existsBySlugAndIdNot(candidate, excludedId)) {
            candidate = base + "-" + suffix++;
        }
        return candidate;
    }

    private static String cleanOptional(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private static String localized(String english, String oromo, String amharic, String language) {
        return switch (language) {
            case "om" -> oromo == null || oromo.isBlank() ? english : oromo;
            case "am" -> amharic == null || amharic.isBlank() ? english : amharic;
            default -> english;
        };
    }

    private static String excerpt(BlogPost post, String language) {
        String localizedExcerpt = localized(post.excerptEn, post.excerptOm, post.excerptAm, language);
        String value = localizedExcerpt == null || localizedExcerpt.isBlank()
                ? localized(post.bodyEn, post.bodyOm, post.bodyAm, language)
                : localizedExcerpt;
        String compact = value.replaceAll("\\s+", " ").trim();
        return compact.length() <= 220 ? compact : compact.substring(0, 217) + "...";
    }
}
