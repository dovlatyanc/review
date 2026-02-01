package com.example.reviews.controller;

import com.example.reviews.model.Review;
import com.example.reviews.service.ReviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class ReviewController {

    @Autowired
    private ReviewService reviewService;


    @GetMapping("/")
    public String home(Model model, Authentication auth) {
        model.addAttribute("reviews", reviewService.getAllReviews());
        if (auth != null) {
            model.addAttribute("username", auth.getName());
        }
        model.addAttribute("currentPage", "home");
        return "reviews";
    }


    @GetMapping("/search")
    public String search(@RequestParam String q, Model model, Authentication auth) {
        model.addAttribute("reviews", reviewService.searchReviews(q));
        if (auth != null) {
            model.addAttribute("username", auth.getName());
        }
        model.addAttribute("currentPage", "home"); // чтобы не показывалась кнопка "Back"
        return "reviews";
    }


    @GetMapping("/my-reviews")
    public String myReviews(Model model, Authentication auth) {
        if (auth == null) {
            return "redirect:/login";
        }
        model.addAttribute("reviews", reviewService.getOwnReviews(auth.getName()));
        model.addAttribute("username", auth.getName());
        model.addAttribute("currentPage", "my-reviews");
        return "reviews";
    }


    @PostMapping("/")
    public String addReview(@RequestParam String content, Authentication auth) {
        if (auth == null) {
            return "redirect:/login";
        }
        Review review = new Review();
        review.setContent(content);
        reviewService.saveReview(review, auth.getName());
        return "redirect:/";
    }


    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model, Authentication auth) {
        if (auth == null) {
            return "redirect:/login";
        }
        Review review = reviewService.getReviewById(id);
        if (!review.getAuthor().getUsername().equals(auth.getName())) {
            return "redirect:/";
        }
        model.addAttribute("review", review);
        return "edit-review";
    }


    @PostMapping("/edit/{id}")
    public String updateReview(@PathVariable Long id, @RequestParam String content, Authentication auth) {
        if (auth == null) {
            return "redirect:/login";
        }
        Review review = reviewService.getReviewById(id);
        if (!review.getAuthor().getUsername().equals(auth.getName())) {
            return "redirect:/";
        }
        review.setContent(content);
        reviewService.saveReview(review, auth.getName());
        return "redirect:/my-reviews";
    }


    @PostMapping("/delete/{id}")
    public String deleteReview(@PathVariable Long id, Authentication auth) {
        if (auth == null) {
            return "redirect:/login";
        }
        reviewService.deleteOwnReview(id, auth.getName());
        return "redirect:/my-reviews";
    }
}