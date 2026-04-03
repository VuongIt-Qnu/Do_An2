package com.hotel.service;

import com.hotel.dto.ReviewRequest;
import com.hotel.dto.ReviewResponse;
import com.hotel.entity.Review;
import com.hotel.entity.Room;
import com.hotel.entity.User;
import com.hotel.repository.ReviewRepository;
import com.hotel.repository.RoomRepository;
import com.hotel.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final RoomRepository roomRepository;
    private final UserRepository userRepository;

    public ReviewService(ReviewRepository reviewRepository, 
                        RoomRepository roomRepository,
                        UserRepository userRepository) {
        this.reviewRepository = reviewRepository;
        this.roomRepository = roomRepository;
        this.userRepository = userRepository;
    }

    /**
     * Tạo hoặc cập nhật review
     */
    @Transactional
    public ReviewResponse createOrUpdateReview(ReviewRequest request, String userEmail) {
        // Tìm user
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User không tồn tại"));

        // Tìm room
        Room room = roomRepository.findById(request.getRoomId())
                .orElseThrow(() -> new RuntimeException("Phòng không tồn tại"));

        // Kiểm tra xem user đã review phòng này chưa
        Review review = reviewRepository.findByUserIdAndRoomId(user.getId(), room.getId())
                .orElse(new Review());

        // Cập nhật review
        review.setUser(user);
        review.setRoom(room);
        review.setRating(request.getRating());
        review.setComment(request.getComment());

        Review savedReview = reviewRepository.save(review);

        // Cập nhật rating trung bình của phòng
        updateRoomAverageRating(room.getId());

        return mapToResponse(savedReview);
    }

    /**
     * Lấy tất cả review của một phòng
     */
    public List<ReviewResponse> getReviewsByRoom(Long roomId) {
        return reviewRepository.findByRoomIdOrderByCreatedAtDesc(roomId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Lấy review của user
     */
    public List<ReviewResponse> getReviewsByUser(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User không tồn tại"));

        return reviewRepository.findByUserIdOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Xóa review
     */
    @Transactional
    public void deleteReview(Long reviewId, String userEmail) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new RuntimeException("Review không tồn tại"));

        // Kiểm tra quyền (chỉ user tạo review hoặc admin mới được xóa)
        if (!review.getUser().getEmail().equals(userEmail)) {
            throw new RuntimeException("Bạn không có quyền xóa review này");
        }

        Long roomId = review.getRoom().getId();
        reviewRepository.deleteById(reviewId);

        // Cập nhật lại rating phòng
        updateRoomAverageRating(roomId);
    }

    /**
     * Cập nhật rating trung bình của phòng
     */
    @Transactional
    public void updateRoomAverageRating(Long roomId) {
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new RuntimeException("Phòng không tồn tại"));

        Double averageRating = reviewRepository.getAverageRatingByRoomId(roomId);
        
        if (averageRating != null) {
            room.setRating(Math.round(averageRating * 10.0) / 10.0); // Làm tròn 1 chữ số thập phân
        } else {
            room.setRating(5.0); // Mặc định 5 sao nếu không có review
        }

        roomRepository.save(room);
    }

    /**
     * Lấy review gần đây nhất
     */
    public List<ReviewResponse> getLatestReviews() {
        return reviewRepository.findTop5ByOrderByCreatedAtDesc()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Map Review entity sang ReviewResponse DTO
     */
    private ReviewResponse mapToResponse(Review review) {
        ReviewResponse response = new ReviewResponse();
        response.setId(review.getId());
        response.setUserId(review.getUser().getId());
        response.setUserName(review.getUser().getFullName());
        response.setRoomId(review.getRoom().getId());
        response.setRating(review.getRating());
        response.setComment(review.getComment());
        response.setCreatedAt(review.getCreatedAt());
        response.setUpdatedAt(review.getUpdatedAt());
        return response;
    }
}
