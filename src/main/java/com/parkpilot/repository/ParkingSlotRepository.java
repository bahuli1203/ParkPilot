package com.parkpilot.repository;

import com.parkpilot.entity.ParkingSlot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ParkingSlotRepository extends JpaRepository<ParkingSlot, Long> {
    List<ParkingSlot> findByParkingLotId(Long parkingLotId);
    Optional<ParkingSlot> findByParkingLotIdAndSlotNumber(Long parkingLotId, String slotNumber);
}
