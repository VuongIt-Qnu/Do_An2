package com.hotel.service;

import com.hotel.dto.BookingRequest;
import com.hotel.dto.BookingResponse;
import com.hotel.entity.Booking;
import com.hotel.entity.Room;
import com.hotel.entity.User;
import com.hotel.repository.BookingRepository;
import com.hotel.repository.RoomRepository;
import com.hotel.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final RoomRepository roomRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;

    public BookingService(BookingRepository bookingRepository, 
                         RoomRepository roomRepository,
                         UserRepository userRepository,
                         EmailService emailService) {
        this.bookingRepository = bookingRepository;
        this.roomRepository = roomRepository;
        this.userRepository = userRepository;
        this.emailService = emailService;
    }

    // --- XỬ LÝ ĐẶT PHÒNG ---
    @Transactional
    public BookingResponse createBooking(BookingRequest request) {
        
        // 1. Validate Ngày tháng
        if (request.getCheckIn() == null || request.getCheckOut() == null) {
            throw new IllegalArgumentException("Ngày check-in và check-out không được để trống");
        }
        // Không cho phép đặt ngày quá khứ
        if (request.getCheckIn().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Ngày check-in không được chọn trong quá khứ");
        }
        // Ngày check-out phải sau check-in
        if (!request.getCheckOut().isAfter(request.getCheckIn())) {
            throw new IllegalArgumentException("Ngày check-out phải sau ngày check-in ít nhất 1 ngày");
        }

        // 2. Tìm phòng trong DB
        Room room = roomRepository.findById(request.getRoomId())
                .orElseThrow(() -> new RuntimeException("Phòng không tồn tại (ID: " + request.getRoomId() + ")"));

        // 3. Kiểm tra xem phòng có bị TRÙNG LỊCH không?
        boolean isRoomBusy = bookingRepository.existsBookingOverlap(
                request.getRoomId(), 
                request.getCheckIn(), 
                request.getCheckOut()
        );

        if (isRoomBusy) {
            throw new RuntimeException("Rất tiếc, phòng này đã có người đặt trong khoảng thời gian bạn chọn.");
        }

        // 4. Tính toán tổng tiền
        long nights = ChronoUnit.DAYS.between(request.getCheckIn(), request.getCheckOut());
        if (nights < 1) nights = 1; 
        
        // Use totalPrice from request if provided, otherwise calculate from room price
        double totalPrice = (request.getTotalPrice() != null && request.getTotalPrice() > 0) 
            ? request.getTotalPrice() 
            : room.getPricePerNight() * nights;

        // 5. Tạo Entity Booking để lưu xuống DB
        Booking booking = new Booking();
        booking.setRoom(room);
        booking.setCustomerName(request.getCustomerName());
        booking.setCustomerEmail(request.getCustomerEmail());
        booking.setCustomerPhone(request.getCustomerPhone());
        booking.setCheckIn(request.getCheckIn());
        booking.setCheckOut(request.getCheckOut());
        booking.setGuests(request.getGuests());
        booking.setTotalPrice(totalPrice);
        booking.setStatus("PENDING");

        // Liên kết user nếu user đã đăng nhập
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated() && !authentication.getName().equals("anonymousUser")) {
            String userEmail = authentication.getName();
            User user = userRepository.findByEmail(userEmail).orElse(null);
            if (user != null) {
                booking.setUser(user);
            }
        }

        // 6. Lưu và trả về kết quả
        Booking savedBooking = bookingRepository.save(booking);
        
        // Gửi email xác nhận booking
        emailService.sendBookingConfirmationEmail(booking.getCustomerEmail(), savedBooking);
        
        return mapToResponse(savedBooking);
    }
    
    // --- CÁC HÀM LẤY DỮ LIỆU (CHO ADMIN) ---

    public List<BookingResponse> getAllBookings() {
        return bookingRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public BookingResponse getBookingById(Long id) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đơn đặt phòng với ID: " + id));
        return mapToResponse(booking);
    }

    /**
     * Admin confirm booking: PENDING → CONFIRMED
     */
    @Transactional
    public void confirmBooking(Long id) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found"));
        
        if (!"PENDING".equals(booking.getStatus())) {
            throw new RuntimeException("Only PENDING bookings can be confirmed");
        }
        
        booking.setStatus("CONFIRMED");
        bookingRepository.save(booking);
    }

    /**
     * Admin cancel booking: PENDING → CANCELLED
     */
    @Transactional
    public void adminCancelBooking(Long id) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found"));
        
        if (!"PENDING".equals(booking.getStatus())) {
            throw new RuntimeException("Only PENDING bookings can be cancelled");
        }
        
        booking.setStatus("CANCELLED");
        bookingRepository.save(booking);
        
        // Gửi email hủy booking
        emailService.sendCancellationEmail(booking.getCustomerEmail(), booking);
    }

    /**
     * Admin mark success: CONFIRMED → SUCCESS (sau khi checkout)
     */
    @Transactional
    public void markBookingSuccess(Long id) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found"));
        
        if (!"CONFIRMED".equals(booking.getStatus())) {
            throw new RuntimeException("Only CONFIRMED bookings can be marked as success");
        }
        
        booking.setStatus("SUCCESS");
        bookingRepository.save(booking);
        
        // Gửi email yêu cầu đánh giá
        emailService.sendRatingRequestEmail(booking.getCustomerEmail(), booking);
    }

    // --- GET BOOKINGS BY USER EMAIL (FOR USER PAGE) ---
    public List<BookingResponse> getBookingsByUserEmail(String email) {
        List<Booking> bookings = bookingRepository.findByUserEmail(email);
        return bookings.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    // --- HÀM MAP TỪ ENTITY SANG DTO ---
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