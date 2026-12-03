package et.edu.mechara.sms.service;

import et.edu.mechara.sms.domain.*;
import et.edu.mechara.sms.dto.ApiDtos.*;
import et.edu.mechara.sms.exception.ApiException;
import et.edu.mechara.sms.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@Service
public class AttendanceService {
    private final UserRepository users;
    private final TeacherRepository teachers;
    private final TeachingAssignmentRepository assignments;
    private final StudentRepository students;
    private final AttendanceRecordRepository attendance;
    private final AuditService audit;

    public AttendanceService(UserRepository users, TeacherRepository teachers, TeachingAssignmentRepository assignments,
                             StudentRepository students, AttendanceRecordRepository attendance, AuditService audit) {
        this.users = users; this.teachers = teachers; this.assignments = assignments;
        this.students = students; this.attendance = attendance; this.audit = audit;
    }

    @Transactional
    public List<AttendanceRecord> recordBatch(String username, AttendanceBatchRequest request) {
        UserEntity user = users.findByUsername(username).orElseThrow(() -> ApiException.notFound("User not found"));
        Teacher teacher = teachers.findByUserId(user.id).orElseThrow(() -> ApiException.forbidden("Teacher profile not found"));
        if (!assignments.existsByTeacherIdAndSectionId(teacher.id, request.sectionId()))
            throw ApiException.forbidden("Teacher is not assigned to this section");
        Set<Long> studentIds = new HashSet<>();
        for (AttendanceEntry entry : request.records()) {
            if (!studentIds.add(entry.studentId())) throw ApiException.badRequest("Duplicate student in attendance batch");
            Student student = students.findById(entry.studentId()).orElseThrow(() -> ApiException.notFound("Student not found"));
            if (!student.sectionId.equals(request.sectionId())) throw ApiException.badRequest("Student does not belong to the attendance section");
        }
        List<AttendanceRecord> saved = new ArrayList<>();
        for (AttendanceEntry entry : request.records()) {
            AttendanceRecord record = attendance.findByStudentIdAndAttendanceDate(entry.studentId(), request.attendanceDate())
                    .orElseGet(AttendanceRecord::new);
            record.studentId = entry.studentId(); record.sectionId = request.sectionId();
            record.attendanceDate = request.attendanceDate(); record.status = entry.status();
            record.recordedBy = user.id; record.note = entry.note();
            saved.add(attendance.save(record));
        }
        audit.record("ATTENDANCE_BATCH_RECORDED", "Section", request.sectionId(),
                Map.of("date", request.attendanceDate().toString(), "count", saved.size()));
        return saved;
    }
}
