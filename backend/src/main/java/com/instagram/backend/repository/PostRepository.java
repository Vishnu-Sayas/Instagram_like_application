package com.instagram.backend.repository;

import com.instagram.backend.model.Post;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PostRepository extends MongoRepository<Post, String> {
    List<Post> findByUserIdOrderByCreatedAtDesc(String userId);
    List<Post> findByUserIdInOrderByCreatedAtDesc(List<String> userIds);
    List<Post> findByTagsInAndIsArchivedFalseOrderByCreatedAtDesc(List<String> tags);
    List<Post> findByIsArchivedFalseOrderByCreatedAtDesc();
    long countByUserId(String userId);
}
