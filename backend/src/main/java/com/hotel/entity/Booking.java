// package com.hotel.entity;

// import jakarta.persistence.*;
// import java.time.LocalDateTime;
// import java.time.LocalDate;

// @Entity
// @Table(name = "bookings")
// public class Booking {

//     @Id
//     @GeneratedValue(strategy = GenerationType.IDENTITY)
//     private Long id;

//     // Liên kết với User (người đặt phòng)
//     @ManyToOne(fetch = FetchType.LAZY)
//     @JoinColumn(name = "user_id")
//     private User user;

//     // Các thông tin khách hàng (dùng cho booking từ khách không đăng nhập)
//     @Column(name = "customer_name")
//     private String customerName;

//     @Column(name = "customer_email")
//     private String customerEmail;

//     @Column(name = "customer_phone")
//     private String customerPhone;

//     @ManyToOne(fetch = FetchType.LAZY)
//     @JoinColumn(name = "room_id")
//     private Room room;

//     @Column(name = "check_in")
//     private LocalDate checkIn;

//     @Column(name = "check_out")
//     private LocalDate checkOut;

//     @Column(name = "guests")
//     private Integer guests;

//     @Column(name = "total_price")
//     private Double totalPrice;

//     @Column(name = "status")
//     private String status;   // PENDING / CONFIRMED / CANCELLED

//     @Column(name = "created_at")
//     private LocalDateTime createdAt = LocalDateTime.now();

//     // getter + setter
//     public Long getId() { return id; }
//     public void setId(Long id) { this.id = id; }

//     public User getUser() { return user; }
//     public void setUser(User user) { this.user = user; }

//     public String getCustomerName() { return customerName; }
//     public void setCustomerName(String customerName) { this.customerName = customerName; }

//     public String getCustomerEmail() { return customerEmail; }
//     public void setCustomerEmail(String customerEmail) { this.customerEmail = customerEmail; }

//     public String getCustomerPhone() { return customerPhone; }
//     public void setCustomerPhone(String customerPhone) { this.customerPhone = customerPhone; }

//     public Room getRoom() { return room; }
//     public void setRoom(Room room) { this.room = room; }

//     public LocalDate getCheckIn() { return checkIn; }
//     public void setCheckIn(LocalDate checkIn) { this.checkIn = checkIn; }

//     public LocalDate getCheckOut() { return checkOut; }
//     public void setCheckOut(LocalDate checkOut) { this.checkOut = checkOut; }

//     public Integer getGuests() { return guests; }
//     public void setGuests(Integer guests) { this.guests = guests; }

//     public Double getTotalPrice() { return totalPrice; }
//     public void setTotalPrice(Double totalPrice) { this.totalPrice = totalPrice; }

//     public String getStatus() { return status; }
//     public void setStatus(String status) { this.status = status; }

//     public LocalDateTime getCreatedAt() { return createdAt; }
//     public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
// }
