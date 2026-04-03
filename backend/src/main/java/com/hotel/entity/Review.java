// package com.hotel.entity;

// import jakarta.persistence.*;
// import java.time.LocalDateTime;

// @Entity
// @Table(name = "reviews")
// public class Review {

//     @Id
//     @GeneratedValue(strategy = GenerationType.IDENTITY)
//     private Long id;

//     @ManyToOne(fetch = FetchType.LAZY)
//     @JoinColumn(name = "user_id", nullable = false)
//     private User user;

//     @ManyToOne(fetch = FetchType.LAZY)
//     @JoinColumn(name = "room_id", nullable = false)
//     private Room room;

//     @Column(name = "rating", nullable = false)
//     private Integer rating; // 1-5 stars

//     @Column(name = "comment", columnDefinition = "TEXT")
//     private String comment;

//     @Column(name = "created_at", nullable = false)
//     private LocalDateTime createdAt;

//     @Column(name = "updated_at")
//     private LocalDateTime updatedAt;

//     @PrePersist
//     protected void onCreate() {
//         createdAt = LocalDateTime.now();
//         updatedAt = LocalDateTime.now();
//     }

//     @PreUpdate
//     protected void onUpdate() {
//         updatedAt = LocalDateTime.now();
//     }

//     // Constructors
//     public Review() {}

//     public Review(User user, Room room, Integer rating, String comment) {
//         this.user = user;
//         this.room = room;
//         this.rating = rating;
//         this.comment = comment;
//     }

//     // Getters & Setters
//     public Long getId() { return id; }
//     public void setId(Long id) { this.id = id; }

//     public User getUser() { return user; }
//     public void setUser(User user) { this.user = user; }

//     public Room getRoom() { return room; }
//     public void setRoom(Room room) { this.room = room; }

//     public Integer getRating() { return rating; }
//     public void setRating(Integer rating) { this.rating = rating; }

//     public String getComment() { return comment; }
//     public void setComment(String comment) { this.comment = comment; }

//     public LocalDateTime getCreatedAt() { return createdAt; }
//     public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

//     public LocalDateTime getUpdatedAt() { return updatedAt; }
//     public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
// }
