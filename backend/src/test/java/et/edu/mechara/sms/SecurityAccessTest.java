package et.edu.mechara.sms;

import et.edu.mechara.sms.domain.Student;
import et.edu.mechara.sms.domain.Role;
import et.edu.mechara.sms.domain.Teacher;
import et.edu.mechara.sms.domain.TeachingAssignment;
import et.edu.mechara.sms.domain.UserEntity;
import et.edu.mechara.sms.repository.AssessmentRepository;
import et.edu.mechara.sms.repository.StudentRepository;
import et.edu.mechara.sms.repository.TeacherRepository;
import et.edu.mechara.sms.repository.TeachingAssignmentRepository;
import et.edu.mechara.sms.repository.UserRepository;
import et.edu.mechara.sms.service.AdminRegistrarService;
import et.edu.mechara.sms.service.AdminManagementService;
import et.edu.mechara.sms.service.BlogService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import java.util.List;
import java.util.Optional;

@SpringBootTest(properties = {
        "app.jwt.secret=local-test-only-secret-key-with-at-least-32-bytes",
        "spring.datasource.url=jdbc:h2:mem:mechara;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.flyway.enabled=false",
        "spring.jpa.hibernate.ddl-auto=none",
        "app.bootstrap.superadmin.enabled=false"
})
@AutoConfigureMockMvc(addFilters = true)
class SecurityAccessTest {
    @Autowired MockMvc mvc;
    @MockitoBean AdminRegistrarService adminRegistrarService;
    @MockitoBean AdminManagementService adminManagementService;
    @MockitoBean BlogService blogService;
    @MockitoBean UserRepository users;
    @MockitoBean TeacherRepository teachers;
    @MockitoBean TeachingAssignmentRepository assignments;
    @MockitoBean AssessmentRepository assessments;
    @MockitoBean StudentRepository students;

    @Test
    void schoolInfoIsPublic() throws Exception {
        mvc.perform(get("/api/v1/public/school-info")).andExpect(status().isOk());
    }

    @Test
    void publishedBlogListingIsPublic() throws Exception {
        when(blogService.publicPosts(any(Pageable.class), any())).thenReturn(Page.empty());
        mvc.perform(get("/api/v1/public/blog-posts")).andExpect(status().isOk());
    }

    @Test
    void blogManagementRequiresAnAdministrativeRole() throws Exception {
        mvc.perform(get("/api/v1/admin/blog-posts"))
                .andExpect(status().isUnauthorized());
        mvc.perform(get("/api/v1/admin/blog-posts").with(user("student").roles("STUDENT")))
                .andExpect(status().isForbidden());
    }

    @Test
    void registrarCanManageBlogPosts() throws Exception {
        when(blogService.adminPosts(any(Pageable.class))).thenReturn(Page.empty());
        mvc.perform(get("/api/v1/admin/blog-posts").with(user("registrar").roles("REGISTRAR")))
                .andExpect(status().isOk());
    }

    @Test
    void protectedEndpointRequiresAuthentication() throws Exception {
        mvc.perform(post("/api/v1/admin/academic-years")
                .contentType("application/json")
                .content("{\"name\":\"2026-27\",\"startDate\":\"2026-09-01\",\"endDate\":\"2027-06-30\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void protectedEndpointRejectsWrongRole() throws Exception {
        mvc.perform(post("/api/v1/admin/academic-years")
                .with(user("student").roles("STUDENT"))
                .contentType("application/json")
                .content("{\"name\":\"2026-27\",\"startDate\":\"2026-09-01\",\"endDate\":\"2027-06-30\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void protectedEndpointAllowsRegistrar() throws Exception {
        mvc.perform(post("/api/v1/admin/academic-years")
                .with(user("registrar").roles("REGISTRAR"))
                .contentType("application/json")
                .content("{\"name\":\"2026-27\",\"startDate\":\"2026-09-01\",\"endDate\":\"2027-06-30\"}"))
                .andExpect(status().isOk());
    }

    @Test
    void managementListsRequireAnAdministrativeRole() throws Exception {
        mvc.perform(get("/api/v1/admin/academic-years").with(user("student").roles("STUDENT")))
                .andExpect(status().isForbidden());
    }

    @Test
    void superAdminCanReadManagementLists() throws Exception {
        when(adminManagementService.years(any(Pageable.class))).thenReturn(Page.empty());
        mvc.perform(get("/api/v1/admin/academic-years").with(user("admin").roles("SUPER_ADMIN")))
                .andExpect(status().isOk());
    }

    @Test
    void auditLogsAreSuperAdminOnly() throws Exception {
        mvc.perform(get("/api/v1/admin/audit-logs").with(user("registrar").roles("REGISTRAR")))
                .andExpect(status().isForbidden());
    }

    @Test
    void userAccountManagementIsSuperAdminOnly() throws Exception {
        mvc.perform(get("/api/v1/admin/users").with(user("registrar").roles("REGISTRAR")))
                .andExpect(status().isForbidden());
    }

    @Test
    void teacherCanLoadStudentsOnlyForTheirOwnAssignment() throws Exception {
        UserEntity user = new UserEntity("teacher", "unused", Role.TEACHER);
        user.id = 7L;
        Teacher teacher = new Teacher();
        teacher.id = 3L;
        TeachingAssignment assignment = new TeachingAssignment();
        assignment.id = 5L;
        assignment.teacherId = teacher.id;
        assignment.sectionId = 9L;
        Student student = new Student();
        student.id = 11L;
        student.firstName = "Abebe";
        student.lastName = "Tadesse";

        when(users.findByUsername("teacher")).thenReturn(Optional.of(user));
        when(teachers.findByUserId(user.id)).thenReturn(Optional.of(teacher));
        when(assignments.findByIdAndTeacherId(assignment.id, teacher.id)).thenReturn(Optional.of(assignment));
        when(students.findBySectionIdAndActiveTrue(assignment.sectionId)).thenReturn(List.of(student));

        mvc.perform(get("/api/v1/teacher/assignments/5/students").with(user("teacher").roles("TEACHER")))
                .andExpect(status().isOk())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$[0].id").value(11))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$[0].firstName").value("Abebe"));

        when(assignments.findByIdAndTeacherId(assignment.id, teacher.id)).thenReturn(Optional.empty());
        mvc.perform(get("/api/v1/teacher/assignments/5/students").with(user("teacher").roles("TEACHER")))
                .andExpect(status().isForbidden());
    }

    @Test
    void currentUserEndpointRequiresAuthentication() throws Exception {
        mvc.perform(get("/api/v1/auth/me")).andExpect(status().isUnauthorized());
    }
}
