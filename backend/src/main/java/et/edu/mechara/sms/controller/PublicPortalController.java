package et.edu.mechara.sms.controller;

import et.edu.mechara.sms.dto.ApiDtos.*;
import et.edu.mechara.sms.exception.ApiException;
import et.edu.mechara.sms.repository.NoticeRepository;
import et.edu.mechara.sms.service.BlogService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/public")
public class PublicPortalController {
    private final NoticeRepository notices;
    private final BlogService blogs;

    public PublicPortalController(NoticeRepository notices, BlogService blogs) {
        this.notices = notices;
        this.blogs = blogs;
    }

    @GetMapping("/school-info")
    public SchoolInfo schoolInfo() {
        return new SchoolInfo("Mechara Secondary School", "Mechara, Oromia, Ethiopia",
                java.util.List.of("9", "10", "11", "12"),
                java.util.List.of("GENERAL", "NATURAL_SCIENCE", "SOCIAL_SCIENCE"),
                java.util.List.of("en", "om", "am"));
    }

    @GetMapping("/notices")
    public Page<NoticeResponse> notices(@RequestParam(defaultValue = "0") int page,
                                        @RequestParam(defaultValue = "20") int size,
                                        @RequestParam(required = false) String category,
                                        @RequestParam(defaultValue = "en") String lang) {
        if (page < 0 || size < 1 || size > 100) throw ApiException.badRequest("Invalid pagination values");
        if (!java.util.Set.of("en", "om", "am").contains(lang)) throw ApiException.badRequest("lang must be en, om, or am");
        PageRequest paging = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "publishedAt"));
        Page<et.edu.mechara.sms.domain.Notice> found = category == null || category.isBlank()
                ? notices.findByPublishedTrue(paging)
                : notices.findByPublishedTrueAndCategoryIgnoreCase(category, paging);
        return found.map(notice -> new NoticeResponse(notice.id, notice.category,
                localized(notice.titleEn, notice.titleOm, notice.titleAm, lang),
                localized(notice.bodyEn, notice.bodyOm, notice.bodyAm, lang), notice.publishedAt));
    }

    @GetMapping("/blog-posts")
    public Page<BlogPostSummaryResponse> blogPosts(@RequestParam(defaultValue = "0") int page,
                                                   @RequestParam(defaultValue = "8") int size,
                                                   @RequestParam(defaultValue = "en") String lang) {
        if (page < 0 || size < 1 || size > 100) throw ApiException.badRequest("Invalid pagination values");
        validateLanguage(lang);
        return blogs.publicPosts(PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "publishedAt")), lang);
    }

    @GetMapping("/blog-posts/{slug}")
    public BlogPostDetailResponse blogPost(@PathVariable String slug,
                                           @RequestParam(defaultValue = "en") String lang) {
        validateLanguage(lang);
        return blogs.publicPost(slug, lang);
    }

    private static void validateLanguage(String language) {
        if (!java.util.Set.of("en", "om", "am").contains(language))
            throw ApiException.badRequest("lang must be en, om, or am");
    }

    private static String localized(String english, String oromo, String amharic, String language) {
        return switch (language) {
            case "om" -> oromo == null || oromo.isBlank() ? english : oromo;
            case "am" -> amharic == null || amharic.isBlank() ? english : amharic;
            default -> english;
        };
    }
}
