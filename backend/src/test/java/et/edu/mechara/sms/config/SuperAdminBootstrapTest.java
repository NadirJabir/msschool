package et.edu.mechara.sms.config;

import et.edu.mechara.sms.domain.Role;
import et.edu.mechara.sms.domain.UserEntity;
import et.edu.mechara.sms.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SuperAdminBootstrapTest {
    @Mock UserRepository users;
    @Mock PasswordEncoder passwordEncoder;

    @Test
    void createsSuperadminWithEncodedPassword() {
        String password = "a-long-initial-password";
        when(users.findByUsername("nadiri")).thenReturn(Optional.empty());
        when(passwordEncoder.encode(password)).thenReturn("encoded-password");

        new SuperAdminBootstrap(users, passwordEncoder, "nadiri", password)
                .run(new DefaultApplicationArguments());

        ArgumentCaptor<UserEntity> captor = ArgumentCaptor.forClass(UserEntity.class);
        verify(users).saveAndFlush(captor.capture());
        assertEquals("nadiri", captor.getValue().username);
        assertEquals("encoded-password", captor.getValue().passwordHash);
        assertEquals(Role.SUPER_ADMIN, captor.getValue().role);
    }

    @Test
    void requiresStrongPasswordWhenCreatingInitialAccount() {
        when(users.findByUsername("nadiri")).thenReturn(Optional.empty());

        assertThrows(IllegalStateException.class, () ->
                new SuperAdminBootstrap(users, passwordEncoder, "nadiri", "nadiri")
                        .run(new DefaultApplicationArguments()));

        verify(users, never()).saveAndFlush(any(UserEntity.class));
    }

    @Test
    void leavesExistingSuperadminCredentialsUnchanged() {
        when(users.findByUsername("nadiri"))
                .thenReturn(Optional.of(new UserEntity("nadiri", "existing-hash", Role.SUPER_ADMIN)));

        new SuperAdminBootstrap(users, passwordEncoder, "nadiri", "")
                .run(new DefaultApplicationArguments());

        verify(users, never()).saveAndFlush(any(UserEntity.class));
        verify(passwordEncoder, never()).encode(any());
    }
}
