package com.hotel.repository.jpa;

import com.hotel.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByRoomIdAndCheckInLessThanEqualAndCheckOutGreaterThanEqual(
            Long roomId, LocalDate checkIn, LocalDate checkOut);
}