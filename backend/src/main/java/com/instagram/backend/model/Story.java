package com.instagram.backend.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "stories")
public class Story {
    @Id private String id;
    private String userId;
    private String username;
    private String userProfilePic;
    private String mediaUrl;
    private String mediaType;
    private String text;
    private List<String> viewers = new ArrayList<>();
    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime expiresAt = LocalDateTime.now().plusHours(24);

    public Story() {}

    public boolean isExpired() { return LocalDateTime.now().isAfter(expiresAt); }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getUserProfilePic() { return userProfilePic; }
    public void setUserProfilePic(String pic) { this.userProfilePic = pic; }
    public String getMediaUrl() { return mediaUrl; }
    public void setMediaUrl(String mediaUrl) { this.mediaUrl = mediaUrl; }
    public String getMediaType() { return mediaType; }
    public void setMediaType(String mediaType) { this.mediaType = mediaType; }
    public String getText() { return text; }
    public void setText(String text) { this.text = text; }
    public List<String> getViewers() { return viewers; }
    public void setViewers(List<String> viewers) { this.viewers = viewers; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getExpiresAt() { return expiresAt; }
    public void setExpiresAt(LocalDateTime expiresAt) { this.expiresAt = expiresAt; }
}
