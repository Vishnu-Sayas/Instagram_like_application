package com.instagram.backend.controller;

import com.instagram.backend.dto.ApiResponse;
import com.instagram.backend.model.Reel;
import com.instagram.backend.service.ReelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reels")
public class ReelController {

    @Autowired
    private ReelService reelService;

    @PostMapping
    public ResponseEntity<Reel> createReel(
            @RequestParam("caption") String caption,
            @RequestParam("video") MultipartFile video,
            @RequestParam(value = "tags", required = false) String tags,
            @RequestParam(value = "audioName", required = false) String audioName,
            Authentication auth) {
        return ResponseEntity.ok(reelService.createReel(auth.getName(), caption, video, tags, audioName));
    }

    @GetMapping("/feed")
    public ResponseEntity<List<Reel>> getReelsFeed(Authentication auth) {
        return ResponseEntity.ok(reelService.getReelsFeed(auth.getName()));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Reel>> getUserReels(@PathVariable String userId) {
        return ResponseEntity.ok(reelService.getUserReels(userId));
    }

    @PostMapping("/{id}/view")
    public ResponseEntity<ApiResponse> incrementViewCount(@PathVariable String id) {
        reelService.incrementViewCount(id);
        return ResponseEntity.ok(new ApiResponse(true, "View count incremented"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> deleteReel(@PathVariable String id, Authentication auth) {
        reelService.deleteReel(auth.getName(), id);
        return ResponseEntity.ok(new ApiResponse(true, "Reel deleted successfully"));
    }

    @PostMapping("/{id}/like")
    public ResponseEntity<ApiResponse> toggleLike(@PathVariable String id, Authentication auth) {
        return ResponseEntity.ok(reelService.toggleLike(auth.getName(), id));
    }

    @PostMapping("/{id}/comment")
    public ResponseEntity<Reel> addComment(
            @PathVariable String id,
            @RequestBody Map<String, String> payload,
            Authentication auth) {
        return ResponseEntity.ok(reelService.addComment(auth.getName(), id, payload.get("text")));
    }
}
