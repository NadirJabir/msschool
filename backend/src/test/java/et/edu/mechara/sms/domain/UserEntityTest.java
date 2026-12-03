package et.edu.mechara.sms.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class UserEntityTest {
    @Test
    void formatsUserNumberAsFourDigits() {
        UserEntity user = new UserEntity("student", "hash", Role.STUDENT);
        user.id = 7L;

        assertEquals("0007", user.formattedUserNumber());
    }
}
