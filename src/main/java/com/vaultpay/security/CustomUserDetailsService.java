package com.vaultpay.security;

import java.util.List;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.vaultpay.entity.User;
import com.vaultpay.entity.UserStatus;
import com.vaultpay.repository.UserRepository;

import lombok.RequiredArgsConstructor;

/**
 * Loads user credentials, role, and account status for Spring Security authentication.
 */
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        String normalizedEmail = email == null ? "" : email.trim().toLowerCase();

        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + normalizedEmail));
        return new CustomUserDetails(user);

       // boolean enabled = user.getStatus() == UserStatus.ACTIVE;
       // boolean accountNonLocked = user.getStatus() != UserStatus.BLOCKED;

//        return org.springframework.security.core.userdetails.User.builder()
//                .username(user.getEmail())
//                .password(user.getPassword())
//                .authorities(List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name())))
//                .disabled(!enabled)
//                .accountLocked(!accountNonLocked)
//                .build();
    }
}
