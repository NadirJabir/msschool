package et.edu.mechara.sms.domain;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "students")
public class Student {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @Column(name = "user_id", nullable = false, unique = true)
    public Long userId;
    @Column(name = "student_number", nullable = false, unique = true, length = 40)
    public String studentNumber;
    @Column(name = "first_name", nullable = false, length = 100)
    public String firstName;
    @Column(name = "middle_name", length = 100)
    public String middleName;
    @Column(name = "last_name", nullable = false, length = 100)
    public String lastName;
    @Column(name = "date_of_birth")
    public LocalDate dateOfBirth;
    @Column(length = 20)
    public String gender;
    @Column(name = "section_id", nullable = false)
    public Long sectionId;
    @Column(name = "enrolled_on", nullable = false)
    public LocalDate enrolledOn;
    @Column(nullable = false)
    public boolean active = true;
    public Student() {}
}
