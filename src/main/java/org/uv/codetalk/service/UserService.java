package org.uv.codetalk.service;


import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.uv.codetalk.dto.UserCreateDTO;
import org.uv.codetalk.entity.User;
import org.uv.codetalk.repository.UserRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    @Transactional
    public User createUser(UserCreateDTO createDTO) {
        if (userRepository.existsByUsername(createDTO.getUsername())) {
            throw new RuntimeException("Username already exists");
        }

        User user = new User();
        user.setUsername(createDTO.getUsername());
        user.setName(createDTO.getName());
        user.setBlocked(false);

        return userRepository.save(user);
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    @Transactional
    public void blockUser(Long userId) {
        User user = getUserById(userId);
        user.setBlocked(true);
        userRepository.save(user);
    }

    @Transactional
    public void unblockUser(Long userId) {
        User user = getUserById(userId);
        user.setBlocked(false);
        userRepository.save(user);
    }

    public boolean isUserBlocked(Long userId) {
        User user = getUserById(userId);
        return user.isBlocked();
    }
}