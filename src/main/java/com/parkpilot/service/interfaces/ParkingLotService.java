package com.parkpilot.service.interfaces;

import com.parkpilot.dto.ParkingLotRequest;
import com.parkpilot.dto.ParkingLotResponse;
import com.parkpilot.dto.ParkingSlotResponse;
import java.util.List;

public interface ParkingLotService {
    ParkingLotResponse createParkingLot(ParkingLotRequest request);
    ParkingLotResponse updateParkingLot(Long id, ParkingLotRequest request);
    void deleteParkingLot(Long id);
    ParkingLotResponse getParkingLotById(Long id);
    List<ParkingLotResponse> getAllParkingLots();
    List<ParkingLotResponse> searchParkingLots(String query);
    List<ParkingSlotResponse> getSlotsByParkingLotId(Long lotId);
}
