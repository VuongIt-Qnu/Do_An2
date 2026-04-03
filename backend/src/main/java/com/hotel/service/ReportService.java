package com.hotel.service;

import com.hotel.dto.RevenueDTO;
import com.hotel.repository.BookingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
public class ReportService {

    @Autowired
    private BookingRepository bookingRepository;

    // Helper: Chuyển đổi dữ liệu thô từ SQL sang DTO
    private List<RevenueDTO> mapToDTO(List<Object[]> rawData) {
        List<RevenueDTO> result = new ArrayList<>();
        if (rawData == null || rawData.isEmpty()) return result;

        for (Object[] row : rawData) {
            String label = (String) row[0];
            BigDecimal revenue = BigDecimal.ZERO;

            if (row[1] != null) {
                if (row[1] instanceof BigDecimal) {
                    revenue = (BigDecimal) row[1];
                } else if (row[1] instanceof Number) {
                    revenue = BigDecimal.valueOf(((Number) row[1]).doubleValue());
                }
            }
            result.add(new RevenueDTO(label, revenue));
        }
        return result;
    }

    // Logic chính: Xử lý lọc theo loại và ngày tháng
    public List<RevenueDTO> getRevenueReport(String type, String fromDateStr, String toDateStr) {
        LocalDateTime startDate;
        LocalDateTime endDate;
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        // 1. Xử lý ngày bắt đầu
        if (fromDateStr == null || fromDateStr.isEmpty()) {
            startDate = LocalDateTime.now().minusMonths(12); // Mặc định lấy 1 năm trước
        } else {
            startDate = LocalDate.parse(fromDateStr, formatter).atStartOfDay();
        }

        // 2. Xử lý ngày kết thúc (Lấy cuối ngày 23:59:59)
        if (toDateStr == null || toDateStr.isEmpty()) {
            endDate = LocalDateTime.now();
        } else {
            endDate = LocalDate.parse(toDateStr, formatter).atTime(LocalTime.MAX);
        }

        // 3. Gọi Repository tương ứng
        if ("daily".equals(type)) {
            return mapToDTO(bookingRepository.getDailyRevenue(startDate, endDate));
        } else if ("yearly".equals(type)) {
            return mapToDTO(bookingRepository.getYearlyRevenue(startDate, endDate));
        } else {
            // Mặc định là monthly
            return mapToDTO(bookingRepository.getMonthlyRevenue(startDate, endDate));
        }
    }

    public List<RevenueDTO> getRevenueByRoomType() {
        return bookingRepository.getRevenueByRoomType();
    }
}