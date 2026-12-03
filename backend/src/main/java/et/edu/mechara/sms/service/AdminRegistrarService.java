package et.edu.mechara.sms.service;

import et.edu.mechara.sms.domain.*;
import et.edu.mechara.sms.dto.ApiDtos.*;
import et.edu.mechara.sms.exception.ApiException;
import et.edu.mechara.sms.repository.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.Map;

@Service
public class AdminRegistrarService {
    private final AcademicYearRepository years;
    private final SectionRepository sections;
    private final StudentRepository students;
    private final UserRepository users;
    private final ParentStudentRepository parentStudents;
    private final TeacherRepository teachers;
    private final SubjectRepository subjects;
    private final TeachingAssignmentRepository assignments;
    private final PasswordEncoder passwordEncoder;
    private final AuditService audit;

    public AdminRegistrarService(AcademicYearRepository years, SectionRepository sections, StudentRepository students,
                                 UserRepository users, ParentStudentRepository parentStudents, TeacherRepository teachers,
                                 SubjectRepository subjects, TeachingAssignmentRepository assignments,
                                 PasswordEncoder passwordEncoder, AuditService audit) {
        this.years = years; this.sections = sections; this.students = students; this.users = users;
        this.parentStudents = parentStudents; this.teachers = teachers; this.subjects = subjects;
        this.assignments = assignments; this.passwordEncoder = passwordEncoder; this.audit = audit;
    }

    @Transactional
    public AcademicYear createAcademicYear(CreateAcademicYearRequest request) {
        if (!request.endDate().isAfter(request.startDate())) throw ApiException.badRequest("Academic year end date must follow start date");
        AcademicYear year = new AcademicYear();
        year.name = request.name(); year.startDate = request.startDate(); year.endDate = request.endDate();
        AcademicYear saved = years.save(year);
        audit.record("ACADEMIC_YEAR_CREATED", "AcademicYear", saved.id, Map.of("name", saved.name));
        return saved;
    }

    @Transactional
    public AcademicYear activateAcademicYear(Long id) {
        AcademicYear target = years.findById(id).orElseThrow(() -> ApiException.notFound("Academic year not found"));
        years.clearCurrentExcept(id);
        target.current = true;
        audit.record("ACADEMIC_YEAR_ACTIVATED", "AcademicYear", id, Map.of());
        return years.save(target);
    }

    @Transactional
    public Section createSection(CreateSectionRequest request) {
        validateGradeStream(request.grade(), request.stream());
        if (!years.existsById(request.academicYearId())) throw ApiException.notFound("Academic year not found");
        Section section = new Section();
        section.name = request.name(); section.grade = request.grade(); section.stream = request.stream();
        section.academicYearId = request.academicYearId();
        Section saved = sections.save(section);
        audit.record("SECTION_CREATED", "Section", saved.id, Map.of("grade", saved.grade, "stream", saved.stream.name()));
        return saved;
    }

    @Transactional
    public Student enrollStudent(EnrollStudentRequest request) {
        ensureUsernameAvailable(request.username());
        Section section = sections.findById(request.sectionId()).orElseThrow(() -> ApiException.notFound("Section not found"));
        UserEntity user = users.save(new UserEntity(request.username(), passwordEncoder.encode(request.initialPassword()), Role.STUDENT));
        Student student = new Student();
        student.userId = user.id; student.studentNumber = request.studentNumber();
        student.firstName = request.firstName(); student.middleName = request.middleName(); student.lastName = request.lastName();
        student.dateOfBirth = request.dateOfBirth(); student.gender = request.gender(); student.sectionId = section.id;
        student.enrolledOn = request.enrolledOn() == null ? LocalDate.now() : request.enrolledOn();
        Student saved = students.save(student);
        audit.record("STUDENT_ENROLLED", "Student", saved.id, Map.of("studentNumber", saved.studentNumber));
        return saved;
    }

    @Transactional
    public UserEntity createParent(CreateParentRequest request) {
        ensureUsernameAvailable(request.username());
        UserEntity parent = users.saveAndFlush(new UserEntity(request.username(), passwordEncoder.encode(request.initialPassword()), Role.PARENT));
        audit.record("PARENT_CREATED", "User", parent.id, Map.of());
        return parent;
    }

    @Transactional
    public ParentStudent linkParent(LinkParentRequest request) {
        UserEntity parent = users.findById(request.parentUserId()).orElseThrow(() -> ApiException.notFound("Parent account not found"));
        if (parent.role != Role.PARENT) throw ApiException.badRequest("Linked user must have the PARENT role");
        if (!students.existsById(request.studentId())) throw ApiException.notFound("Student not found");
        ParentStudent link = new ParentStudent();
        link.parentUserId = parent.id; link.studentId = request.studentId(); link.relationship = request.relationship();
        ParentStudent saved = parentStudents.save(link);
        audit.record("PARENT_LINKED", "Student", request.studentId(), Map.of("parentUserId", parent.id.toString()));
        return saved;
    }

    @Transactional
    public Teacher createTeacher(CreateTeacherRequest request) {
        ensureUsernameAvailable(request.username());
        UserEntity user = users.save(new UserEntity(request.username(), passwordEncoder.encode(request.initialPassword()), Role.TEACHER));
        Teacher teacher = new Teacher();
        teacher.userId = user.id; teacher.employeeNumber = request.employeeNumber();
        teacher.firstName = request.firstName(); teacher.lastName = request.lastName();
        Teacher saved = teachers.save(teacher);
        audit.record("TEACHER_CREATED", "Teacher", saved.id, Map.of("employeeNumber", saved.employeeNumber));
        return saved;
    }

    @Transactional
    public Subject createSubject(CreateSubjectRequest request) {
        validateGradeStream(request.grade(), request.stream());
        Subject subject = new Subject();
        subject.code = request.code(); subject.name = request.name();
        subject.grade = request.grade(); subject.stream = request.stream();
        Subject saved = subjects.save(subject);
        audit.record("SUBJECT_CREATED", "Subject", saved.id, Map.of("code", saved.code));
        return saved;
    }

    @Transactional
    public TeachingAssignment assignTeaching(AssignTeachingRequest request) {
        Teacher teacher = teachers.findById(request.teacherId()).orElseThrow(() -> ApiException.notFound("Teacher not found"));
        Subject subject = subjects.findById(request.subjectId()).orElseThrow(() -> ApiException.notFound("Subject not found"));
        Section section = sections.findById(request.sectionId()).orElseThrow(() -> ApiException.notFound("Section not found"));
        AcademicYear year = years.findById(request.academicYearId()).orElseThrow(() -> ApiException.notFound("Academic year not found"));
        validateGradeStream(section.grade, section.stream);
        if (!teacher.active || !subject.active) throw ApiException.badRequest("Teacher and subject must be active");
        if (!section.academicYearId.equals(year.id) || section.grade != subject.grade || section.stream != subject.stream)
            throw ApiException.badRequest("Subject, section, and academic year do not match");
        TeachingAssignment assignment = new TeachingAssignment();
        assignment.teacherId = teacher.id; assignment.subjectId = subject.id; assignment.sectionId = section.id;
        assignment.academicYearId = year.id;
        TeachingAssignment saved = assignments.save(assignment);
        audit.record("TEACHING_ASSIGNMENT_CREATED", "TeachingAssignment", saved.id, Map.of());
        return saved;
    }

    private void ensureUsernameAvailable(String username) {
        if (users.existsByUsername(username)) throw ApiException.conflict("Username already exists");
        if (users.count() >= 9999) throw ApiException.conflict("The four-digit account ID limit (9999) has been reached");
    }

    private static void validateGradeStream(short grade, SchoolStream stream) {
        boolean valid = grade <= 10 ? stream == SchoolStream.GENERAL
                : stream == SchoolStream.NATURAL_SCIENCE || stream == SchoolStream.SOCIAL_SCIENCE;
        if (!valid) throw ApiException.badRequest("Grades 9–10 use GENERAL; Grades 11–12 use NATURAL_SCIENCE or SOCIAL_SCIENCE");
    }
}
