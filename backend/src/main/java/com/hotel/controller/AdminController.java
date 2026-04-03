package com.hotel.controller;

import com.hotel.dto.BookingResponse;
import com.hotel.dto.CustomerDTO;
import com.hotel.dto.DashboardStats;
import com.hotel.entity.Room;
import com.hotel.entity.User;
import com.hotel.repository.RoomRepository;
import com.hotel.repository.UserRepository;
import com.hotel.service.AdminService;
import com.hotelservice.BookingService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*")
public class AdminController {

    private final AdminService adminService;
    private final RoomRepository roomRepository;
    private final UserRepository userRepository;
    private final BookingService bookingService;
    private final PasswordEncoder passwordEncoder;

    public AdminController(AdminService adminService,
                           RoomRepository roomRepository,
                           UserRepository userRepository,
                           BookingService bookingService,
                           PasswordEncoder passwordEncoder) {
        this.adminService = adminService;
        this.roomRepository = roomRepository;
        this.userRepository = userRepository;
        this.bookingService = bookingService;
        this.passwordEncoder = passwordEncoder;
    }

    // 1. Dashboard Stats
    @GetMapping("/dashboard")
    public ResponseEntity<DashboardStats> getDashboard() {
        return ResponseEntity.ok(adminService.getStats());
    }

    // 2. Quản lý Phòng: Lấy tất cả phòng
    @GetMapping("/rooms")
    public ResponseEntity<List<Room>> getAllRooms() {
        List<Room> rooms = roomRepository.findAll();
        
        if (rooms.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(rooms);
    }

    // 3. Quản lý Khách hàng: Lấy tất cả User (OLD ENDPOINT)
    @GetMapping("/users")
    public ResponseEntity<List<User>> getAllUsers() {
        return ResponseEntity.ok(userRepository.findAll());
    }

    // 3b. Quản lý Khách hàng: Lấy tất cả Customer (NEW ENDPOINT - for frontend)
    @GetMapping("/customers")
    public ResponseEntity<List<CustomerDTO>> getAllCustomers() {
        return ResponseEntity.ok(adminService.getAllCustomers());
    }

    // 3c. Thêm/Cập nhật Customer
    @PostMapping("/customers")
    public ResponseEntity<?> saveCustomer(@RequestBody CustomerDTO dto) {
        try {
            User user = new User();
            
            // Nếu là edit
            if (dto.getId() != null && dto.getId() > 0) {
                User existingUser = userRepository.findById(dto.getId())
                        .orElseThrow(() -> new RuntimeException("User not found"));
                user.setId(existingUser.getId());
                user.setCreatedAt(existingUser.getCreatedAt());
                
                // Nếu password trống, giữ password cũ
                if (dto.getPassword() == null || dto.getPassword().isEmpty()) {
                    user.setPassword(existingUser.getPassword());
                } else {
                    user.setPassword(passwordEncoder.encode(dto.getPassword()));
                }
            } else {
                // Nếu là thêm mới, password bắt buộc
                if (dto.getPassword() == null || dto.getPassword().isEmpty()) {
                    return ResponseEntity.badRequest().body("Password is required for new customer");
                }
                user.setPassword(passwordEncoder.encode(dto.getPassword()));
            }

            user.setFullName(dto.getFullName());
            user.setEmail(dto.getEmail());
            user.setPhoneNumber(dto.getPhoneNumber());
            user.setPassport(dto.getPassport());
            user.setNationality(dto.getNationality());
            user.setRole(dto.getRole() != null ? dto.getRole() : "USER");
            user.setEnabled(dto.isEnabled());
            user.setTags(dto.getTags());
            user.setNotes(dto.getNotes());

            User savedUser = userRepository.save(user);
            
            return ResponseEntity.ok("Customer saved successfully");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }

    // 3d. Xóa Customer
    @DeleteMapping("/customers/{id}")
    public ResponseEntity<?> deleteCustomer(@PathVariable Long id) {
        try {
            if (!userRepository.existsById(id)) {
                return ResponseEntity.notFound().build();
            }
            userRepository.deleteById(id);
            return ResponseEntity.ok("Customer deleted successfully");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }

    // 4. Quản lý Đặt phòng: Lấy tất cả Booking
    @GetMapping("/bookings")
    public ResponseEntity<List<BookingResponse>> getAllBookings() {
        return ResponseEntity.ok(bookingService.getAllBookings());
    }

    // 4b. Xác nhận booking (Admin confirm PENDING → CONFIRMED)
    @PutMapping("/bookings/{id}/confirm")
    public ResponseEntity<?> confirmBooking(@PathVariable Long id) {
        try {
            bookingService.confirmBooking(id);
            return ResponseEntity.ok("Booking confirmed");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }

    // 4c. Hủy booking (Admin cancel PENDING → CANCELLED)
    @PutMapping("/bookings/{id}/cancel")
    public ResponseEntity<?> adminCancelBooking(@PathVariable Long id) {
        try {
            bookingService.adminCancelBooking(id);
            return ResponseEntity.ok("Booking cancelled");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }

    // 4d. Đánh dấu booking thành công (Admin mark CONFIRMED → SUCCESS)
    @PutMapping("/bookings/{id}/success")
    public ResponseEntity<?> markBookingSuccess(@PathVariable Long id) {
        try {
            bookingService.markBookingSuccess(id);
            return ResponseEntity.ok("Booking marked as success");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }
}