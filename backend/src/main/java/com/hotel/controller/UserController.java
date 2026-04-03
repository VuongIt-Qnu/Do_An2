package com.hotel.controller;

import com.hotel.dto.BookingResponse;
import com.hotel.entity.User;
import com.hotel.repository.UserRepository;
import com.hotel.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
public class UserController {

    private final UserService userService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserController(UserService userService, UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userService = userService;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Lấy thông tin profile của user hiện tại
     */
    @GetMapping("/profile")
    public ResponseEntity<?> getProfile() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String email = authentication.getName();
            
            java.util.Optional<User> optUser = userRepository.findByEmail(email);
            if (optUser.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            User user = optUser.get();

            // Return user info (không return password)
            Map<String, Object> response = new HashMap<>();
            response.put("id", user.getId());
            response.put("fullName", user.getFullName());
            response.put("email", user.getEmail());
            response.put("phoneNumber", user.getPhoneNumber());
            response.put("passport", user.getPassport());
            response.put("nationality", user.getNationality());
            response.put("address", user.getAddress());
            response.put("createdAt", user.getCreatedAt());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }

    /**
     * Update thông tin profile của user
     */
    @PutMapping("/profile")
    public ResponseEntity<?> updateProfile(@RequestBody User userUpdate) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String email = authentication.getName();
            
            java.util.Optional<User> optUser = userRepository.findByEmail(email);
            if (optUser.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            User user = optUser.get();

            // Update chỉ các field được cho phép
            if (userUpdate.getFullName() != null) {
                user.setFullName(userUpdate.getFullName());
            }
            if (userUpdate.getPhoneNumber() != null) {
                user.setPhoneNumber(userUpdate.getPhoneNumber());
            }
            if (userUpdate.getPassport() != null) {
                user.setPassport(userUpdate.getPassport());
            }
            if (userUpdate.getNationality() != null) {
                user.setNationality(userUpdate.getNationality());
            }
            if (userUpdate.getAddress() != null) {
                user.setAddress(userUpdate.getAddress());
            }

            userRepository.save(user);
            return ResponseEntity.ok("Profile updated successfully");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }

    /**
     * Change password của user
     */
    @PostMapping("/change-password")
    public ResponseEntity<?> changePassword(@RequestBody Map<String, String> request) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String email = authentication.getName();
            
            java.util.Optional<User> optUser = userRepository.findByEmail(email);
            if (optUser.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            User user = optUser.get();

            String currentPassword = request.get("currentPassword");
            String newPassword = request.get("newPassword");

            // Verify current password
            if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
                return ResponseEntity.status(401).body("Current password is incorrect");
            }

            if (newPassword == null || newPassword.length() < 6) {
                return ResponseEntity.badRequest().body("New password must be at least 6 characters");
            }

            // Update password
            user.setPassword(passwordEncoder.encode(newPassword));
            userRepository.save(user);

            return ResponseEntity.ok("Password changed successfully");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }

    /**
     * Lấy danh sách booking của user hiện tại
     */
    @GetMapping("/bookings")
    public ResponseEntity<List<BookingResponse>> getMyBookings() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();
        
        List<BookingResponse> bookings = userService.getUserBookings(email);
        return ResponseEntity.ok(bookings);
    }

    /**
     * Lấy chi tiết booking của user
     */
    @GetMapping("/bookings/{id}")
    public ResponseEntity<BookingResponse> getMyBookingDetail(@PathVariable Long id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();
        
        BookingResponse booking = userService.getUserBookingDetail(id, email);
        return ResponseEntity.ok(booking);
    }

    /**
     * Hủy booking của user
     */
    @DeleteMapping("/bookings/{id}/cancel")
    public ResponseEntity<?> cancelBooking(@PathVariable Long id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();
        
        userService.cancelUserBooking(id, email);
        return ResponseEntity.ok("Đơn đặt phòng đã được hủy thành công");
    }
}
