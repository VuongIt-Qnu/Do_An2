package com.hotel.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "rooms")
public class Room {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Column(name = "room_type")
    private String roomType;

    private int capacity;

    @Column(name = "price_per_night")
    private double pricePerNight;

    private double area;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RoomStatus status = RoomStatus.AVAILABLE;

    @Column(columnDefinition = "TEXT")
    private String amenities;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "main_image_url", columnDefinition = "TEXT")
    private String mainImageUrl;

    private double rating = 5.0;

    private boolean featured;

    // Constructors
    public Room() {}

    // Getters & Setters (giữ nguyên như bạn đã có)
    // ...
}