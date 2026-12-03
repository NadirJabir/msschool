package et.edu.mechara.sms.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "subjects")
public class Subject {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @Column(nullable = false, unique = true, length = 30)
    public String code;
    @Column(nullable = false, length = 100)
    public String name;
    @Column(nullable = false)
    public short grade;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 30)
    public SchoolStream stream;
    @Column(nullable = false)
    public boolean active = true;
    public Subject() {}
}
