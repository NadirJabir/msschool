package et.edu.mechara.sms.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "teachers")
public class Teacher {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @Column(name = "user_id", nullable = false, unique = true)
    public Long userId;
    @Column(name = "employee_number", nullable = false, unique = true, length = 40)
    public String employeeNumber;
    @Column(name = "first_name", nullable = false, length = 100)
    public String firstName;
    @Column(name = "last_name", nullable = false, length = 100)
    public String lastName;
    @Column(nullable = false)
    public boolean active = true;
    public Teacher() {}
}
