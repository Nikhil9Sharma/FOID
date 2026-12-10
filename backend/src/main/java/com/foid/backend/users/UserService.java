package com.foid.backend.users;

import com.foid.backend.shared.error.ResourceNotFoundException;
import com.foid.backend.users.dto.UpdateUserRequest;
import com.foid.backend.users.dto.UserResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    public UserService(UserRepository userRepository, UserMapper userMapper) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
    }

    public UserResponse getByEmail(String email) {
        return userMapper.toResponse(findUserByEmail(email));
    }

    public UserResponse getById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        return userMapper.toResponse(user);
    }

    public Page<UserResponse> getAll(Pageable pageable) {
        return userRepository.findAll(pageable).map(userMapper::toResponse);
    }

    @Transactional
    public UserResponse updateByEmail(String email, UpdateUserRequest request) {
        User user = findUserByEmail(email);

        if (request.name() != null) {
            user.setName(request.name().trim());
        }

        return userMapper.toResponse(userRepository.save(user));
    }

    private User findUserByEmail(String email) {
        String normalized = email.trim().toLowerCase(Locale.ROOT);
        return userRepository.findByEmail(normalized)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + normalized));
    }
}