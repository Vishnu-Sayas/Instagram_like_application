package com.instagram.backend.controller;

import com.instagram.backend.dto.ApiResponse;
import com.instagram.backend.model.Post;
import com.instagram.backend.service.PostService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/posts")
public class PostController {

    @Autowired
    private PostService postService;

    @PostMapping
    public ResponseEntity<Post> createPost(
            @RequestParam("caption") String caption,
            @RequestParam(value = "files", required = false) List<MultipartFile> files,
            @RequestParam(value = "tags", required = false) String tags,
            @RequestParam(value = "location", required = false) String location,
            Authentication auth) {
        return ResponseEntity.ok(postService.createPost(auth.getName(), caption, files, tags, location));
    }

    @GetMapping("/feed")
    public ResponseEntity<List<Post>> getFeed(Authentication auth) {
        return ResponseEntity.ok(postService.getFeed(auth.getName()));
    }

    @GetMapping("/explore")
    public ResponseEntity<List<Post>> getExploreFeed(Authentication auth) {
        return ResponseEntity.ok(postService.getExploreFeed(auth.getName()));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Post>> getUserPosts(@PathVariable String userId) {
        return ResponseEntity.ok(postService.getUserPosts(userId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Post> getPost(@PathVariable String id) {
        return ResponseEntity.ok(postService.getPost(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> deletePost(@PathVariable String id, Authentication auth) {
        postService.deletePost(auth.getName(), id);
        return ResponseEntity.ok(new ApiResponse(true, "Post deleted successfully"));
    }

    @PostMapping("/{id}/like")
    public ResponseEntity<ApiResponse> toggleLike(@PathVariable String id, Authentication auth) {
        return ResponseEntity.ok(postService.toggleLike(auth.getName(), id));
    }

    @PostMapping("/{id}/comment")
    public ResponseEntity<Post> addComment(
            @PathVariable String id,
            @RequestBody Map<String, String> payload,
            Authentication auth) {
        return ResponseEntity.ok(postService.addComment(auth.getName(), id, payload.get("text")));
    }
}
