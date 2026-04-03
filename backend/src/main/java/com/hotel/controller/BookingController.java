package com.hotel.controller;

import com.hotel.dto.BookingRequest;
import com.hotel.dto.BookingResponse;
import com.hotel.entity.User;
import com.hotel.service.BookingService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
@CrossOrigin(origins = {"http://localhost:8080", "http://localhost:3000"})
public class BookingController {

    private final BookingService bookingService;

    // Inject Service (Không Inject Repository nữa)
    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping
    public ResponseEntity<?> createBooking(@RequestBody BookingRequest request) {
        try {
            // If user is authenticated, set customer email from security context
            String userEmail = SecurityContextHolder.getContext().getAuthentication().getName();
            if (userEmail != null && !userEmail.equals("anonymousUser")) {
                request.setCustomerEmail(userEmail);
            }
            
            BookingResponse response = bookingService.createBooking(request);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            // Lỗi do input sai (ngày tháng)
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (RuntimeException e) {
            // Lỗi do phòng đã đầy hoặc không tồn tại
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Get bookings của user hiện tại (phải để trước {id})
    @GetMapping("/my-bookings")
    public ResponseEntity<List<BookingResponse>> getMyBookings() {
        try {
            // Lấy email của user từ Security Context
            String userEmail = SecurityContextHolder.getContext().getAuthentication().getName();
            List<BookingResponse> bookings = bookingService.getBookingsByUserEmail(userEmail);
            return ResponseEntity.ok(bookings);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(null);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<BookingResponse> getBooking(@PathVariable Long id) {
        return ResponseEntity.ok(bookingService.getBookingById(id));
    }

    @GetMapping
    public List<BookingResponse> listBookings() {
        return bookingService.getAllBookings();
    }
}