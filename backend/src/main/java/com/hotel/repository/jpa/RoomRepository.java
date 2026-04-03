package com.hotel.repository.jpa;

import com.hotel.entity.Room;
import com.hotel.entity.RoomStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RoomRepository extends JpaRepository<Room, Long> {
    List<Room> findByStatus(RoomStatus status);
}