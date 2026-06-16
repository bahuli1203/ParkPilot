package com.parkpilot.service;

import com.parkpilot.dto.ProfileRequest;
import com.parkpilot.dto.UserResponse;
import com.parkpilot.entity.Role;
import com.parkpilot.entity.User;
import com.parkpilot.exception.ResourceNotFoundException;
import com.parkpilot.mapper.ModelMapper;
import com.parkpilot.repository.UserRepository;
import com.parkpilot.service.impl.UserServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Spy
    private ModelMapper modelMapper;

    @InjectMocks
    private UserServiceImpl userService;

    private User sampleUser;

    @BeforeEach
    void setUp() {
        sampleUser = User.builder()
                .id(1L)
                .name("Alice Cooper")
                .email("alice@domain.com")
                .password("encoded_pass")
                .phoneNumber("1234567890")
                .role(Role.USER)
                .build();
    }

    @Test
    void getUserProfile_Success() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(sampleUser));

        UserResponse response = userService.getUserProfile(1L);

        assertNotNull(response);
        assertEquals("Alice Cooper", response.getName());
        assertEquals("alice@domain.com", response.getEmail());
        verify(userRepository, times(1)).findById(1L);
    }

    @Test
    void getUserProfile_NotFound() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            userService.getUserProfile(99L);
        });
        verify(userRepository, times(1)).findById(99L);
    }

    @Test
    void updateProfile_Success() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(sampleUser));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ProfileRequest request = new ProfileRequest();
        request.setName("Alice Updated");
        request.setEmail("alice.up@domain.com");
        request.setPhoneNumber("0987654321");
        request.setPassword(""); // no password change

        UserResponse response = userService.updateProfile(1L, request);

        assertNotNull(response);
        assertEquals("Alice Updated", response.getName());
        assertEquals("alice.up@domain.com", response.getEmail());
        verify(userRepository, times(1)).save(any(User.class));
    }
}
