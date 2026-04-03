package com.hotel.controller;

import com.hotel.dto.ReviewRequest;
import com.hotel.dto.ReviewResponse;
import com.hotel.service.ReviewService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reviews")
@CrossOrigin(origins = "*")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    /**
     * POST /api/reviews - Tạo hoặc cập nhật review
     */
    @PostMapping
    public ResponseEntity<ReviewResponse> createOrUpdateReview(@Valid @RequestBody ReviewRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String userEmail = authentication.getName();

        ReviewResponse response = reviewService.createOrUpdateReview(request, userEmail);
        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/reviews/room/{roomId} - Lấy tất cả review của một phòng
     */
    @GetMapping("/room/{roomId}")
    public ResponseEntity<List<ReviewResponse>> getReviewsByRoom(@PathVariable Long roomId) {
        List<ReviewResponse> reviews = reviewService.getReviewsByRoom(roomId);
        return ResponseEntity.ok(reviews);
    }

    /**
     * GET /api/reviews/my - Lấy review của user hiện tại
     */
    @GetMapping("/my")
    public ResponseEntity<List<ReviewResponse>> getMyReviews() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String userEmail = authentication.getName();

        List<ReviewResponse> reviews = reviewService.getReviewsByUser(userEmail);
        return ResponseEntity.ok(reviews);
    }

    /**
     * GET /api/reviews/latest - Lấy review gần đây nhất
     */
    @GetMapping("/latest")
    public ResponseEntity<List<ReviewResponse>> getLatestReviews() {
        List<ReviewResponse> reviews = reviewService.getLatestReviews();
        return ResponseEntity.ok(reviews);
    }

    /**
     * DELETE /api/reviews/{id} - Xóa review
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteReview(@PathVariable Long id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String userEmail = authentication.getName();

        reviewService.deleteReview(id, userEmail);
        return ResponseEntity.ok("Review đã được xóa thành công");
    }
}
