package com.instagram.backend.service;

import com.instagram.backend.dto.ApiResponse;
import com.instagram.backend.exception.ResourceNotFoundException;
import com.instagram.backend.exception.UnauthorizedException;
import com.instagram.backend.model.Comment;
import com.instagram.backend.model.Post;
import com.instagram.backend.model.User;
import com.instagram.backend.repository.PostRepository;
import com.instagram.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class PostService {

    @Autowired private PostRepository postRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private FileStorageService fileStorageService;

    public Post createPost(String username, String caption, List<MultipartFile> files, String tags, String location) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        List<String> mediaUrls = new ArrayList<>();
        String mediaType = "IMAGE";
        if (files != null && !files.isEmpty()) {
            for (MultipartFile file : files) {
                String url = fileStorageService.storeFile(file, "posts");
                mediaUrls.add(url);
                if (file.getContentType() != null && file.getContentType().startsWith("video")) {
                    mediaType = "VIDEO";
                }
            }
            if (mediaUrls.size() > 1 && !mediaType.equals("VIDEO")) {
                mediaType = "CAROUSEL";
            }
        }
        
        Post post = new Post();
        post.setUserId(user.getId());
        post.setUsername(user.getUsername());
        post.setUserProfilePic(user.getProfilePictureUrl());
        post.setCaption(caption);
        post.setMediaUrls(mediaUrls);
        post.setMediaType(mediaType);
        post.setLocation(location);
        
        List<String> tagList = new ArrayList<>();
        if (tags != null && !tags.trim().isEmpty()) {
            for (String tag : tags.split(",")) {
                tagList.add(tag.trim().toLowerCase());
            }
        }
        post.setTags(tagList);
        
        return postRepository.save(post);
    }

    public List<Post> getFeed(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        List<String> targetUserIds = new ArrayList<>(user.getFollowing());
        targetUserIds.add(user.getId()); // Include self posts
        
        return postRepository.findByUserIdInOrderByCreatedAtDesc(targetUserIds);
    }

    public List<Post> getExploreFeed(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        if (user.getInterests() != null && !user.getInterests().isEmpty()) {
            List<Post> interestedPosts = postRepository.findByTagsInAndIsArchivedFalseOrderByCreatedAtDesc(user.getInterests());
            if (!interestedPosts.isEmpty()) {
                 return interestedPosts;
            }
        }
        return postRepository.findByIsArchivedFalseOrderByCreatedAtDesc();
    }

    public List<Post> getUserPosts(String userId) {
        return postRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public Post getPost(String id) {
        return postRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Post not found"));
    }

    public void deletePost(String username, String postId) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Post post = getPost(postId);
        
        if (!post.getUserId().equals(user.getId())) {
            throw new UnauthorizedException("Not authorized to delete this post");
        }
        
        // Delete files
        for (String url : post.getMediaUrls()) {
            fileStorageService.deleteFile(url);
        }
        
        postRepository.delete(post);
    }

    public ApiResponse toggleLike(String username, String postId) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Post post = getPost(postId);
        
        boolean liked = post.getLikes().contains(user.getId());
        if (liked) {
            post.getLikes().remove(user.getId());
        } else {
            post.getLikes().add(user.getId());
        }
        postRepository.save(post);
        return new ApiResponse(true, liked ? "Post unliked" : "Post liked", !liked);
    }

    public Post addComment(String username, String postId, String text) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Post post = getPost(postId);
        
        Comment comment = new Comment();
        comment.setId(UUID.randomUUID().toString());
        comment.setUserId(user.getId());
        comment.setUsername(user.getUsername());
        comment.setUserProfilePic(user.getProfilePictureUrl());
        comment.setText(text);
        
        post.getComments().add(comment);
        return postRepository.save(post);
    }
}
