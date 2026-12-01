package com.kuleshov.userservice.service;

import com.kuleshov.userservice.dto.UserCreateRequest;
import com.kuleshov.userservice.dto.UserResponse;
import com.kuleshov.userservice.entity.User;
import com.kuleshov.userservice.exception.UserAlreadyExistsException;
import com.kuleshov.userservice.exception.UserNotFoundException;
import com.kuleshov.userservice.mapper.UserMapper;
import com.kuleshov.userservice.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;


    @Mock
    private PasswordEncoder passwordEncoder;

    @Spy
    private UserMapper userMapper = Mappers.getMapper(UserMapper.class);

    @InjectMocks
    private UserService userService;

    @Test
    void createUser_Success() {
        UserCreateRequest request = new UserCreateRequest("test@test.com", "password123", "John", "Doe");

        when(userRepository.existsByEmail(request.email())).thenReturn(false);
        lenient().when(passwordEncoder.encode(anyString())).thenReturn("$2a$10$fakehash");

        User savedUser = User.builder()
                .id(1L)
                .email(request.email())
                .firstName(request.firstName())
                .lastName(request.lastName())
                .build();
        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        UserResponse response = userService.createUser(request);

        assertNotNull(response);
        assertEquals(1L, response.id());
        assertEquals("test@test.com", response.email());
        assertEquals("John", response.firstName());
        assertEquals("Doe", response.lastName());

        verify(userRepository, times(1)).existsByEmail(request.email());
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void createUser_EmailAlreadyExists_ThrowsException() {
        UserCreateRequest request = new UserCreateRequest("exists@test.com", "password123", "John", "Doe");

        when(userRepository.existsByEmail(request.email())).thenReturn(true);

        UserAlreadyExistsException exception = assertThrows(
                UserAlreadyExistsException.class,
                () -> userService.createUser(request)
        );

        assertEquals("User with email exists@test.com already exists", exception.getMessage());

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void getUserById_Success() {
        User testUser = User.builder()
                .id(1L)
                .email("test@test.com")
                .firstName("Dan")
                .lastName("Key")
                .build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

        UserResponse response = userService.getUserById(1L);

        assertNotNull(response);
        assertEquals(1L, response.id());
        assertEquals("test@test.com", response.email());
        assertEquals("Dan", response.firstName());
        assertEquals("Key", response.lastName());

        verify(userRepository, times(1)).findById(1L);
    }

    @Test
    void getUserById_NotFound() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        UserNotFoundException exception = assertThrows(
                UserNotFoundException.class,
                () -> userService.getUserById(99L)
        );

        assertEquals("User with ID 99 not found", exception.getMessage());

        verify(userRepository, times(1)).findById(99L);
    }

    @Test
    void getAllUsers_ShouldReturnPageOfUsers() {
        Pageable pageable = PageRequest.of(0, 20);

        User user = User.builder()
                .id(1L)
                .email("ann@test.com")
                .firstName("Ann")
                .lastName("Lee")
                .build();

        when(userRepository.findAll(
                ArgumentMatchers.<Specification<User>>any(),
                eq(pageable)
        )).thenReturn(new PageImpl<>(List.of(user), pageable, 1));

        Page<UserResponse> result = userService.getAllUsers("Ann", null, pageable);

        assertEquals(1, result.getTotalElements());
        assertEquals(1, result.getContent().size());
        assertEquals("ann@test.com", result.getContent().get(0).email());
        assertEquals("Ann", result.getContent().get(0).firstName());

        verify(userRepository, times(1)).findAll(
                ArgumentMatchers.<Specification<User>>any(),
                eq(pageable)
        );
    }

    @Test
    void getAllUsers_WhenNoUsers_ShouldReturnEmptyPage() {
        Pageable pageable = PageRequest.of(0, 20);

        when(userRepository.findAll(
                ArgumentMatchers.<Specification<User>>any(),
                eq(pageable)
        )).thenReturn(Page.empty(pageable));

        Page<UserResponse> result = userService.getAllUsers(null, null, pageable);

        assertTrue(result.isEmpty());
        assertEquals(0, result.getTotalElements());
    }
}