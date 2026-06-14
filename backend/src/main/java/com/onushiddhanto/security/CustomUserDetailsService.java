package com.onushiddhanto.security;

import com.onushiddhanto.entity.User;
import com.onushiddhanto.repository.UserRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

/**
 * Loads a {@link User} by email and adapts it to Spring Security's
 * {@link UserDetails}.
 *
 * <p>Account lock state is computed dynamically: if {@code accountLockedUntil}
 * is in the past the account auto-unlocks without a DB write — the write only
 * happens on the next successful login (reset) or fifth failure (lock).</p>
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + email));

        boolean locked = user.getAccountLockedUntil() != null
                && user.getAccountLockedUntil().isAfter(Instant.now());

        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getEmail())
                .password(user.getPasswordHash())
                .authorities(List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name())))
                .disabled(!user.isEnabled())
                .accountLocked(locked)
                .build();
    }
}
