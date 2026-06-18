package com.instagram.backend.controller;

import com.instagram.backend.dto.ApiResponse;
import com.instagram.backend.dto.ProfileUpdateRequest;
import com.instagram.backend.dto.UserResponse;
import com.instagram.backend.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping("/profile/{username}")
    public ResponseEntity<UserResponse> getProfile(@PathVariable String username, Authentication auth) {
        return ResponseEntity.ok(userService.getProfile(username, auth.getName()));
    }

    @GetMapping("/id/{userId}")
    public ResponseEntity<UserResponse> getProfileById(@PathVariable String userId, Authentication auth) {
        return ResponseEntity.ok(userService.getProfileById(userId, auth.getName()));
    }

    @PutMapping("/profile")
    public ResponseEntity<UserResponse> updateProfile(@RequestBody ProfileUpdateRequest request, Authentication auth) {
        return ResponseEntity.ok(userService.updateProfile(auth.getName(), request));
    }

    @PostMapping("/profile-picture")
    public ResponseEntity<UserResponse> updateProfilePicture(@RequestParam("file") MultipartFile file, Authentication auth) {
        return ResponseEntity.ok(userService.updateProfilePicture(auth.getName(), file));
    }

    @PostMapping("/follow/{userId}")
    public ResponseEntity<ApiResponse> followUser(@PathVariable String userId, Authentication auth) {
        return ResponseEntity.ok(userService.followUser(userId, auth.getName()));
    }

    @GetMapping("/search")
    public ResponseEntity<List<UserResponse>> searchUsers(@RequestParam String query, Authentication auth) {
        return ResponseEntity.ok(userService.searchUsers(query, auth.getName()));
    }

    @GetMapping("/{userId}/followers")
    public ResponseEntity<List<UserResponse>> getFollowers(@PathVariable String userId, Authentication auth) {
        return ResponseEntity.ok(userService.getFollowers(userId, auth.getName()));
    }

    @GetMapping("/{userId}/following")
    public ResponseEntity<List<UserResponse>> getFollowing(@PathVariable String userId, Authentication auth) {
        return ResponseEntity.ok(userService.getFollowing(userId, auth.getName()));
    }
}
