package com.parkpilot.repository;

import com.parkpilot.entity.Reservation;
import com.parkpilot.entity.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findByUserId(Long userId);
    List<Reservation> findByReservationStatusAndBookingTimeBefore(ReservationStatus status, LocalDateTime time);
    List<Reservation> findByReservationStatusAndStartTimeBefore(ReservationStatus status, LocalDateTime time);
}
