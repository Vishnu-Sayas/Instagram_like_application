package com.instagram.backend.repository;

import com.instagram.backend.model.Reel;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReelRepository extends MongoRepository<Reel, String> {
    List<Reel> findByUserIdOrderByCreatedAtDesc(String userId);
    List<Reel> findByTagsInOrderByCreatedAtDesc(List<String> tags);
    List<Reel> findAllByOrderByCreatedAtDesc();
    long countByUserId(String userId);
}
