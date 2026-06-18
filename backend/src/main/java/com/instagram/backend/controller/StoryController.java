package com.instagram.backend.controller;

import com.instagram.backend.dto.ApiResponse;
import com.instagram.backend.model.Story;
import com.instagram.backend.service.StoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/stories")
public class StoryController {

    @Autowired
    private StoryService storyService;

    @PostMapping
    public ResponseEntity<Story> createStory(
            @RequestParam(value = "file", required = false) MultipartFile file,
            @RequestParam(value = "text", required = false) String text,
            Authentication auth) {
        return ResponseEntity.ok(storyService.createStory(auth.getName(), file, text));
    }

    @GetMapping("/feed")
    public ResponseEntity<List<Story>> getStoriesFeed(Authentication auth) {
        return ResponseEntity.ok(storyService.getStoriesFeed(auth.getName()));
    }

    @PostMapping("/{id}/view")
    public ResponseEntity<ApiResponse> viewStory(@PathVariable String id, Authentication auth) {
        storyService.viewStory(auth.getName(), id);
        return ResponseEntity.ok(new ApiResponse(true, "Story viewed"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> deleteStory(@PathVariable String id, Authentication auth) {
        storyService.deleteStory(auth.getName(), id);
        return ResponseEntity.ok(new ApiResponse(true, "Story deleted"));
    }
}
