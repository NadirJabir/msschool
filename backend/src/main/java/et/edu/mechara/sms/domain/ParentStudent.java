package et.edu.mechara.sms.domain;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.Instant;

@Entity
@Table(name = "parent_students")
@IdClass(ParentStudent.Key.class)
public class ParentStudent {
    @Id @Column(name = "parent_user_id")
    public Long parentUserId;
    @Id @Column(name = "student_id")
    public Long studentId;
    @Column(length = 40)
    public String relationship;
    @Column(name = "created_at", insertable = false, updatable = false)
    public Instant createdAt;
    public ParentStudent() {}

    public static class Key implements Serializable {
        public Long parentUserId;
        public Long studentId;
        public Key() {}
        public Key(Long parentUserId, Long studentId) { this.parentUserId = parentUserId; this.studentId = studentId; }
        @Override public boolean equals(Object other) {
            return other instanceof Key key && parentUserId.equals(key.parentUserId) && studentId.equals(key.studentId);
        }
        @Override public int hashCode() { return parentUserId.hashCode() * 31 + studentId.hashCode(); }
    }
}
