package et.edu.mechara.sms.dto;

import et.edu.mechara.sms.domain.AttendanceStatus;
import et.edu.mechara.sms.domain.SchoolStream;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public final class ApiDtos {
    private ApiDtos() {}

    public record LoginRequest(@NotBlank String username, @NotBlank String password) {}
    public record RefreshRequest(@NotBlank String refreshToken) {}
    public record TokenResponse(String accessToken, String refreshToken, String tokenType, long expiresIn,
                                String role, String userNumber) {}
    public record UserResponse(Long id, String userNumber, String username, String role) {}
    public record ManagedUserResponse(Long id, String userNumber, String username, String role, boolean enabled) {}
    public record UpdateParentRequest(@NotBlank @Size(max = 80) String username, boolean enabled,
                                      @Size(min = 12, max = 72) String newPassword) {}
    public record UpdateManagedUserRequest(@NotBlank @Size(max = 80) String username, boolean enabled,
                                           @Size(min = 12, max = 72) String newPassword) {}
    public record CreateRegistrarRequest(@NotBlank @Size(max = 80) String username,
                                         @NotBlank @Size(min = 12, max = 72) String initialPassword) {}

    public record CreateAcademicYearRequest(@NotBlank @Size(max = 40) String name,
                                            @NotNull LocalDate startDate, @NotNull LocalDate endDate) {}
    public record UpdateStudentRequest(@NotBlank @Size(max = 40) String studentNumber,
                                       @NotBlank @Size(max = 100) String firstName, @Size(max = 100) String middleName,
                                       @NotBlank @Size(max = 100) String lastName, LocalDate dateOfBirth,
                                       @Size(max = 20) String gender, @NotNull Long sectionId, @NotNull LocalDate enrolledOn) {}
    public record UpdateTeacherRequest(@NotBlank @Size(max = 40) String employeeNumber,
                                       @NotBlank @Size(max = 100) String firstName,
                                       @NotBlank @Size(max = 100) String lastName, boolean active) {}
    public record UpdateSubjectRequest(@NotBlank @Size(max = 30) String code, @NotBlank @Size(max = 100) String name,
                                       @Min(9) @Max(12) short grade, @NotNull SchoolStream stream, boolean active) {}
    public record UpdateAssignmentRequest(@NotNull Long teacherId, @NotNull Long subjectId,
                                          @NotNull Long sectionId, @NotNull Long academicYearId) {}
    public record UpdateParentLinkRequest(@Size(max = 40) String relationship) {}
    public record UpdateAssessmentRequest(@NotBlank @Size(max = 120) String title,
                                          @Min(1) @Max(4) short term,
                                          @NotNull @DecimalMin(value = "0", inclusive = false) BigDecimal weight,
                                          @NotNull @DecimalMin(value = "0", inclusive = false) BigDecimal maxRawScore,
                                          boolean locked) {}
    public record ManageAttendanceRequest(@NotNull Long studentId, @NotNull Long sectionId,
                                          @NotNull LocalDate attendanceDate, @NotNull AttendanceStatus status,
                                          @Size(max = 500) String note) {}
    public record ManageScoreRequest(@NotNull Long assessmentId, @NotNull Long studentId,
                                     @NotNull @DecimalMin("0.00") BigDecimal rawScore,
                                     @Size(max = 500) String remarks) {}
    public record CreateSectionRequest(@NotBlank @Size(max = 80) String name,
                                       @Min(9) @Max(12) short grade, @NotNull SchoolStream stream,
                                       @NotNull Long academicYearId) {}
    public record EnrollStudentRequest(@NotBlank @Size(max = 80) String username,
                                       @NotBlank @Size(min = 12, max = 72) String initialPassword,
                                       @NotBlank @Size(max = 40) String studentNumber,
                                       @NotBlank @Size(max = 100) String firstName,
                                       @Size(max = 100) String middleName,
                                       @NotBlank @Size(max = 100) String lastName,
                                       LocalDate dateOfBirth, @Size(max = 20) String gender,
                                       @NotNull Long sectionId, LocalDate enrolledOn) {}
    public record LinkParentRequest(@NotNull Long parentUserId, @NotNull Long studentId, @Size(max = 40) String relationship) {}
    public record CreateParentRequest(@NotBlank @Size(max = 80) String username,
                                      @NotBlank @Size(min = 12, max = 72) String initialPassword) {}
    public record CreateTeacherRequest(@NotBlank @Size(max = 80) String username,
                                       @NotBlank @Size(min = 12, max = 72) String initialPassword,
                                       @NotBlank @Size(max = 40) String employeeNumber,
                                       @NotBlank @Size(max = 100) String firstName,
                                       @NotBlank @Size(max = 100) String lastName) {}
    public record AssignTeachingRequest(@NotNull Long teacherId, @NotNull Long subjectId,
                                        @NotNull Long sectionId, @NotNull Long academicYearId) {}
    public record CreateSubjectRequest(@NotBlank @Size(max = 30) String code, @NotBlank @Size(max = 100) String name,
                                       @Min(9) @Max(12) short grade, @NotNull SchoolStream stream) {}
    public record AssessmentRequest(@NotNull Long assignmentId, @NotBlank @Size(max = 120) String title,
                                    @Min(1) @Max(4) short term, @NotNull @DecimalMin(value = "0", inclusive = false) BigDecimal weight,
                                    @NotNull @DecimalMin(value = "0", inclusive = false) BigDecimal maxRawScore) {}
    public record AttendanceEntry(@NotNull Long studentId, @NotNull AttendanceStatus status, @Size(max = 500) String note) {}
    public record AttendanceBatchRequest(@NotNull Long sectionId, @NotNull LocalDate attendanceDate,
                                         @NotEmpty @Size(max = 500) List<@NotNull @Valid AttendanceEntry> records) {}
    public record ScoreEntry(@NotNull Long studentId, @NotNull @DecimalMin("0.00") BigDecimal rawScore,
                             @Size(max = 500) String remarks) {}
    public record ScoreBatchRequest(@NotNull Long assessmentId, @NotEmpty @Size(max = 500) List<@NotNull @Valid ScoreEntry> scores) {}
    public record ScoreEntriesRequest(@NotEmpty @Size(max = 500) List<@NotNull @Valid ScoreEntry> scores) {}
    public record CreateNoticeRequest(@NotBlank @Size(max = 50) String category, @NotBlank @Size(max = 200) String titleEn,
                                      @Size(max = 200) String titleOm, @Size(max = 200) String titleAm,
                                      @NotBlank String bodyEn, String bodyOm, String bodyAm, boolean published) {}
    public record NoticeResponse(Long id, String category, String title, String body, java.time.Instant publishedAt) {}
    public record CreateBlogPostRequest(@NotBlank @Size(max = 200) String titleEn,
                                        @Size(max = 200) String titleOm, @Size(max = 200) String titleAm,
                                        @Size(max = 500) String excerptEn, @Size(max = 500) String excerptOm,
                                        @Size(max = 500) String excerptAm,
                                        @NotBlank @Size(max = 20000) String bodyEn,
                                        @Size(max = 20000) String bodyOm, @Size(max = 20000) String bodyAm,
                                        boolean published) {}
    public record BlogPostSummaryResponse(Long id, String slug, String title, String excerpt,
                                          java.time.Instant publishedAt) {}
    public record BlogPostDetailResponse(Long id, String slug, String title, String excerpt, String body,
                                         java.time.Instant publishedAt) {}
    public record SchoolInfo(String name, String location, List<String> grades, List<String> streams, List<String> languages) {}
    public record StudentRosterEntry(Long id, String studentNumber, String firstName, String middleName,
                                     String lastName, Long sectionId) {}
    public record SubjectResult(Long subjectId, String subject, BigDecimal scorePercent) {}
    public record ReportCard(Long studentId, String studentName, List<SubjectResult> subjects,
                             java.util.Map<Integer, BigDecimal> termAverages,
                             java.util.Map<AttendanceStatus, Long> attendanceCounts) {}
}
