package et.edu.mechara.sms.controller;

import et.edu.mechara.sms.domain.*;
import et.edu.mechara.sms.dto.ApiDtos.*;
import et.edu.mechara.sms.repository.*;
import et.edu.mechara.sms.service.AttendanceService;
import et.edu.mechara.sms.service.GradingService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/teacher")
@PreAuthorize("hasRole('TEACHER')")
public class TeacherPortalController {
    private final UserRepository users;
    private final TeacherRepository teachers;
    private final TeachingAssignmentRepository assignments;
    private final AssessmentRepository assessments;
    private final StudentRepository students;
    private final AttendanceService attendanceService;
    private final GradingService gradingService;

    public TeacherPortalController(UserRepository users, TeacherRepository teachers, TeachingAssignmentRepository assignments,
                                   AssessmentRepository assessments, StudentRepository students,
                                   AttendanceService attendanceService, GradingService gradingService) {
        this.users = users; this.teachers = teachers; this.assignments = assignments; this.assessments = assessments;
        this.students = students;
        this.attendanceService = attendanceService; this.gradingService = gradingService;
    }

    @GetMapping("/assignments")
    public List<TeachingAssignment> assignments(Authentication authentication) {
        UserEntity user = users.findByUsername(authentication.getName()).orElseThrow();
        Teacher teacher = teachers.findByUserId(user.id).orElseThrow();
        return assignments.findByTeacherId(teacher.id);
    }

    @PostMapping("/attendance")
    public List<AttendanceRecord> attendance(Authentication authentication, @Valid @RequestBody AttendanceBatchRequest request) {
        return attendanceService.recordBatch(authentication.getName(), request);
    }

    @PostMapping("/assessments")
    public Assessment createAssessment(Authentication authentication, @Valid @RequestBody AssessmentRequest request) {
        return gradingService.createAssessment(authentication.getName(), request);
    }

    @PostMapping("/assessments/{id}/scores")
    public List<StudentScore> scores(Authentication authentication, @PathVariable Long id, @Valid @RequestBody ScoreEntriesRequest request) {
        return gradingService.recordScores(authentication.getName(), new ScoreBatchRequest(id, request.scores()));
    }

    @GetMapping("/assignments/{id}/assessments")
    public List<Assessment> assessments(Authentication authentication, @PathVariable Long id) {
        UserEntity user = users.findByUsername(authentication.getName()).orElseThrow();
        Teacher teacher = teachers.findByUserId(user.id).orElseThrow();
        assignments.findByIdAndTeacherId(id, teacher.id).orElseThrow(() -> et.edu.mechara.sms.exception.ApiException.forbidden("Assignment not owned"));
        return assessments.findByAssignmentId(id);
    }

    @GetMapping("/assignments/{id}/students")
    public List<StudentRosterEntry> students(Authentication authentication, @PathVariable Long id) {
        UserEntity user = users.findByUsername(authentication.getName()).orElseThrow();
        Teacher teacher = teachers.findByUserId(user.id).orElseThrow();
        TeachingAssignment assignment = assignments.findByIdAndTeacherId(id, teacher.id)
                .orElseThrow(() -> et.edu.mechara.sms.exception.ApiException.forbidden("Assignment not owned"));
        return students.findBySectionIdAndActiveTrue(assignment.sectionId).stream()
                .map(student -> new StudentRosterEntry(student.id, student.studentNumber, student.firstName,
                        student.middleName, student.lastName, student.sectionId))
                .toList();
    }
}
