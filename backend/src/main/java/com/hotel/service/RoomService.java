package com.hotel.service;

import com.hotel.entity.Room;
import com.hotel.entity.RoomStatus;
import com.hotel.repository.BookingRepository; // Import Repo này
import com.hotel.repository.RoomRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class RoomService {

    private final RoomRepository roomRepository;
    private final BookingRepository bookingRepository; // 1. Khai báo biến này

    // 2. Inject vào Constructor (Bắt buộc)
    public RoomService(RoomRepository roomRepository, BookingRepository bookingRepository) {
        this.roomRepository = roomRepository;
        this.bookingRepository = bookingRepository;
    }

    // --- CÁC HÀM TÌM KIẾM ---

    public List<Room> getFeaturedRooms() {
        return roomRepository.findTop4ByFeaturedTrueOrderByRatingDesc();
    }

    // Tìm kiếm cơ bản (User)
    public List<Room> searchRooms(LocalDate checkIn, LocalDate checkOut, Integer guests) {
        int minGuests = (guests != null && guests > 0) ? guests : 1;
        if (checkIn == null || checkOut == null) {
            return roomRepository.findByCapacityGreaterThanEqualOrderByRatingDesc(minGuests);
        }
        return roomRepository.findAvailableRooms(checkIn, checkOut, minGuests);
    }

    // Tìm kiếm nâng cao (Admin)
    public List<Room> filterRooms(String keyword, RoomStatus status, Double minPrice, Double maxPrice) {
        return roomRepository.searchRoomsAdvanced(keyword, status, minPrice, maxPrice);
    }

    public Optional<Room> getRoomById(Long id) {
        return roomRepository.findById(id);
    }

    // --- CÁC HÀM CRUD (Admin) ---

    public Room saveRoom(Room room) {
        return roomRepository.save(room);
    }

    // Xóa phòng an toàn (Khắc phục lỗi bookingRepository)
    public void deleteRoom(Long id) {
        if (!roomRepository.existsById(id)) {
            throw new RuntimeException("Phòng không tồn tại!");
        }

        // Kiểm tra xem phòng có booking nào đang treo không (tránh xóa nhầm)
        // Lưu ý: Logic này gọi hàm existsBookingOverlap mà ta đã viết bên BookingRepository
        // Kiểm tra trong khoảng +/- 1 năm cho chắc ăn
        boolean hasActiveBooking = bookingRepository.existsBookingOverlap(
                id, 
                LocalDate.now().minusDays(1), 
                LocalDate.now().plusYears(1)
        );

        if (hasActiveBooking) {
            throw new RuntimeException("Không thể xóa phòng này vì đang có lịch đặt sắp tới!");
        }

        roomRepository.deleteById(id);
    }
}