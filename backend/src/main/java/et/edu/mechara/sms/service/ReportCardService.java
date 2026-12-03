package et.edu.mechara.sms.service;

import et.edu.mechara.sms.domain.*;
import et.edu.mechara.sms.dto.ApiDtos.*;
import et.edu.mechara.sms.exception.ApiException;
import et.edu.mechara.sms.repository.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@Service
public class ReportCardService {
    private final UserRepository users;
    private final StudentRepository students;
    private final ParentStudentRepository parentStudents;
    private final StudentScoreRepository scores;
    private final AssessmentRepository assessments;
    private final TeachingAssignmentRepository assignments;
    private final SubjectRepository subjects;
    private final AttendanceRecordRepository attendance;

    public ReportCardService(UserRepository users, StudentRepository students, ParentStudentRepository parentStudents,
                             StudentScoreRepository scores, AssessmentRepository assessments,
                             TeachingAssignmentRepository assignments, SubjectRepository subjects,
                             AttendanceRecordRepository attendance) {
        this.users = users; this.students = students; this.parentStudents = parentStudents; this.scores = scores;
        this.assessments = assessments; this.assignments = assignments; this.subjects = subjects; this.attendance = attendance;
    }

    @Transactional(readOnly = true)
    public ReportCard report(String username, Collection<? extends GrantedAuthority> authorities, Long studentId) {
        UserEntity user = users.findByUsername(username).orElseThrow(() -> ApiException.notFound("User not found"));
        Student student = students.findById(studentId).orElseThrow(() -> ApiException.notFound("Student not found"));
        Set<String> roles = authorities.stream().map(GrantedAuthority::getAuthority).collect(java.util.stream.Collectors.toSet());
        if (roles.contains("ROLE_STUDENT")) {
            Student own = students.findByUserId(user.id).orElseThrow(() -> ApiException.forbidden("Student profile not found"));
            if (!own.id.equals(student.id)) throw ApiException.forbidden("Students may only view their own report");
        } else if (roles.contains("ROLE_PARENT")) {
            if (!parentStudents.existsByParentUserIdAndStudentId(user.id, student.id))
                throw ApiException.forbidden("Student is not linked to this parent account");
        } else if (!roles.contains("ROLE_REGISTRAR") && !roles.contains("ROLE_SUPER_ADMIN")) {
            throw ApiException.forbidden("Access denied");
        }

        Map<Long, SubjectAccumulator> subjectTotals = new HashMap<>();
        Map<Integer, Map<Long, SubjectAccumulator>> termTotals = new HashMap<>();
        for (StudentScore score : scores.findByStudentId(student.id)) {
            Assessment assessment = assessments.findById(score.assessmentId)
                    .orElseThrow(() -> ApiException.notFound("Assessment not found"));
            TeachingAssignment assignment = assignments.findById(assessment.assignmentId)
                    .orElseThrow(() -> ApiException.notFound("Teaching assignment not found"));
            Subject subject = subjects.findById(assignment.subjectId)
                    .orElseThrow(() -> ApiException.notFound("Subject not found"));
            BigDecimal percent = score.rawScore.multiply(BigDecimal.valueOf(100))
                    .divide(assessment.maxRawScore, 6, RoundingMode.HALF_UP);
            subjectTotals.computeIfAbsent(subject.id, ignored -> new SubjectAccumulator(subject))
                    .add(percent, assessment.weight);
            termTotals.computeIfAbsent((int) assessment.term, ignored -> new HashMap<>())
                    .computeIfAbsent(subject.id, ignored -> new SubjectAccumulator(subject))
                    .add(percent, assessment.weight);
        }
        List<SubjectResult> subjectResults = subjectTotals.values().stream()
                .map(item -> new SubjectResult(item.subject.id, item.subject.name, item.average()))
                .sorted(Comparator.comparing(SubjectResult::subject)).toList();
        Map<Integer, BigDecimal> termAverages = new TreeMap<>();
        termTotals.forEach((term, perSubject) -> termAverages.put(term, averageSubjects(perSubject.values())));
        EnumMap<AttendanceStatus, Long> counts = new EnumMap<>(AttendanceStatus.class);
        for (AttendanceStatus status : AttendanceStatus.values()) counts.put(status, 0L);
        attendance.findByStudentId(student.id).forEach(record -> counts.merge(record.status, 1L, Long::sum));
        return new ReportCard(student.id, student.firstName + " " + student.lastName,
                subjectResults, termAverages, counts);
    }

    @Transactional(readOnly = true)
    public List<Student> children(String username) {
        UserEntity user = users.findByUsername(username).orElseThrow(() -> ApiException.notFound("User not found"));
        List<ParentStudent> links = parentStudents.findByParentUserId(user.id);
        return links.stream().map(link -> students.findById(link.studentId)
                .orElseThrow(() -> ApiException.notFound("Linked student not found"))).toList();
    }

    @Transactional(readOnly = true)
    public Student ownStudent(String username) {
        UserEntity user = users.findByUsername(username).orElseThrow(() -> ApiException.notFound("User not found"));
        return students.findByUserId(user.id).orElseThrow(() -> ApiException.notFound("Student profile not found"));
    }

    private BigDecimal averageSubjects(Collection<SubjectAccumulator> values) {
        if (values.isEmpty()) return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        BigDecimal sum = values.stream().map(SubjectAccumulator::average).reduce(BigDecimal.ZERO, BigDecimal::add);
        return sum.divide(BigDecimal.valueOf(values.size()), 2, RoundingMode.HALF_UP);
    }

    private static class SubjectAccumulator {
        private final Subject subject;
        private BigDecimal weightedScore = BigDecimal.ZERO;
        private BigDecimal totalWeight = BigDecimal.ZERO;
        private SubjectAccumulator(Subject subject) { this.subject = subject; }
        private void add(BigDecimal percent, BigDecimal weight) {
            weightedScore = weightedScore.add(percent.multiply(weight));
            totalWeight = totalWeight.add(weight);
        }
        private BigDecimal average() {
            return weightedScore.divide(totalWeight, 2, RoundingMode.HALF_UP);
        }
    }
}
