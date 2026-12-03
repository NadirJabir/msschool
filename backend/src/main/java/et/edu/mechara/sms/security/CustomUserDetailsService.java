package et.edu.mechara.sms.security;

import et.edu.mechara.sms.domain.UserEntity;
import et.edu.mechara.sms.repository.UserRepository;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {
    private final UserRepository users;

    public CustomUserDetailsService(UserRepository users) {
        this.users = users;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        UserEntity user = users.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        return User.withUsername(user.username)
                .password(user.passwordHash)
                .roles(user.role.name())
                .disabled(!user.enabled)
                .build();
    }
}
