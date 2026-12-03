package et.edu.mechara.sms.service;

import et.edu.mechara.sms.domain.*;
import et.edu.mechara.sms.dto.ApiDtos.*;
import et.edu.mechara.sms.exception.ApiException;
import et.edu.mechara.sms.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.*;

@Service
public class GradingService {
    private final UserRepository users;
    private final TeacherRepository teachers;
    private final TeachingAssignmentRepository assignments;
    private final AssessmentRepository assessments;
    private final StudentRepository students;
    private final StudentScoreRepository scores;
    private final AuditService audit;

    public GradingService(UserRepository users, TeacherRepository teachers, TeachingAssignmentRepository assignments,
                          AssessmentRepository assessments, StudentRepository students, StudentScoreRepository scores,
                          AuditService audit) {
        this.users = users; this.teachers = teachers; this.assignments = assignments; this.assessments = assessments;
        this.students = students; this.scores = scores; this.audit = audit;
    }

    @Transactional
    public Assessment createAssessment(String username, AssessmentRequest request) {
        Teacher teacher = teacher(username);
        TeachingAssignment assignment = assignments.findByIdAndTeacherId(request.assignmentId(), teacher.id)
                .orElseThrow(() -> ApiException.forbidden("Teacher does not own this teaching assignment"));
        if (request.weight().signum() <= 0 || request.maxRawScore().signum() <= 0)
            throw ApiException.badRequest("Assessment weight and maximum score must be positive");
        Assessment assessment = new Assessment();
        assessment.assignmentId = assignment.id; assessment.title = request.title(); assessment.term = request.term();
        assessment.weight = request.weight(); assessment.maxRawScore = request.maxRawScore();
        Assessment saved = assessments.save(assessment);
        audit.record("ASSESSMENT_CREATED", "Assessment", saved.id, Map.of("assignmentId", assignment.id.toString()));
        return saved;
    }

    @Transactional
    public List<StudentScore> recordScores(String username, ScoreBatchRequest request) {
        UserEntity user = users.findByUsername(username).orElseThrow(() -> ApiException.notFound("User not found"));
        Teacher teacher = teachers.findByUserId(user.id).orElseThrow(() -> ApiException.forbidden("Teacher profile not found"));
        Assessment assessment = assessments.findById(request.assessmentId()).orElseThrow(() -> ApiException.notFound("Assessment not found"));
        if (assessment.locked) throw ApiException.conflict("Assessment is locked");
        TeachingAssignment assignment = assignments.findByIdAndTeacherId(assessment.assignmentId, teacher.id)
                .orElseThrow(() -> ApiException.forbidden("Teacher does not own this assessment"));
        Set<Long> studentIds = new HashSet<>();
        for (ScoreEntry entry : request.scores()) {
            if (!studentIds.add(entry.studentId())) throw ApiException.badRequest("Duplicate student in score batch");
            Student student = students.findById(entry.studentId()).orElseThrow(() -> ApiException.notFound("Student not found"));
            if (!student.sectionId.equals(assignment.sectionId)) throw ApiException.badRequest("Student is not in the assigned section");
            validateScore(entry.rawScore(), assessment.maxRawScore);
        }
        List<StudentScore> saved = new ArrayList<>();
        for (ScoreEntry entry : request.scores()) {
            StudentScore score = scores.findByAssessmentIdAndStudentId(assessment.id, entry.studentId())
                    .orElseGet(StudentScore::new);
            score.assessmentId = assessment.id; score.studentId = entry.studentId();
            score.rawScore = entry.rawScore(); score.remarks = entry.remarks(); score.enteredBy = user.id;
            saved.add(scores.save(score));
        }
        audit.record("STUDENT_SCORES_RECORDED", "Assessment", assessment.id, Map.of("count", saved.size()));
        return saved;
    }

    public static void validateScore(BigDecimal score, BigDecimal maximum) {
        if (score == null || maximum == null || score.signum() < 0 || score.compareTo(maximum) > 0) {
            throw ApiException.badRequest("Score must be between zero and the assessment maximum");
        }
    }

    private Teacher teacher(String username) {
        UserEntity user = users.findByUsername(username).orElseThrow(() -> ApiException.notFound("User not found"));
        return teachers.findByUserId(user.id).orElseThrow(() -> ApiException.forbidden("Teacher profile not found"));
    }
}
