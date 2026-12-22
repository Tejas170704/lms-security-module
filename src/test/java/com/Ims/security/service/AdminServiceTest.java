
package com.Ims.security.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.Ims.security.entity.User;
import com.Ims.security.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class AdminServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private AdminService adminService;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setName("Lock Test");
        user.setEmail("locktest@example.com");
        user.setFailedLoginAttempts(5);
        user.setAccountLocked(true);
        user.setLockTime(LocalDateTime.now());
    }

    @Test
    void shouldUnlockUserAccountSuccessfully() {

        when(userRepository.findById(3L))
                .thenReturn(Optional.of(user));

        String result = adminService.unlockUser(3L);

        assertEquals("User account unlocked successfully", result);
        assertFalse(user.isAccountLocked());
        assertEquals(0, user.getFailedLoginAttempts());
        assertNull(user.getLockTime());

        verify(userRepository).save(user);
    }

    @Test
    void shouldThrowExceptionWhenUserDoesNotExist() {

        when(userRepository.findById(999L))
                .thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> adminService.unlockUser(999L)
        );

        assertEquals("User not found", exception.getMessage());

        verify(userRepository, never()).save(any());
    }
}
