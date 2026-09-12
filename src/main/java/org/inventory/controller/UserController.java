package org.inventory.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.inventory.dto.request.CreateUserRequest;
import org.inventory.dto.request.UserStatusRequest;
import org.inventory.dto.response.UserResponse;
import org.inventory.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@PreAuthorize("hasRole('OWNER')")
public class UserController {

    private final UserService userService;

    @GetMapping
    public ResponseEntity<List<UserResponse>> getAllSalesUsers() {
        return ResponseEntity.ok(userService.getAllSalesUsers());
    }

    @PostMapping(value = "/sales-user", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<UserResponse> createSalesUser(
            @Valid @RequestPart("user") CreateUserRequest request,
            @RequestPart(value = "image", required = false) MultipartFile image
    ) {
        return new ResponseEntity<>(userService.createSalesUser(request, image), HttpStatus.CREATED);
    }

    @PatchMapping("/{userId}/status")
    public ResponseEntity<UserResponse> updateUserStatus(
            @PathVariable Long userId,
            @RequestBody UserStatusRequest request
    ) {
        return ResponseEntity.ok(userService.updateUserStatus(userId, request));
    }
}