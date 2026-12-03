package et.edu.mechara.sms.controller;

import et.edu.mechara.sms.domain.*;
import et.edu.mechara.sms.dto.ApiDtos.*;
import et.edu.mechara.sms.service.AdminRegistrarService;
import et.edu.mechara.sms.service.AdminManagementService;
import et.edu.mechara.sms.service.BlogService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin")
@PreAuthorize("hasAnyRole('SUPER_ADMIN','REGISTRAR')")
public class AdminRegistrarController {
    private final AdminRegistrarService service;
    private final AdminManagementService management;
    private final BlogService blogs;

    public AdminRegistrarController(AdminRegistrarService service, AdminManagementService management, BlogService blogs) {
        this.service = service; this.management = management; this.blogs = blogs;
    }

    @GetMapping("/academic-years")
    public Page<AcademicYear> years(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return management.years(paging(page, size));
    }
    @PutMapping("/academic-years/{id}")
    public AcademicYear updateYear(@PathVariable Long id, @Valid @RequestBody CreateAcademicYearRequest request) { return management.updateYear(id, request); }
    @DeleteMapping("/academic-years/{id}")
    public void deleteYear(@PathVariable Long id) { management.deleteYear(id); }

    @GetMapping("/sections")
    public Page<Section> sections(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return management.sections(paging(page, size));
    }
    @PutMapping("/sections/{id}")
    public Section updateSection(@PathVariable Long id, @Valid @RequestBody CreateSectionRequest request) { return management.updateSection(id, request); }
    @DeleteMapping("/sections/{id}")
    public void deleteSection(@PathVariable Long id) { management.deleteSection(id); }

    @GetMapping("/students")
    public Page<Student> students(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return management.students(paging(page, size));
    }
    @PutMapping("/students/{id}")
    public Student updateStudent(@PathVariable Long id, @Valid @RequestBody UpdateStudentRequest request) { return management.updateStudent(id, request); }
    @DeleteMapping("/students/{id}")
    public Student deactivateStudent(@PathVariable Long id) { return management.setStudentActive(id, false); }
    @PostMapping("/students/{id}/reactivate")
    public Student reactivateStudent(@PathVariable Long id) { return management.setStudentActive(id, true); }

    @GetMapping("/parents")
    public Page<ManagedUserResponse> parents(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return management.parents(paging(page, size));
    }
    @PutMapping("/parents/{id}")
    public ManagedUserResponse updateParent(@PathVariable Long id, @Valid @RequestBody UpdateParentRequest request) { return management.updateParent(id, request); }
    @DeleteMapping("/parents/{id}")
    public ManagedUserResponse deactivateParent(@PathVariable Long id) {
        UserEntity existing = management.parent(id);
        return management.updateParent(id, new UpdateParentRequest(existing.username, false, null));
    }

    @GetMapping("/users")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public Page<ManagedUserResponse> users(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return management.users(paging(page, size));
    }
    @PostMapping("/users/registrars")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ManagedUserResponse createRegistrar(@Valid @RequestBody CreateRegistrarRequest request) {
        return management.createRegistrar(request);
    }
    @PutMapping("/users/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ManagedUserResponse updateUser(@PathVariable Long id, @Valid @RequestBody UpdateManagedUserRequest request) {
        return management.updateUser(id, request);
    }
    @DeleteMapping("/users/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ManagedUserResponse deactivateUser(@PathVariable Long id) { return management.deactivateUser(id); }

    @PostMapping("/academic-years")
    public AcademicYear createYear(@Valid @RequestBody CreateAcademicYearRequest request) { return service.createAcademicYear(request); }
    @PostMapping("/academic-years/{id}/activate")
    public AcademicYear activateYear(@PathVariable Long id) { return service.activateAcademicYear(id); }
    @PostMapping("/sections")
    public Section createSection(@Valid @RequestBody CreateSectionRequest request) { return service.createSection(request); }
    @PostMapping("/students")
    public Student enrollStudent(@Valid @RequestBody EnrollStudentRequest request) { return service.enrollStudent(request); }
    @PostMapping("/parents")
    public UserResponse createParent(@Valid @RequestBody CreateParentRequest request) {
        UserEntity user = service.createParent(request);
        return new UserResponse(user.id, user.formattedUserNumber(), user.username, user.role.name());
    }
    @PostMapping("/parent-links")
    public ParentStudent linkParent(@Valid @RequestBody LinkParentRequest request) { return service.linkParent(request); }
    @GetMapping("/parent-links")
    public Page<ParentStudent> parentLinks(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return management.parentLinks(paging(page, size));
    }
    @PutMapping("/parent-links/{parentId}/{studentId}")
    public ParentStudent updateParentLink(@PathVariable Long parentId, @PathVariable Long studentId, @Valid @RequestBody UpdateParentLinkRequest request) {
        return management.updateParentLink(parentId, studentId, request);
    }
    @DeleteMapping("/parent-links/{parentId}/{studentId}")
    public void unlinkParent(@PathVariable Long parentId, @PathVariable Long studentId) { management.deleteParentLink(parentId, studentId); }

    @PostMapping("/teachers")
    public Teacher createTeacher(@Valid @RequestBody CreateTeacherRequest request) { return service.createTeacher(request); }
    @GetMapping("/teachers")
    public Page<Teacher> teachers(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return management.teachers(paging(page, size));
    }
    @PutMapping("/teachers/{id}")
    public Teacher updateTeacher(@PathVariable Long id, @Valid @RequestBody UpdateTeacherRequest request) { return management.updateTeacher(id, request); }
    @DeleteMapping("/teachers/{id}")
    public void deactivateTeacher(@PathVariable Long id) { management.deleteTeacher(id); }

    @PostMapping("/subjects")
    public Subject createSubject(@Valid @RequestBody CreateSubjectRequest request) { return service.createSubject(request); }
    @GetMapping("/subjects")
    public Page<Subject> subjects(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return management.subjects(paging(page, size));
    }
    @PutMapping("/subjects/{id}")
    public Subject updateSubject(@PathVariable Long id, @Valid @RequestBody UpdateSubjectRequest request) { return management.updateSubject(id, request); }
    @DeleteMapping("/subjects/{id}")
    public void archiveSubject(@PathVariable Long id) { management.deleteSubject(id); }

    @PostMapping("/teaching-assignments")
    public TeachingAssignment assign(@Valid @RequestBody AssignTeachingRequest request) { return service.assignTeaching(request); }
    @GetMapping("/teaching-assignments")
    public Page<TeachingAssignment> assignments(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return management.assignments(paging(page, size));
    }
    @PutMapping("/teaching-assignments/{id}")
    public TeachingAssignment updateAssignment(@PathVariable Long id, @Valid @RequestBody UpdateAssignmentRequest request) {
        return management.updateAssignment(id, request);
    }
    @DeleteMapping("/teaching-assignments/{id}")
    public void deleteAssignment(@PathVariable Long id) { management.deleteAssignment(id); }

    @GetMapping("/assessments")
    public Page<Assessment> assessments(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return management.assessments(paging(page, size));
    }
    @PostMapping("/assessments")
    public Assessment createAssessment(@Valid @RequestBody AssessmentRequest request) { return management.createAssessment(request); }
    @PutMapping("/assessments/{id}")
    public Assessment updateAssessment(@PathVariable Long id, @Valid @RequestBody UpdateAssessmentRequest request) {
        return management.updateAssessment(id, request);
    }
    @DeleteMapping("/assessments/{id}")
    public void deleteAssessment(@PathVariable Long id) { management.deleteAssessment(id); }

    @GetMapping("/attendance-records")
    public Page<AttendanceRecord> attendanceRecords(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return management.attendanceRecords(paging(page, size));
    }
    @PostMapping("/attendance-records")
    public AttendanceRecord createAttendance(@Valid @RequestBody ManageAttendanceRequest request) { return management.createAttendance(request); }
    @PutMapping("/attendance-records/{id}")
    public AttendanceRecord updateAttendance(@PathVariable Long id, @Valid @RequestBody ManageAttendanceRequest request) {
        return management.updateAttendance(id, request);
    }
    @DeleteMapping("/attendance-records/{id}")
    public void deleteAttendance(@PathVariable Long id) { management.deleteAttendance(id); }

    @GetMapping("/scores")
    public Page<StudentScore> scores(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return management.scores(paging(page, size));
    }
    @PostMapping("/scores")
    public StudentScore createScore(@Valid @RequestBody ManageScoreRequest request) { return management.createScore(request); }
    @PutMapping("/scores/{id}")
    public StudentScore updateScore(@PathVariable Long id, @Valid @RequestBody ManageScoreRequest request) {
        return management.updateScore(id, request);
    }
    @DeleteMapping("/scores/{id}")
    public void deleteScore(@PathVariable Long id) { management.deleteScore(id); }

    @GetMapping("/notices")
    public Page<Notice> notices(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return management.notices(paging(page, size));
    }
    @PostMapping("/notices")
    public Notice createNotice(@Valid @RequestBody CreateNoticeRequest request) { return management.saveNotice(request, null); }
    @PutMapping("/notices/{id}")
    public Notice updateNotice(@PathVariable Long id, @Valid @RequestBody CreateNoticeRequest request) { return management.saveNotice(request, id); }
    @DeleteMapping("/notices/{id}")
    public void deleteNotice(@PathVariable Long id) { management.deleteNotice(id); }

    @GetMapping("/blog-posts")
    public Page<BlogPost> blogPosts(@RequestParam(defaultValue = "0") int page,
                                    @RequestParam(defaultValue = "10") int size) {
        if (page < 0 || size < 1 || size > 100)
            throw et.edu.mechara.sms.exception.ApiException.badRequest("Invalid pagination values");
        return blogs.adminPosts(PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")));
    }
    @PostMapping("/blog-posts")
    public BlogPost createBlogPost(@Valid @RequestBody CreateBlogPostRequest request) {
        return blogs.save(request, null);
    }
    @PutMapping("/blog-posts/{id}")
    public BlogPost updateBlogPost(@PathVariable Long id, @Valid @RequestBody CreateBlogPostRequest request) {
        return blogs.save(request, id);
    }
    @DeleteMapping("/blog-posts/{id}")
    public void deleteBlogPost(@PathVariable Long id) { blogs.delete(id); }

    @GetMapping("/audit-logs")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public Page<AuditLog> auditLogs(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return management.auditLogs(paging(page, size));
    }

    private static PageRequest paging(int page, int size) {
        if (page < 0 || size < 1 || size > 100) throw et.edu.mechara.sms.exception.ApiException.badRequest("Invalid pagination values");
        return PageRequest.of(page, size);
    }

}
