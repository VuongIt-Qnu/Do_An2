package com.hotel.controller;

import com.hotel.dto.RevenueDTO;
import com.hotel.service.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    @Autowired
    private ReportService reportService;

    // API lấy doanh thu (hỗ trợ filter)
    // URL: /api/reports/revenue?type=daily&from=2024-01-01&to=2024-01-31
    @GetMapping("/revenue")
    public ResponseEntity<List<RevenueDTO>> getRevenue(
            @RequestParam(defaultValue = "monthly") String type,
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to) {
        
        List<RevenueDTO> data = reportService.getRevenueReport(type, from, to);
        return ResponseEntity.ok(data);
    }

    // API lấy tỷ trọng loại phòng
    @GetMapping("/revenue/room-type")
    public ResponseEntity<List<RevenueDTO>> getRevenueByRoomType() {
        return ResponseEntity.ok(reportService.getRevenueByRoomType());
    }
}