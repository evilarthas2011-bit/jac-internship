package com.kuleshov.userservice.service;

import com.kuleshov.userservice.dto.UserCreateRequest;
import com.kuleshov.userservice.dto.UserResponse;
import com.kuleshov.userservice.entity.User;
import com.kuleshov.userservice.exception.UserAlreadyExistsException;
import com.kuleshov.userservice.exception.UserNotFoundException;
import com.kuleshov.userservice.mapper.UserMapper;
import com.kuleshov.userservice.repository.UserRepository;
import com.kuleshov.userservice.specification.UserSpecification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    @CachePut(value = "users", key = "#result.id")
    public UserResponse createUser(UserCreateRequest request) {
        log.info("Attempting to create user with email: {}", request.email());

        if (userRepository.existsByEmail(request.email())) {
            log.warn("User creation failed. Email already exists: {}", request.email());
            throw new UserAlreadyExistsException("User with email " + request.email() + " already exists");
        }

        User user = userMapper.toEntity(request);
        user.setPassword(passwordEncoder.encode(request.password()));

        User savedUser = userRepository.save(user);
        log.info("User successfully created with ID: {}", savedUser.getId());

        return userMapper.toResponse(savedUser);
    }

    @Transactional(readOnly = true)
    public Page<UserResponse> getAllUsers(String firstName, String lastName, Pageable pageable) {
        log.info("Fetching users with filters: firstName={}, lastName={}", firstName, lastName);

        Specification<User> spec = Specification.where(UserSpecification.hasFirstName(firstName))
                .and(UserSpecification.hasLastName(lastName))
                .and(UserSpecification.isActive(true));

        return userRepository.findAll(spec, pageable)
                .map(userMapper::toResponse);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "users", key = "#id")
    public UserResponse getUserById(Long id) {
        log.info("Fetching user by ID: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User with ID " + id + " not found"));

        return userMapper.toResponse(user);
    }

    @Transactional
    @CachePut(value = "users", key = "#id")
    public UserResponse updateUser(Long id, UserCreateRequest request) {
        log.info("Attempting to update user with ID: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User with ID " + id + " not found"));

        if (!user.getEmail().equals(request.email()) && userRepository.existsByEmail(request.email())) {
            throw new UserAlreadyExistsException("User with email " + request.email() + " already exists");
        }

        userMapper.updateEntityFromRequest(request, user);
        user.setPassword(passwordEncoder.encode(request.password()));

        User updatedUser = userRepository.save(user);
        log.info("User with ID {} successfully updated", id);

        return userMapper.toResponse(updatedUser);
    }

    @Transactional
    @CacheEvict(value = "users", key = "#id")
    public void deleteUser(Long id) {
        log.info("Attempting to delete user with ID: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User with ID " + id + " not found"));

        userRepository.delete(user);
        log.info("User with ID {} successfully deleted", id);
    }

    @Transactional
    @CachePut(value = "users", key = "#id")
    public UserResponse activateUser(Long id) {
        log.info("Attempting to activate user with ID: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User with ID " + id + " not found"));

        user.setActive(true);
        User activatedUser = userRepository.save(user);
        log.info("User with ID {} successfully activated", id);

        return userMapper.toResponse(activatedUser);
    }

    @Transactional
    @CachePut(value = "users", key = "#id")
    public UserResponse deactivateUser(Long id) {
        log.info("Attempting to deactivate user with ID: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User with ID " + id + " not found"));

        user.setActive(false);
        User deactivatedUser = userRepository.save(user);
        log.info("User with ID {} successfully deactivated", id);

        return userMapper.toResponse(deactivatedUser);
    }
}