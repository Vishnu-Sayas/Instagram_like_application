package com.instagram.backend.service;

import com.instagram.backend.dto.*;
import com.instagram.backend.exception.*;
import com.instagram.backend.model.User;
import com.instagram.backend.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserService {

    @Autowired private UserRepository userRepository;
    @Autowired private PostRepository postRepository;
    @Autowired private FileStorageService fileStorageService;

    public UserResponse getProfile(String username, String currentUsername) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new ResourceNotFoundException("Current user not found"));
        return mapToResponse(user, currentUser);
    }

    public UserResponse getProfileById(String userId, String currentUsername) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new ResourceNotFoundException("Current user not found"));
        return mapToResponse(user, currentUser);
    }

    public UserResponse updateProfile(String username, ProfileUpdateRequest request) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (request.getFullName() != null) user.setFullName(request.getFullName());
        if (request.getBio() != null) user.setBio(request.getBio());
        if (request.getWebsite() != null) user.setWebsite(request.getWebsite());
        if (request.getIsPrivate() != user.isPrivate()) user.setPrivate(request.getIsPrivate());
        if (request.getInterests() != null) user.setInterests(request.getInterests());
        user.setUpdatedAt(LocalDateTime.now());
        return mapToResponse(userRepository.save(user), user);
    }

    public UserResponse updateProfilePicture(String username, MultipartFile file) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (user.getProfilePictureUrl() != null) {
            fileStorageService.deleteFile(user.getProfilePictureUrl());
        }
        String url = fileStorageService.storeFile(file, "profiles");
        user.setProfilePictureUrl(url);
        user.setUpdatedAt(LocalDateTime.now());
        return mapToResponse(userRepository.save(user), user);
    }

    public ApiResponse followUser(String targetUserId, String currentUsername) {
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        User targetUser = userRepository.findById(targetUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Target user not found"));
        if (currentUser.getId().equals(targetUserId)) {
            throw new BadRequestException("You cannot follow yourself");
        }
        if (currentUser.getFollowing().contains(targetUserId)) {
            // Unfollow
            currentUser.getFollowing().remove(targetUserId);
            targetUser.getFollowers().remove(currentUser.getId());
            userRepository.save(currentUser);
            userRepository.save(targetUser);
            return new ApiResponse(true, "Unfollowed successfully");
        } else {
            // Follow
            currentUser.getFollowing().add(targetUserId);
            targetUser.getFollowers().add(currentUser.getId());
            userRepository.save(currentUser);
            userRepository.save(targetUser);
            return new ApiResponse(true, "Followed successfully");
        }
    }

    public List<UserResponse> searchUsers(String query, String currentUsername) {
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return userRepository
                .findByUsernameContainingIgnoreCaseOrFullNameContainingIgnoreCase(query, query)
                .stream()
                .map(u -> mapToResponse(u, currentUser))
                .collect(Collectors.toList());
    }

    public List<UserResponse> getFollowers(String userId, String currentUsername) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new ResourceNotFoundException("Current user not found"));
        return user.getFollowers().stream()
                .map(id -> userRepository.findById(id).orElse(null))
                .filter(u -> u != null)
                .map(u -> mapToResponse(u, currentUser))
                .collect(Collectors.toList());
    }

    public List<UserResponse> getFollowing(String userId, String currentUsername) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new ResourceNotFoundException("Current user not found"));
        return user.getFollowing().stream()
                .map(id -> userRepository.findById(id).orElse(null))
                .filter(u -> u != null)
                .map(u -> mapToResponse(u, currentUser))
                .collect(Collectors.toList());
    }

    private UserResponse mapToResponse(User user, User currentUser) {
        UserResponse res = new UserResponse();
        res.setId(user.getId());
        res.setUsername(user.getUsername());
        res.setEmail(user.getEmail());
        res.setFullName(user.getFullName());
        res.setBio(user.getBio());
        res.setProfilePictureUrl(user.getProfilePictureUrl());
        res.setWebsite(user.getWebsite());
        res.setPrivate(user.isPrivate());
        res.setVerified(user.isVerified());
        res.setFollowersCount(user.getFollowers().size());
        res.setFollowingCount(user.getFollowing().size());
        res.setPostsCount(postRepository.countByUserId(user.getId()));
        res.setFollowing(currentUser.getFollowing().contains(user.getId()));
        res.setInterests(user.getInterests());
        return res;
    }
}
