package com.example.reviews.repository;

import com.example.reviews.model.Review;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findByAuthorId(Long userId);
    List<Review> findByContentContainingIgnoreCase(String query);
}