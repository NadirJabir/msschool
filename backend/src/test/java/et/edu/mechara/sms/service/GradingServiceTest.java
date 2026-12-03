package et.edu.mechara.sms.service;

import et.edu.mechara.sms.domain.*;
import et.edu.mechara.sms.dto.ApiDtos.ScoreBatchRequest;
import et.edu.mechara.sms.dto.ApiDtos.ScoreEntry;
import et.edu.mechara.sms.exception.ApiException;
import et.edu.mechara.sms.repository.*;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GradingServiceTest {
    @Test
    void rejectsNegativeAndAboveMaximumScores() {
        assertThrows(ApiException.class, () -> GradingService.validateScore(new BigDecimal("-0.01"), BigDecimal.TEN));
        assertThrows(ApiException.class, () -> GradingService.validateScore(new BigDecimal("10.01"), BigDecimal.TEN));
        assertDoesNotThrow(() -> GradingService.validateScore(BigDecimal.ZERO, BigDecimal.TEN));
        assertDoesNotThrow(() -> GradingService.validateScore(BigDecimal.TEN, BigDecimal.TEN));
    }

    @Test
    void refusesToChangeLockedAssessment() {
        UserRepository users = mock(UserRepository.class);
        TeacherRepository teachers = mock(TeacherRepository.class);
        TeachingAssignmentRepository assignments = mock(TeachingAssignmentRepository.class);
        AssessmentRepository assessments = mock(AssessmentRepository.class);
        StudentRepository students = mock(StudentRepository.class);
        StudentScoreRepository scores = mock(StudentScoreRepository.class);
        AuditService audit = mock(AuditService.class);
        Long userId = 1L;
        Long teacherId = 2L;
        Long assessmentId = 3L;
        UserEntity user = new UserEntity("teacher", "hash", Role.TEACHER);
        user.id = userId;
        Teacher teacher = new Teacher();
        teacher.id = teacherId;
        Assessment assessment = new Assessment();
        assessment.id = assessmentId;
        assessment.locked = true;
        when(users.findByUsername("teacher")).thenReturn(Optional.of(user));
        when(teachers.findByUserId(userId)).thenReturn(Optional.of(teacher));
        when(assessments.findById(assessmentId)).thenReturn(Optional.of(assessment));
        GradingService service = new GradingService(users, teachers, assignments, assessments, students, scores, audit);

        assertThrows(ApiException.class, () -> service.recordScores("teacher",
                new ScoreBatchRequest(assessmentId, List.of(new ScoreEntry(4L, BigDecimal.ONE, null)))));
        verifyNoInteractions(scores);
    }
}
