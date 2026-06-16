package com.parkpilot.repository;

import com.parkpilot.entity.ParkingLot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ParkingLotRepository extends JpaRepository<ParkingLot, Long> {
    List<ParkingLot> findByCityContainingIgnoreCase(String city);
    List<ParkingLot> findByNameContainingIgnoreCaseOrAddressContainingIgnoreCaseOrCityContainingIgnoreCase(String name, String address, String city);
}
