package com.hotel.dto;

import java.util.List;

public class DashboardStats {
    private long totalBookings;
    private double totalRevenue;
    private long totalCustomers;
    private long totalRooms;
    
    // Các chỉ số phòng hôm nay
    private long availableRooms;
    private long occupiedRooms; // Tương đương activeBookings
    private long activeBookings; // Số khách đang ở hiện tại
    private long maintenanceRooms;

    // Danh sách 5 đơn mới nhất
    private List<BookingResponse> recentBookings;

    public DashboardStats() {}

    // --- GETTERS & SETTERS ---
    public long getTotalBookings() { return totalBookings; }
    public void setTotalBookings(long totalBookings) { this.totalBookings = totalBookings; }

    public double getTotalRevenue() { return totalRevenue; }
    public void setTotalRevenue(double totalRevenue) { this.totalRevenue = totalRevenue; }

    public long getTotalCustomers() { return totalCustomers; }
    public void setTotalCustomers(long totalCustomers) { this.totalCustomers = totalCustomers; }

    public long getTotalRooms() { return totalRooms; }
    public void setTotalRooms(long totalRooms) { this.totalRooms = totalRooms; }

    public long getAvailableRooms() { return availableRooms; }
    public void setAvailableRooms(long availableRooms) { this.availableRooms = availableRooms; }

    public long getOccupiedRooms() { return occupiedRooms; }
    public void setOccupiedRooms(long occupiedRooms) { this.occupiedRooms = occupiedRooms; }

    public long getActiveBookings() { return activeBookings; }
    public void setActiveBookings(long activeBookings) { this.activeBookings = activeBookings; }

    public List<BookingResponse> getRecentBookings() { return recentBookings; }
    public void setRecentBookings(List<BookingResponse> recentBookings) { this.recentBookings = recentBookings; }

    public long getMaintenanceRooms() { return maintenanceRooms; }
    public void setMaintenanceRooms(long maintenanceRooms) { this.maintenanceRooms = maintenanceRooms; }
}