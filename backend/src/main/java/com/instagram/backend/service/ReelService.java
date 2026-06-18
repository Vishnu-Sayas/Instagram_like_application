package com.instagram.backend.service;

import com.instagram.backend.dto.ApiResponse;
import com.instagram.backend.exception.ResourceNotFoundException;
import com.instagram.backend.exception.UnauthorizedException;
import com.instagram.backend.model.Comment;
import com.instagram.backend.model.Reel;
import com.instagram.backend.model.User;
import com.instagram.backend.repository.ReelRepository;
import com.instagram.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class ReelService {

    @Autowired private ReelRepository reelRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private FileStorageService fileStorageService;

    public Reel createReel(String username, String caption, MultipartFile video, String tags, String audioName) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        String videoUrl = fileStorageService.storeFile(video, "reels");
        
        Reel reel = new Reel();
        reel.setUserId(user.getId());
        reel.setUsername(user.getUsername());
        reel.setUserProfilePic(user.getProfilePictureUrl());
        reel.setCaption(caption);
        reel.setVideoUrl(videoUrl);
        reel.setAudioName(audioName);
        
        List<String> tagList = new ArrayList<>();
        if (tags != null && !tags.trim().isEmpty()) {
            for (String tag : tags.split(",")) {
                tagList.add(tag.trim().toLowerCase());
            }
        }
        reel.setTags(tagList);
        
        return reelRepository.save(reel);
    }

    public List<Reel> getReelsFeed(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        if (user.getInterests() != null && !user.getInterests().isEmpty()) {
            List<Reel> interestedReels = reelRepository.findByTagsInOrderByCreatedAtDesc(user.getInterests());
            if (!interestedReels.isEmpty()) {
                return interestedReels;
            }
        }
        return reelRepository.findAllByOrderByCreatedAtDesc();
    }

    public List<Reel> getUserReels(String userId) {
        return reelRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public void incrementViewCount(String reelId) {
        Reel reel = reelRepository.findById(reelId)
                .orElseThrow(() -> new ResourceNotFoundException("Reel not found"));
        reel.setViewCount(reel.getViewCount() + 1);
        reelRepository.save(reel);
    }

    public void deleteReel(String username, String reelId) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Reel reel = reelRepository.findById(reelId)
                .orElseThrow(() -> new ResourceNotFoundException("Reel not found"));
        
        if (!reel.getUserId().equals(user.getId())) {
            throw new UnauthorizedException("Not authorized to delete this reel");
        }
        
        fileStorageService.deleteFile(reel.getVideoUrl());
        reelRepository.delete(reel);
    }

    public ApiResponse toggleLike(String username, String reelId) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Reel reel = reelRepository.findById(reelId)
                .orElseThrow(() -> new ResourceNotFoundException("Reel not found"));
        
        boolean liked = reel.getLikes().contains(user.getId());
        if (liked) {
            reel.getLikes().remove(user.getId());
        } else {
            reel.getLikes().add(user.getId());
        }
        reelRepository.save(reel);
        return new ApiResponse(true, liked ? "Reel unliked" : "Reel liked", !liked);
    }

    public Reel addComment(String username, String reelId, String text) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Reel reel = reelRepository.findById(reelId)
                .orElseThrow(() -> new ResourceNotFoundException("Reel not found"));
        
        Comment comment = new Comment();
        comment.setId(UUID.randomUUID().toString());
        comment.setUserId(user.getId());
        comment.setUsername(user.getUsername());
        comment.setUserProfilePic(user.getProfilePictureUrl());
        comment.setText(text);
        
        reel.getComments().add(comment);
        return reelRepository.save(reel);
    }
}
