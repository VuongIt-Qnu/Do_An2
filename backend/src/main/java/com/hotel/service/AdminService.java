package com.hotel.service;

import com.hotel.dto.BookingResponse;
import com.hotel.dto.CustomerDTO;
import com.hotel.dto.DashboardStats;
import com.hotel.entity.Booking;
import com.hotel.entity.User;
import com.hotel.repository.BookingRepository;
import com.hotel.repository.RoomRepository;
import com.hotel.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AdminService {

    private final BookingRepository bookingRepository;
    private final RoomRepository roomRepository;
    private final UserRepository userRepository;

    public AdminService(BookingRepository bookingRepository, 
                        RoomRepository roomRepository, 
                        UserRepository userRepository) {
        this.bookingRepository = bookingRepository;
        this.roomRepository = roomRepository;
        this.userRepository = userRepository;
    }

    // --- 1. DASHBOARD STATS ---
    public DashboardStats getStats() {
        DashboardStats stats = new DashboardStats();

        // Số liệu tổng quan
        stats.setTotalBookings(bookingRepository.count());
        stats.setTotalCustomers(userRepository.count());
        
        Double revenue = bookingRepository.calculateTotalRevenue();
        stats.setTotalRevenue(revenue != null ? revenue : 0.0);

        // Thống kê phòng
        long totalRooms = roomRepository.count();
        long rentedRooms = bookingRepository.countActiveBookings(LocalDate.now());
        long maintenanceRooms = 0; // Sau này query theo status nếu cần
        long emptyRooms = totalRooms - rentedRooms - maintenanceRooms;

        stats.setTotalRooms(totalRooms);
        stats.setOccupiedRooms(rentedRooms);
        stats.setAvailableRooms(emptyRooms);
        stats.setMaintenanceRooms(maintenanceRooms);
        stats.setActiveBookings(rentedRooms);

        // Danh sách đơn mới nhất
        List<Booking> recentList = bookingRepository.findTop5ByOrderByCreatedAtDesc();
        List<BookingResponse> recentDTOs = recentList.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
        stats.setRecentBookings(recentDTOs);

        return stats;
    }

    // --- 2. QUẢN LÝ KHÁCH HÀNG (CUSTOMER) ---
    public List<CustomerDTO> getAllCustomers() {
        return userRepository.findAll().stream().map(user -> {
            CustomerDTO dto = new CustomerDTO();
            dto.setId(user.getId());
            dto.setFullName(user.getFullName());
            dto.setEmail(user.getEmail());
            dto.setPhoneNumber(user.getPhoneNumber());
            dto.setPassport(user.getPassport());
            dto.setNationality(user.getNationality());
            dto.setRole(user.getRole());
            dto.setEnabled(user.isEnabled());
            dto.setTags(user.getTags());
            dto.setNotes(user.getNotes());
            try {
                Double total = bookingRepository.sumTotalSpentByEmail(user.getEmail());
                dto.setTotalExpenditure(total != null ? total : 0.0);
            } catch (Exception e) {
                System.err.println("Lỗi tính tiền cho user " + user.getEmail() + ": " + e.getMessage());
                dto.setTotalExpenditure(0.0);
            }
            
            return dto;
        }).collect(Collectors.toList());
    }

    // Lưu khách hàng (Add/Edit)
    public User saveCustomer(User user) {
        // Nếu là edit (có ID), giữ nguyên password cũ nếu không nhập mới
        if (user.getId() != null) {
            userRepository.findById(user.getId()).ifPresent(existingUser -> {
                if (user.getPassword() == null || user.getPassword().isEmpty()) {
                    user.setPassword(existingUser.getPassword());
                }
                // Giữ lại ngày tạo cũ
                user.setCreatedAt(existingUser.getCreatedAt());
            });
        }
        return userRepository.save(user);
    }

    // Xóa khách hàng
    public void deleteCustomer(Long id) {
        if(userRepository.existsById(id)) {
            userRepository.deleteById(id);
        } else {
            throw new RuntimeException("User not found");
        }
    }

    // --- 3. HELPER FUNCTIONS ---
    private BookingResponse mapToResponse(Booking b) {
        BookingResponse response = new BookingResponse();
        response.setId(b.getId());
        response.setRoomId(b.getRoom().getId());
        response.setRoomName(b.getRoom().getName());
        response.setCustomerName(b.getCustomerName());
        response.setCheckIn(b.getCheckIn());
        response.setCheckOut(b.getCheckOut());
        response.setTotalPrice(b.getTotalPrice());
        response.setStatus(b.getStatus());
        return response;
    }
}