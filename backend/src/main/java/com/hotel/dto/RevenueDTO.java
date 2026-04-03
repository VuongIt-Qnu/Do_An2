package com.hotel.dto;

import java.math.BigDecimal;

public class RevenueDTO {
    private String timeLabel;
    private BigDecimal revenue;

    // 1. Constructor rỗng (Bắt buộc)
    public RevenueDTO() {
    }

    // 2. Constructor đầy đủ (String, BigDecimal)
    public RevenueDTO(String timeLabel, BigDecimal revenue) {
        this.timeLabel = timeLabel;
        this.revenue = revenue;
    }

    // 3. Constructor xử lý trường hợp Database trả về Double (quan trọng)
    public RevenueDTO(String timeLabel, Double revenue) {
        this.timeLabel = timeLabel;
        this.revenue = BigDecimal.valueOf(revenue != null ? revenue : 0);
    }

    // 4. Constructor xử lý trường hợp Database trả về Long
    public RevenueDTO(String timeLabel, Long revenue) {
        this.timeLabel = timeLabel;
        this.revenue = BigDecimal.valueOf(revenue != null ? revenue : 0);
    }

    // Getters và Setters
    public String getTimeLabel() {
        return timeLabel;
    }

    public void setTimeLabel(String timeLabel) {
        this.timeLabel = timeLabel;
    }

    public BigDecimal getRevenue() {
        return revenue;
    }

    public void setRevenue(BigDecimal revenue) {
        this.revenue = revenue;
    }
}