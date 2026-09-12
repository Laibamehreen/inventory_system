package org.inventory.service;

import lombok.RequiredArgsConstructor;
import org.inventory.dto.request.CreateUserRequest;
import org.inventory.dto.request.UserStatusRequest;
import org.inventory.dto.response.UserResponse;
import org.inventory.entity.Role;
import org.inventory.entity.User;
import org.inventory.exception.BadRequestException;
import org.inventory.exception.ResourceNotFoundException;
import org.inventory.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final String uploadDir = "uploads/users/";

    @Transactional
    public UserResponse createSalesUser(CreateUserRequest req, MultipartFile image) {
        if (userRepository.findByUsername(req.getUsername()).isPresent()) {
            throw new BadRequestException("Username already exists: " + req.getUsername());
        }

        String imageUrl = null;
        if (image != null && !image.isEmpty()) {
            imageUrl = saveImage(image);
        }

        User user = User.builder()
                .username(req.getUsername())
                .password(passwordEncoder.encode(req.getPassword()))
                .role(Role.SALES_USER)
                .imageUrl(imageUrl)
                .enabled(true)
                .build();

        User saved = userRepository.save(user);
        return mapToResponse(saved);
    }

    public List<UserResponse> getAllSalesUsers() {
        return userRepository.findAll().stream()
                .filter(u -> u.getRole() == Role.SALES_USER)
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public UserResponse updateUserStatus(Long userId, UserStatusRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        user.setEnabled(request.getEnabled());
        User updated = userRepository.save(user);
        return mapToResponse(updated);
    }

    private String saveImage(MultipartFile file) {
        try {
            Path root = Paths.get(uploadDir);
            if (!Files.exists(root)) {
                Files.createDirectories(root);
            }
            String originalExt = StringUtils.getFilenameExtension(file.getOriginalFilename());
            String fileName = UUID.randomUUID() + (originalExt != null ? "." + originalExt : "");
            Path targetPath = root.resolve(fileName).normalize();
            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);
            return "/" + uploadDir + fileName;
        } catch (IOException e) {
            throw new BadRequestException("Failed to store user profile image: " + e.getMessage());
        }
    }

    private UserResponse mapToResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .role(user.getRole().name())
                .imageUrl(user.getImageUrl())
                .enabled(user.isEnabled())
                .build();
    }
}