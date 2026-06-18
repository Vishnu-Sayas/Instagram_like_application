package com.instagram.backend.service;

import com.instagram.backend.exception.ResourceNotFoundException;
import com.instagram.backend.exception.UnauthorizedException;
import com.instagram.backend.model.Story;
import com.instagram.backend.model.User;
import com.instagram.backend.repository.StoryRepository;
import com.instagram.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class StoryService {

    @Autowired private StoryRepository storyRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private FileStorageService fileStorageService;

    public Story createStory(String username, MultipartFile file, String text) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        String mediaUrl = null;
        String mediaType = "TEXT";
        
        if (file != null) {
            mediaUrl = fileStorageService.storeFile(file, "stories");
            mediaType = file.getContentType().startsWith("video") ? "VIDEO" : "IMAGE";
        }
        
        Story story = new Story();
        story.setUserId(user.getId());
        story.setUsername(user.getUsername());
        story.setUserProfilePic(user.getProfilePictureUrl());
        story.setMediaUrl(mediaUrl);
        story.setMediaType(mediaType);
        story.setText(text);
        
        return storyRepository.save(story);
    }

    public List<Story> getStoriesFeed(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        List<String> targetUserIds = new ArrayList<>(user.getFollowing());
        targetUserIds.add(user.getId()); // own stories
        
        return storyRepository.findByUserIdInAndExpiresAtAfterOrderByCreatedAtDesc(targetUserIds, LocalDateTime.now());
    }

    public void viewStory(String username, String storyId) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Story story = storyRepository.findById(storyId)
                .orElseThrow(() -> new ResourceNotFoundException("Story not found"));
        
        if (!story.getViewers().contains(user.getId())) {
            story.getViewers().add(user.getId());
            storyRepository.save(story);
        }
    }

    public void deleteStory(String username, String storyId) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Story story = storyRepository.findById(storyId)
                .orElseThrow(() -> new ResourceNotFoundException("Story not found"));
        
        if (!story.getUserId().equals(user.getId())) {
            throw new UnauthorizedException("Not authorized to delete this story");
        }
        
        if (story.getMediaUrl() != null) {
            fileStorageService.deleteFile(story.getMediaUrl());
        }
        storyRepository.delete(story);
    }

    // Cron job to run every hour to cleanup expired stories (optional)
    @Scheduled(cron = "0 0 * * * *")
    public void cleanupExpiredStories() {
        // Implement logic if you want to hard delete. For now we use the query to filter them out.
    }
}
