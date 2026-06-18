package com.instagram.backend.repository;

import com.instagram.backend.model.Story;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface StoryRepository extends MongoRepository<Story, String> {
    List<Story> findByUserIdAndExpiresAtAfterOrderByCreatedAtDesc(String userId, LocalDateTime now);
    List<Story> findByUserIdInAndExpiresAtAfterOrderByCreatedAtDesc(List<String> userIds, LocalDateTime now);
    void deleteByExpiresAtBefore(LocalDateTime now);
}
