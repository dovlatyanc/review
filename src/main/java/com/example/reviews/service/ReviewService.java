package com.example.reviews.service;

import com.example.reviews.model.Review;
import com.example.reviews.model.User;
import com.example.reviews.repository.ReviewRepository;
import com.example.reviews.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Transactional
public class ReviewService {

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private UserRepository userRepository;

    public List<Review> getAllReviews() {
        return reviewRepository.findAll();
    }

    public List<Review> searchReviews(String query) {
        return reviewRepository.findByContentContainingIgnoreCase(query);
    }

    public void saveReview(Review review, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not authenticated"));
        review.setAuthor(user);
        reviewRepository.save(review);
    }

    public void deleteOwnReview(Long reviewId, String username) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new RuntimeException("Review not found"));
        if (!review.getAuthor().getUsername().equals(username)) {
            throw new RuntimeException("Not your review!");
        }
        reviewRepository.delete(review);
    }

    public Review getReviewById(Long id) {
        return reviewRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Review not found"));
    }

    public List<Review> getOwnReviews(String username) {
        User user = userRepository.findByUsername(username).orElse(null);
        if (user == null) return List.of();
        return reviewRepository.findByAuthorId(user.getId());
    }
}