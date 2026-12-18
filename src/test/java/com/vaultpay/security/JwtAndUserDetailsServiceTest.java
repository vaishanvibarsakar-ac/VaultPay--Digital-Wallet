package com.vaultpay.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import com.vaultpay.entity.Role;
import com.vaultpay.entity.User;
import com.vaultpay.entity.UserStatus;
import com.vaultpay.repository.UserRepository;

import tools.jackson.databind.ObjectMapper;

class JwtAndUserDetailsServiceTest {

    @Test
    void jwtService_generatesAndValidatesToken() {
        JwtService jwtService = new JwtService(
                "VaultPayTestSecretKeyThatIsAtLeast32BytesLong!",
                3600000L,
                new ObjectMapper());

        User user = new User();
        user.setId(42L);
        user.setEmail("alice@example.com");
        user.setRole(Role.CUSTOMER);

        String token = jwtService.generateToken(user);

        UserDetails details = org.springframework.security.core.userdetails.User.builder()
                .username("alice@example.com")
                .password("encoded")
                .roles("CUSTOMER")
                .build();

        assertEquals("alice@example.com", jwtService.extractUsername(token));
        assertEquals(42L, jwtService.extractUserId(token));
        assertTrue(jwtService.isTokenValid(token, details));
        assertFalse(jwtService.isTokenValid(token + "tampered", details));
    }

    @Test
    void customUserDetailsService_mapsRoleAndAccountStatus() {
        UserRepository userRepository = mock(UserRepository.class);
        CustomUserDetailsService service = new CustomUserDetailsService(userRepository);

        User admin = new User();
        admin.setEmail("admin@vaultpay.com");
        admin.setPassword("hashed");
        admin.setRole(Role.ADMIN);
        admin.setStatus(UserStatus.ACTIVE);

        User blocked = new User();
        blocked.setEmail("blocked@vaultpay.com");
        blocked.setPassword("hashed");
        blocked.setRole(Role.CUSTOMER);
        blocked.setStatus(UserStatus.BLOCKED);

        when(userRepository.findByEmail("admin@vaultpay.com")).thenReturn(Optional.of(admin));
        when(userRepository.findByEmail("blocked@vaultpay.com")).thenReturn(Optional.of(blocked));
        when(userRepository.findByEmail("missing@vaultpay.com")).thenReturn(Optional.empty());

        UserDetails adminDetails = service.loadUserByUsername("ADMIN@vaultpay.com");
        assertTrue(adminDetails.isEnabled());
        assertTrue(adminDetails.isAccountNonLocked());
        assertTrue(adminDetails.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")));

        UserDetails blockedDetails = service.loadUserByUsername("blocked@vaultpay.com");
        assertFalse(blockedDetails.isAccountNonLocked());
        assertFalse(blockedDetails.isEnabled());

        assertThrows(UsernameNotFoundException.class,
                () -> service.loadUserByUsername("missing@vaultpay.com"));
    }
}
