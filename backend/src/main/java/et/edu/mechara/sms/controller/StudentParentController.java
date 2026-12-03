package et.edu.mechara.sms.controller;

import et.edu.mechara.sms.domain.Student;
import et.edu.mechara.sms.dto.ApiDtos.ReportCard;
import et.edu.mechara.sms.service.ReportCardService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/students")
@PreAuthorize("hasAnyRole('STUDENT','PARENT','REGISTRAR','SUPER_ADMIN')")
public class StudentParentController {
    private final ReportCardService reports;

    public StudentParentController(ReportCardService reports) { this.reports = reports; }

    @GetMapping("/{studentId}/report-card")
    public ReportCard report(@PathVariable Long studentId, Authentication authentication) {
        return reports.report(authentication.getName(), authentication.getAuthorities(), studentId);
    }

    @GetMapping("/me/report-card")
    @PreAuthorize("hasRole('STUDENT')")
    public ReportCard ownReport(Authentication authentication) {
        Student student = reportsStudent(authentication);
        return reports.report(authentication.getName(), authentication.getAuthorities(), student.id);
    }

    @GetMapping("/me/children")
    @PreAuthorize("hasRole('PARENT')")
    public List<Student> children(Authentication authentication) {
        return reports.children(authentication.getName());
    }

    private Student reportsStudent(Authentication authentication) {
        return reports.ownStudent(authentication.getName());
    }
}
