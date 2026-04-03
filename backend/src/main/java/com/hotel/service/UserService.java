package com.hotel.service;

import com.hotel.dto.*;
import com.hotel.entity.Booking;
import com.hotel.entity.User;
import com.hotel.repository.BookingRepository;
import com.hotel.repository.UserRepository;
import com.hotel.util.JwtUtil;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class UserService {
    
    private final UserRepository userRepository;
    private final BookingRepository bookingRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final EmailService emailService;
    
    public UserService(UserRepository userRepository,
        BookingRepository bookingRepository,
        PasswordEncoder passwordEncoder,
        AuthenticationManager authenticationManager,
        JwtUtil jwtUtil,
        EmailService emailService) {
        this.userRepository = userRepository;
        this.bookingRepository = bookingRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
        this.emailService = emailService;
    }
    
    @Transactional
    public AuthResponse register(SignUpRequest signUpRequest) {
        // Check if email already exists
        if (userRepository.existsByEmail(signUpRequest.getEmail())) {
            return new AuthResponse("Email đã được sử dụng", false);
        }

        // Create new user
        User user = new User();
        user.setFullName(signUpRequest.getFullName());
        user.setEmail(signUpRequest.getEmail());
        user.setPhoneNumber(signUpRequest.getPhoneNumber());
        user.setPassword(passwordEncoder.encode(signUpRequest.getPassword()));
        user.setRole("USER");
        user.setEnabled(true);

        userRepository.save(user);

        // Generate JWT token
        String token = jwtUtil.generateToken(user.getEmail());

        return new AuthResponse(
                "Đăng ký thành công",
                token,
                user.getEmail(),
                user.getFullName(),
                user.getRole(),
                true
        );
    }

    public AuthResponse login(LoginRequest loginRequest) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                    loginRequest.getEmail(),
                    loginRequest.getPassword()
                )
            );
            
            SecurityContextHolder.getContext().setAuthentication(authentication);
            
            User user = (User) authentication.getPrincipal();
            
            // Generate JWT token
            String token = jwtUtil.generateToken(user.getEmail());
            
            return new AuthResponse(
                "Đăng nhập thành công",
                token,
                user.getEmail(),
                user.getFullName(),
                user.getRole(),
                true
        );
        } catch (Exception e) {
            return new AuthResponse("Email hoặc mật khẩu không đúng", false);
        }
    }
    
    @Transactional
    public AuthResponse forgotPassword(ForgotPasswordRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElse(null);
        
        if (user == null) {
            // Don't reveal if email exists or not for security
            return new AuthResponse("Nếu email tồn tại, chúng tôi đã gửi link đặt lại mật khẩu", true);
        }
        
        // Generate reset token
        String resetToken = UUID.randomUUID().toString();
        user.setResetToken(resetToken);
        user.setResetTokenExpiry(LocalDateTime.now().plusHours(1)); // Token valid for 1 hour
        
        userRepository.save(user);
        
        // Send email
        emailService.sendPasswordResetEmail(user.getEmail(), resetToken);
        
        return new AuthResponse("Nếu email tồn tại, chúng tôi đã gửi link đặt lại mật khẩu", true);
    }
    
    @Transactional
    public AuthResponse resetPassword(PasswordResetRequest request) {
        User user = userRepository.findByResetToken(request.getToken())
                .orElse(null);
        
        if (user == null) {
            return new AuthResponse("Token không hợp lệ hoặc đã hết hạn", false);
        }
        
        if (user.getResetTokenExpiry() == null || user.getResetTokenExpiry().isBefore(LocalDateTime.now())) {
            return new AuthResponse("Token đã hết hạn", false);
        }
        
        // Update password
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        user.setResetToken(null);
        user.setResetTokenExpiry(null);
        
        userRepository.save(user);
        
        return new AuthResponse("Đặt lại mật khẩu thành công", true);
    }

    /**
     * Lấy danh sách booking của user
     */
    public List<BookingResponse> getUserBookings(String email) {
        List<Booking> bookings = bookingRepository.findByUserEmail(email);
        return bookings.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Lấy chi tiết booking của user (kiểm tra quyền)
     */
    public BookingResponse getUserBookingDetail(Long bookingId, String userEmail) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đơn đặt phòng"));

        // Kiểm tra xem booking này có thuộc về user không
        if (booking.getUser() == null || !booking.getUser().getEmail().equals(userEmail)) {
            throw new RuntimeException("Bạn không có quyền xem đơn đặt phòng này");
        }

        return mapToResponse(booking);
    }

    /**
     * Hủy booking của user
     */
    @Transactional
    public void cancelUserBooking(Long bookingId, String userEmail) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đơn đặt phòng"));

        // Kiểm tra quyền
        if (booking.getUser() == null || !booking.getUser().getEmail().equals(userEmail)) {
            throw new RuntimeException("Bạn không có quyền hủy đơn đặt phòng này");
        }

        // Chỉ cho phép hủy booking ở trạng thái CONFIRMED hoặc PENDING
        if ("CANCELLED".equals(booking.getStatus())) {
            throw new RuntimeException("Đơn đặt phòng đã bị hủy trước đó");
        }

        booking.setStatus("CANCELLED");
        bookingRepository.save(booking);
        
        // 🆕 Gửi email xác nhận hủy booking
        emailService.sendCancellationEmail(booking.getCustomerEmail(), booking);
    }

    /**
     * Map Booking entity sang BookingResponse DTO
     */
    private BookingResponse mapToResponse(Booking b) {
        BookingResponse response = new BookingResponse();
        
        response.setId(b.getId());
        response.setRoomId(b.getRoom().getId());
        response.setRoomName(b.getRoom().getName());
        response.setCustomerName(b.getCustomerName());
        response.setCheckIn(b.getCheckIn());
        response.setCheckOut(b.getCheckOut());
        response.setGuests(b.getGuests());
        response.setTotalPrice(b.getTotalPrice());
        response.setStatus(b.getStatus());
        
        return response;
    }
}

