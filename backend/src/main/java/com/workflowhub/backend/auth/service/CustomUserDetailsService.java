package com.workflowhub.backend.auth.service;

import com.workflowhub.backend.user.entity.User;
import com.workflowhub.backend.user.entity.UserStatus;
import com.workflowhub.backend.user.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService(
            UserRepository userRepository
    ) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email)
            throws UsernameNotFoundException {

        User user = userRepository
                .findByEmail(email.toLowerCase().trim())
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "Invalid email or password"
                        )
                );

        return org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(user.getPasswordHash())
                .authorities(
                        user.getPlatformRole().name()
                )
                .disabled(
                        user.getStatus() == UserStatus.DEACTIVATED
                )
                .accountLocked(
                        user.getStatus() == UserStatus.SUSPENDED
                )
                .build();
    }
}