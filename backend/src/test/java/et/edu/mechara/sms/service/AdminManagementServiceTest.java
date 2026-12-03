package et.edu.mechara.sms.service;

import et.edu.mechara.sms.domain.Assessment;
import et.edu.mechara.sms.domain.StudentScore;
import et.edu.mechara.sms.dto.ApiDtos.ManageScoreRequest;
import et.edu.mechara.sms.dto.ApiDtos.CreateRegistrarRequest;
import et.edu.mechara.sms.dto.ApiDtos.UpdateAssessmentRequest;
import et.edu.mechara.sms.exception.ApiException;
import et.edu.mechara.sms.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminManagementServiceTest {
    @Mock AcademicYearRepository years;
    @Mock SectionRepository sections;
    @Mock StudentRepository students;
    @Mock ParentStudentRepository parentLinks;
    @Mock TeacherRepository teachers;
    @Mock SubjectRepository subjects;
    @Mock TeachingAssignmentRepository assignments;
    @Mock AssessmentRepository assessments;
    @Mock AttendanceRecordRepository attendance;
    @Mock UserRepository users;
    @Mock NoticeRepository notices;
    @Mock AuditLogRepository auditLogs;
    @Mock StudentScoreRepository scores;
    @Mock PasswordEncoder passwordEncoder;
    @Mock AuditService audit;
    AdminManagementService service;

    @BeforeEach
    void setUp() {
        service = new AdminManagementService(years, sections, students, parentLinks, teachers, subjects,
                assignments, assessments, attendance, users, notices, auditLogs, scores, passwordEncoder, audit);
    }

    @Test
    void assessmentMaximumCannotBeReducedBelowExistingScores() {
        Long assessmentId = 1L;
        Assessment assessment = new Assessment();
        assessment.id = assessmentId;
        StudentScore score = new StudentScore();
        score.rawScore = new BigDecimal("90");
        when(assessments.findById(assessmentId)).thenReturn(Optional.of(assessment));
        when(scores.findByAssessmentId(assessmentId)).thenReturn(List.of(score));

        assertThrows(ApiException.class, () -> service.updateAssessment(assessmentId,
                new UpdateAssessmentRequest("Exam", (short) 1, new BigDecimal("10"),
                        new BigDecimal("80"), false)));
        verify(assessments, never()).save(assessment);
    }

    @Test
    void lockedAssessmentRejectsAdministrativeScoreCreation() {
        Long assessmentId = 2L;
        Assessment assessment = new Assessment();
        assessment.id = assessmentId;
        assessment.locked = true;
        when(assessments.findById(assessmentId)).thenReturn(Optional.of(assessment));

        assertThrows(ApiException.class, () -> service.createScore(new ManageScoreRequest(
                assessmentId, 3L, BigDecimal.ONE, null)));
        verify(scores, never()).save(org.mockito.ArgumentMatchers.any(StudentScore.class));
    }

    @Test
    void assessmentWithScoresCannotBeDeleted() {
        Long assessmentId = 4L;
        Assessment assessment = new Assessment();
        assessment.id = assessmentId;
        when(assessments.findById(assessmentId)).thenReturn(Optional.of(assessment));
        when(scores.existsByAssessmentId(assessmentId)).thenReturn(true);

        assertThrows(ApiException.class, () -> service.deleteAssessment(assessmentId));
        verify(assessments, never()).delete(assessment);
    }

    @Test
    void registrarCreationStopsAtFourDigitAccountIdLimit() {
        when(users.count()).thenReturn(9999L);

        assertThrows(ApiException.class, () -> service.createRegistrar(
                new CreateRegistrarRequest("registrar", "long-secure-password")));
        verify(users, never()).saveAndFlush(org.mockito.ArgumentMatchers.any());
    }
}
