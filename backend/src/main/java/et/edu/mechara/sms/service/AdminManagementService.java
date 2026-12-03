package et.edu.mechara.sms.service;

import et.edu.mechara.sms.domain.*;
import et.edu.mechara.sms.dto.ApiDtos.*;
import et.edu.mechara.sms.exception.ApiException;
import et.edu.mechara.sms.repository.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Objects;
import java.time.Instant;
import java.util.Map;

@Service
public class AdminManagementService {
    private final AcademicYearRepository years;
    private final SectionRepository sections;
    private final StudentRepository students;
    private final ParentStudentRepository parentLinks;
    private final TeacherRepository teachers;
    private final SubjectRepository subjects;
    private final TeachingAssignmentRepository assignments;
    private final AssessmentRepository assessments;
    private final AttendanceRecordRepository attendance;
    private final UserRepository users;
    private final NoticeRepository notices;
    private final AuditLogRepository auditLogs;
    private final StudentScoreRepository scores;
    private final PasswordEncoder passwordEncoder;
    private final AuditService audit;

    public AdminManagementService(AcademicYearRepository years, SectionRepository sections, StudentRepository students,
                                  ParentStudentRepository parentLinks, TeacherRepository teachers, SubjectRepository subjects,
                                  TeachingAssignmentRepository assignments, AssessmentRepository assessments,
                                  AttendanceRecordRepository attendance, UserRepository users, NoticeRepository notices,
                                  AuditLogRepository auditLogs, StudentScoreRepository scores,
                                  PasswordEncoder passwordEncoder, AuditService audit) {
        this.years = years; this.sections = sections; this.students = students; this.parentLinks = parentLinks;
        this.teachers = teachers; this.subjects = subjects; this.assignments = assignments; this.assessments = assessments;
        this.attendance = attendance; this.users = users; this.notices = notices; this.auditLogs = auditLogs;
        this.scores = scores; this.passwordEncoder = passwordEncoder; this.audit = audit;
    }

    public Page<AcademicYear> years(Pageable page) { return years.findAll(page); }
    public Page<Section> sections(Pageable page) { return sections.findAll(page); }
    public Page<Student> students(Pageable page) { return students.findAll(page); }
    public Page<Teacher> teachers(Pageable page) { return teachers.findAll(page); }
    public Page<Subject> subjects(Pageable page) { return subjects.findAll(page); }
    public Page<TeachingAssignment> assignments(Pageable page) { return assignments.findAll(page); }
    public Page<ParentStudent> parentLinks(Pageable page) { return parentLinks.findAll(page); }
    public Page<Notice> notices(Pageable page) { return notices.findAll(page); }
    public Page<AuditLog> auditLogs(Pageable page) { return auditLogs.findAll(page); }
    public Page<Assessment> assessments(Pageable page) { return assessments.findAll(page); }
    public Page<AttendanceRecord> attendanceRecords(Pageable page) { return attendance.findAll(page); }
    public Page<StudentScore> scores(Pageable page) { return scores.findAll(page); }
    public UserEntity parent(Long id) {
        UserEntity user = users.findById(id).orElseThrow(() -> ApiException.notFound("Parent account not found"));
        if (user.role != Role.PARENT) throw ApiException.badRequest("Account is not a parent");
        return user;
    }
    public Page<ManagedUserResponse> parents(Pageable page) {
        return users.findByRole(Role.PARENT, page)
                .map(user -> new ManagedUserResponse(user.id, user.formattedUserNumber(), user.username, user.role.name(), user.enabled));
    }
    public Page<ManagedUserResponse> users(Pageable page) {
        return users.findAll(page).map(user -> new ManagedUserResponse(user.id, user.formattedUserNumber(), user.username, user.role.name(), user.enabled));
    }

    @Transactional
    public ManagedUserResponse createRegistrar(CreateRegistrarRequest request) {
        ensureAccountIdAvailable();
        if (users.existsByUsername(request.username())) throw ApiException.conflict("Username already exists");
        UserEntity user = users.saveAndFlush(new UserEntity(request.username(), passwordEncoder.encode(request.initialPassword()), Role.REGISTRAR));
        audit.record("REGISTRAR_CREATED", "User", user.id, Map.of());
        return new ManagedUserResponse(user.id, user.formattedUserNumber(), user.username, user.role.name(), user.enabled);
    }

    @Transactional
    public ManagedUserResponse updateUser(Long id, UpdateManagedUserRequest request) {
        UserEntity user = users.findById(id).orElseThrow(() -> ApiException.notFound("User not found"));
        String actor = SecurityContextHolder.getContext().getAuthentication().getName();
        if (user.username.equals(actor) && !request.enabled())
            throw ApiException.conflict("You cannot disable your own account while signed in");
        if (user.role == Role.SUPER_ADMIN && user.enabled && !request.enabled()
                && users.countByRoleAndEnabledTrue(Role.SUPER_ADMIN) <= 1)
            throw ApiException.conflict("The last enabled super administrator cannot be disabled");
        users.findByUsername(request.username()).filter(found -> !found.id.equals(id))
                .ifPresent(found -> { throw ApiException.conflict("Username already exists"); });
        user.username = request.username();
        user.enabled = request.enabled();
        if (request.newPassword() != null && !request.newPassword().isBlank())
            user.passwordHash = passwordEncoder.encode(request.newPassword());
        syncProfileAccess(user, request.enabled());
        users.save(user);
        audit.record("USER_ACCOUNT_UPDATED", "User", id, Map.of("role", user.role.name(), "enabled", user.enabled));
        return new ManagedUserResponse(user.id, user.formattedUserNumber(), user.username, user.role.name(), user.enabled);
    }

    @Transactional
    public ManagedUserResponse deactivateUser(Long id) {
        UserEntity user = users.findById(id).orElseThrow(() -> ApiException.notFound("User not found"));
        String actor = SecurityContextHolder.getContext().getAuthentication().getName();
        if (user.username.equals(actor)) throw ApiException.conflict("You cannot deactivate your own account while signed in");
        if (user.role == Role.SUPER_ADMIN && user.enabled && users.countByRoleAndEnabledTrue(Role.SUPER_ADMIN) <= 1)
            throw ApiException.conflict("The last enabled super administrator cannot be deactivated");
        user.enabled = false;
        syncProfileAccess(user, false);
        users.save(user);
        audit.record("USER_ACCOUNT_DEACTIVATED", "User", id, Map.of("role", user.role.name()));
        return new ManagedUserResponse(user.id, user.formattedUserNumber(), user.username, user.role.name(), user.enabled);
    }

    @Transactional
    public Assessment updateAssessment(Long id, UpdateAssessmentRequest request) {
        Assessment assessment = assessments.findById(id).orElseThrow(() -> ApiException.notFound("Assessment not found"));
        boolean existingScoresExceedMaximum = scores.findByAssessmentId(id).stream()
                .anyMatch(score -> score.rawScore.compareTo(request.maxRawScore()) > 0);
        if (existingScoresExceedMaximum)
            throw ApiException.conflict("Maximum raw score cannot be lower than an already recorded score");
        assessment.title = request.title(); assessment.term = request.term(); assessment.weight = request.weight();
        assessment.maxRawScore = request.maxRawScore(); assessment.locked = request.locked();
        audit.record("ASSESSMENT_UPDATED", "Assessment", id, Map.of("locked", assessment.locked));
        return assessments.save(assessment);
    }

    @Transactional
    public Assessment createAssessment(AssessmentRequest request) {
        if (!assignments.existsById(request.assignmentId()))
            throw ApiException.notFound("Teaching assignment not found");
        Assessment assessment = new Assessment();
        assessment.assignmentId = request.assignmentId(); assessment.title = request.title();
        assessment.term = request.term(); assessment.weight = request.weight();
        assessment.maxRawScore = request.maxRawScore(); assessment.locked = false;
        Assessment saved = assessments.save(assessment);
        audit.record("ASSESSMENT_CREATED_BY_ADMIN", "Assessment", saved.id, Map.of("assignmentId", saved.assignmentId.toString()));
        return saved;
    }

    @Transactional
    public void deleteAssessment(Long id) {
        Assessment assessment = assessments.findById(id).orElseThrow(() -> ApiException.notFound("Assessment not found"));
        if (scores.existsByAssessmentId(id))
            throw ApiException.conflict("Assessment has scores and cannot be deleted");
        assessments.delete(assessment);
        audit.record("ASSESSMENT_DELETED", "Assessment", id, Map.of());
    }

    @Transactional
    public AttendanceRecord createAttendance(ManageAttendanceRequest request) {
        Student student = students.findById(request.studentId()).orElseThrow(() -> ApiException.notFound("Student not found"));
        if (!student.sectionId.equals(request.sectionId()))
            throw ApiException.badRequest("Student does not belong to the attendance section");
        if (attendance.findByStudentIdAndAttendanceDate(request.studentId(), request.attendanceDate()).isPresent())
            throw ApiException.conflict("Attendance already exists for this student and date");
        AttendanceRecord record = new AttendanceRecord();
        record.studentId = request.studentId(); record.sectionId = request.sectionId();
        record.attendanceDate = request.attendanceDate(); record.status = request.status(); record.note = request.note();
        record.recordedBy = currentUserId();
        AttendanceRecord saved = attendance.save(record);
        audit.record("ATTENDANCE_RECORD_CREATED", "AttendanceRecord", saved.id, Map.of("studentId", saved.studentId.toString()));
        return saved;
    }

    @Transactional
    public AttendanceRecord updateAttendance(Long id, ManageAttendanceRequest request) {
        AttendanceRecord record = attendance.findById(id).orElseThrow(() -> ApiException.notFound("Attendance record not found"));
        Student student = students.findById(request.studentId()).orElseThrow(() -> ApiException.notFound("Student not found"));
        if (!student.sectionId.equals(request.sectionId()))
            throw ApiException.badRequest("Student does not belong to the attendance section");
        attendance.findByStudentIdAndAttendanceDate(request.studentId(), request.attendanceDate())
                .filter(existing -> !Objects.equals(existing.id, id))
                .ifPresent(existing -> { throw ApiException.conflict("Attendance already exists for this student and date"); });
        record.studentId = request.studentId(); record.sectionId = request.sectionId();
        record.attendanceDate = request.attendanceDate(); record.status = request.status(); record.note = request.note();
        record.recordedBy = currentUserId();
        audit.record("ATTENDANCE_RECORD_UPDATED", "AttendanceRecord", id, Map.of("studentId", record.studentId.toString()));
        return attendance.save(record);
    }

    @Transactional
    public void deleteAttendance(Long id) {
        AttendanceRecord record = attendance.findById(id).orElseThrow(() -> ApiException.notFound("Attendance record not found"));
        attendance.delete(record);
        audit.record("ATTENDANCE_RECORD_DELETED", "AttendanceRecord", id, Map.of("studentId", record.studentId.toString()));
    }

    @Transactional
    public StudentScore createScore(ManageScoreRequest request) {
        Assessment assessment = assessments.findById(request.assessmentId()).orElseThrow(() -> ApiException.notFound("Assessment not found"));
        if (assessment.locked) throw ApiException.conflict("Assessment is locked");
        if (scores.existsByAssessmentIdAndStudentId(request.assessmentId(), request.studentId()))
            throw ApiException.conflict("A score already exists for this student and assessment");
        Student student = students.findById(request.studentId()).orElseThrow(() -> ApiException.notFound("Student not found"));
        TeachingAssignment assignment = assignments.findById(assessment.assignmentId)
                .orElseThrow(() -> ApiException.notFound("Teaching assignment not found"));
        if (!student.sectionId.equals(assignment.sectionId))
            throw ApiException.badRequest("Student is not in the assessment section");
        GradingService.validateScore(request.rawScore(), assessment.maxRawScore);
        StudentScore score = new StudentScore();
        score.assessmentId = request.assessmentId(); score.studentId = request.studentId();
        score.rawScore = request.rawScore(); score.remarks = request.remarks(); score.enteredBy = currentUserId();
        StudentScore saved = scores.save(score);
        audit.record("STUDENT_SCORE_CREATED", "StudentScore", saved.id, Map.of("assessmentId", assessment.id.toString()));
        return saved;
    }

    @Transactional
    public StudentScore updateScore(Long id, ManageScoreRequest request) {
        StudentScore score = scores.findById(id).orElseThrow(() -> ApiException.notFound("Score not found"));
        Assessment assessment = assessments.findById(request.assessmentId()).orElseThrow(() -> ApiException.notFound("Assessment not found"));
        if (assessment.locked) throw ApiException.conflict("Assessment is locked");
        scores.findByAssessmentIdAndStudentId(request.assessmentId(), request.studentId())
                .filter(existing -> !Objects.equals(existing.id, id))
                .ifPresent(existing -> { throw ApiException.conflict("A score already exists for this student and assessment"); });
        Student student = students.findById(request.studentId()).orElseThrow(() -> ApiException.notFound("Student not found"));
        TeachingAssignment assignment = assignments.findById(assessment.assignmentId)
                .orElseThrow(() -> ApiException.notFound("Teaching assignment not found"));
        if (!student.sectionId.equals(assignment.sectionId))
            throw ApiException.badRequest("Student is not in the assessment section");
        GradingService.validateScore(request.rawScore(), assessment.maxRawScore);
        score.assessmentId = request.assessmentId(); score.studentId = request.studentId();
        score.rawScore = request.rawScore(); score.remarks = request.remarks(); score.enteredBy = currentUserId();
        audit.record("STUDENT_SCORE_UPDATED", "StudentScore", id, Map.of("assessmentId", assessment.id.toString()));
        return scores.save(score);
    }

    @Transactional
    public void deleteScore(Long id) {
        StudentScore score = scores.findById(id).orElseThrow(() -> ApiException.notFound("Score not found"));
        Assessment assessment = assessments.findById(score.assessmentId).orElseThrow(() -> ApiException.notFound("Assessment not found"));
        if (assessment.locked) throw ApiException.conflict("Assessment is locked");
        scores.delete(score);
        audit.record("STUDENT_SCORE_DELETED", "StudentScore", id, Map.of("assessmentId", assessment.id.toString()));
    }

    @Transactional
    public AcademicYear updateYear(Long id, CreateAcademicYearRequest request) {
        if (!request.endDate().isAfter(request.startDate())) throw ApiException.badRequest("Academic year end date must follow start date");
        AcademicYear year = years.findById(id).orElseThrow(() -> ApiException.notFound("Academic year not found"));
        year.name = request.name(); year.startDate = request.startDate(); year.endDate = request.endDate();
        audit.record("ACADEMIC_YEAR_UPDATED", "AcademicYear", id, Map.of("name", year.name));
        return years.save(year);
    }

    @Transactional
    public void deleteYear(Long id) {
        AcademicYear year = years.findById(id).orElseThrow(() -> ApiException.notFound("Academic year not found"));
        if (year.current || sections.existsByAcademicYearId(id) || assignments.existsByAcademicYearId(id))
            throw ApiException.conflict("Academic year is active or referenced and cannot be deleted");
        years.delete(year);
        audit.record("ACADEMIC_YEAR_DELETED", "AcademicYear", id, Map.of());
    }

    @Transactional
    public Section updateSection(Long id, CreateSectionRequest request) {
        validateGradeStream(request.grade(), request.stream());
        if (!years.existsById(request.academicYearId())) throw ApiException.notFound("Academic year not found");
        Section section = sections.findById(id).orElseThrow(() -> ApiException.notFound("Section not found"));
        boolean classificationChanged = section.grade != request.grade() || section.stream != request.stream()
                || !section.academicYearId.equals(request.academicYearId());
        if (classificationChanged && (students.existsBySectionId(id) || assignments.existsBySectionId(id)
                || attendance.existsBySectionId(id)))
            throw ApiException.conflict("A section with students, attendance, or assignments cannot change grade, stream, or academic year");
        section.name = request.name(); section.grade = request.grade(); section.stream = request.stream();
        section.academicYearId = request.academicYearId();
        audit.record("SECTION_UPDATED", "Section", id, Map.of("grade", section.grade, "stream", section.stream.name()));
        return sections.save(section);
    }

    @Transactional
    public void deleteSection(Long id) {
        Section section = sections.findById(id).orElseThrow(() -> ApiException.notFound("Section not found"));
        if (students.existsBySectionId(id) || assignments.existsBySectionId(id) || attendance.existsBySectionId(id))
            throw ApiException.conflict("Section has students, attendance, or assignments and cannot be deleted");
        sections.delete(section);
        audit.record("SECTION_DELETED", "Section", id, Map.of());
    }

    @Transactional
    public Student updateStudent(Long id, UpdateStudentRequest request) {
        if (!sections.existsById(request.sectionId())) throw ApiException.notFound("Section not found");
        Student student = students.findById(id).orElseThrow(() -> ApiException.notFound("Student not found"));
        student.studentNumber = request.studentNumber(); student.firstName = request.firstName();
        student.middleName = request.middleName(); student.lastName = request.lastName();
        student.dateOfBirth = request.dateOfBirth(); student.gender = request.gender();
        student.sectionId = request.sectionId(); student.enrolledOn = request.enrolledOn();
        audit.record("STUDENT_UPDATED", "Student", id, Map.of("studentNumber", student.studentNumber));
        return students.save(student);
    }

    @Transactional
    public Student setStudentActive(Long id, boolean active) {
        Student student = students.findById(id).orElseThrow(() -> ApiException.notFound("Student not found"));
        student.active = active;
        users.findById(student.userId).ifPresent(user -> user.enabled = active);
        audit.record(active ? "STUDENT_REACTIVATED" : "STUDENT_DEACTIVATED", "Student", id, Map.of());
        return students.save(student);
    }

    @Transactional
    public ManagedUserResponse updateParent(Long id, UpdateParentRequest request) {
        UserEntity user = users.findById(id).orElseThrow(() -> ApiException.notFound("Parent account not found"));
        if (user.role != Role.PARENT) throw ApiException.badRequest("Account is not a parent");
        users.findByUsername(request.username()).filter(found -> !found.id.equals(id))
                .ifPresent(found -> { throw ApiException.conflict("Username already exists"); });
        user.username = request.username();
        user.enabled = request.enabled();
        if (request.newPassword() != null && !request.newPassword().isBlank())
            user.passwordHash = passwordEncoder.encode(request.newPassword());
        users.save(user);
        audit.record("PARENT_ACCOUNT_UPDATED", "User", id, Map.of("enabled", user.enabled));
        return new ManagedUserResponse(user.id, user.formattedUserNumber(), user.username, user.role.name(), user.enabled);
    }

    private void ensureAccountIdAvailable() {
        if (users.count() >= 9999) throw ApiException.conflict("The four-digit account ID limit (9999) has been reached");
    }

    @Transactional
    public void deleteParentLink(Long parentId, Long studentId) {
        ParentStudent.Key key = new ParentStudent.Key(parentId, studentId);
        ParentStudent link = parentLinks.findById(key).orElseThrow(() -> ApiException.notFound("Parent-student link not found"));
        parentLinks.delete(link);
        audit.record("PARENT_UNLINKED", "Student", studentId, Map.of("parentUserId", parentId.toString()));
    }

    @Transactional
    public ParentStudent updateParentLink(Long parentId, Long studentId, UpdateParentLinkRequest request) {
        ParentStudent.Key key = new ParentStudent.Key(parentId, studentId);
        ParentStudent link = parentLinks.findById(key).orElseThrow(() -> ApiException.notFound("Parent-student link not found"));
        link.relationship = request.relationship();
        audit.record("PARENT_LINK_UPDATED", "Student", studentId, Map.of("parentUserId", parentId.toString()));
        return parentLinks.save(link);
    }

    @Transactional
    public Teacher updateTeacher(Long id, UpdateTeacherRequest request) {
        Teacher teacher = teachers.findById(id).orElseThrow(() -> ApiException.notFound("Teacher not found"));
        teacher.employeeNumber = request.employeeNumber(); teacher.firstName = request.firstName();
        teacher.lastName = request.lastName(); teacher.active = request.active();
        users.findById(teacher.userId).ifPresent(user -> user.enabled = request.active());
        audit.record("TEACHER_UPDATED", "Teacher", id, Map.of("active", teacher.active));
        return teachers.save(teacher);
    }

    @Transactional
    public void deleteTeacher(Long id) {
        Teacher teacher = teachers.findById(id).orElseThrow(() -> ApiException.notFound("Teacher not found"));
        teacher.active = false;
        users.findById(teacher.userId).ifPresent(user -> user.enabled = false);
        teachers.save(teacher);
        audit.record("TEACHER_DEACTIVATED", "Teacher", id, Map.of());
    }

    @Transactional
    public Subject updateSubject(Long id, UpdateSubjectRequest request) {
        validateGradeStream(request.grade(), request.stream());
        Subject subject = subjects.findById(id).orElseThrow(() -> ApiException.notFound("Subject not found"));
        boolean classificationChanged = subject.grade != request.grade() || subject.stream != request.stream();
        if (classificationChanged && assignments.existsBySubjectId(id))
            throw ApiException.conflict("A subject with teaching assignments cannot change grade or stream");
        subject.code = request.code(); subject.name = request.name(); subject.grade = request.grade();
        subject.stream = request.stream(); subject.active = request.active();
        audit.record("SUBJECT_UPDATED", "Subject", id, Map.of("active", subject.active));
        return subjects.save(subject);
    }

    @Transactional
    public void deleteSubject(Long id) {
        Subject subject = subjects.findById(id).orElseThrow(() -> ApiException.notFound("Subject not found"));
        subject.active = false;
        subjects.save(subject);
        audit.record("SUBJECT_ARCHIVED", "Subject", id, Map.of());
    }

    @Transactional
    public TeachingAssignment updateAssignment(Long id, UpdateAssignmentRequest request) {
        if (assessments.existsByAssignmentId(id))
            throw ApiException.conflict("Assignment with assessments cannot be changed");
        TeachingAssignment assignment = assignments.findById(id).orElseThrow(() -> ApiException.notFound("Assignment not found"));
        Teacher teacher = teachers.findById(request.teacherId()).orElseThrow(() -> ApiException.notFound("Teacher not found"));
        Subject subject = subjects.findById(request.subjectId()).orElseThrow(() -> ApiException.notFound("Subject not found"));
        Section section = sections.findById(request.sectionId()).orElseThrow(() -> ApiException.notFound("Section not found"));
        AcademicYear year = years.findById(request.academicYearId()).orElseThrow(() -> ApiException.notFound("Academic year not found"));
        validateGradeStream(section.grade, section.stream);
        if (!teacher.active || !subject.active || section.grade != subject.grade || section.stream != subject.stream || !section.academicYearId.equals(year.id))
            throw ApiException.badRequest("Teacher, subject, section, and academic year do not match");
        assignment.teacherId = teacher.id; assignment.subjectId = subject.id; assignment.sectionId = section.id; assignment.academicYearId = year.id;
        audit.record("TEACHING_ASSIGNMENT_UPDATED", "TeachingAssignment", id, Map.of());
        return assignments.save(assignment);
    }

    @Transactional
    public void deleteAssignment(Long id) {
        TeachingAssignment assignment = assignments.findById(id).orElseThrow(() -> ApiException.notFound("Assignment not found"));
        if (assessments.existsByAssignmentId(id))
            throw ApiException.conflict("Assignment has assessments and cannot be deleted");
        assignments.delete(assignment);
        audit.record("TEACHING_ASSIGNMENT_DELETED", "TeachingAssignment", id, Map.of());
    }

    @Transactional
    public Notice saveNotice(CreateNoticeRequest request, Long id) {
        Notice notice = id == null ? new Notice() : notices.findById(id).orElseThrow(() -> ApiException.notFound("Notice not found"));
        boolean wasPublished = notice.published;
        notice.category = request.category(); notice.titleEn = request.titleEn(); notice.titleOm = request.titleOm();
        notice.titleAm = request.titleAm(); notice.bodyEn = request.bodyEn(); notice.bodyOm = request.bodyOm();
        notice.bodyAm = request.bodyAm(); notice.published = request.published();
        if (notice.published && (!wasPublished || notice.publishedAt == null)) notice.publishedAt = Instant.now();
        if (id == null) {
            String username = SecurityContextHolder.getContext().getAuthentication().getName();
            users.findByUsername(username).ifPresent(user -> notice.createdBy = user.id);
        }
        Notice saved = notices.save(notice);
        audit.record(id == null ? "NOTICE_CREATED" : "NOTICE_UPDATED", "Notice", saved.id, Map.of("published", saved.published));
        return saved;
    }

    @Transactional
    public void deleteNotice(Long id) {
        Notice notice = notices.findById(id).orElseThrow(() -> ApiException.notFound("Notice not found"));
        notices.delete(notice);
        audit.record("NOTICE_DELETED", "Notice", id, Map.of());
    }

    private static void validateGradeStream(short grade, SchoolStream stream) {
        boolean valid = grade <= 10 ? stream == SchoolStream.GENERAL
                : stream == SchoolStream.NATURAL_SCIENCE || stream == SchoolStream.SOCIAL_SCIENCE;
        if (!valid) throw ApiException.badRequest("Grades 9–10 use GENERAL; Grades 11–12 use NATURAL_SCIENCE or SOCIAL_SCIENCE");
    }

    private Long currentUserId() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return users.findByUsername(username).orElseThrow(() -> ApiException.notFound("User not found")).id;
    }

    private void syncProfileAccess(UserEntity user, boolean enabled) {
        if (user.role == Role.STUDENT) {
            students.findByUserId(user.id).ifPresent(student -> student.active = enabled);
        } else if (user.role == Role.TEACHER) {
            teachers.findByUserId(user.id).ifPresent(teacher -> teacher.active = enabled);
        }
    }
}
