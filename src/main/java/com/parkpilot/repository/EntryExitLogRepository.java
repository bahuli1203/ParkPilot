package com.parkpilot.repository;

import com.parkpilot.entity.EntryExitLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface EntryExitLogRepository extends JpaRepository<EntryExitLog, Long> {
    List<EntryExitLog> findByReservationId(Long reservationId);
}
