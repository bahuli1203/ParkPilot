package com.parkpilot.service.interfaces;

import com.parkpilot.dto.ParkingSlotRequest;
import com.parkpilot.dto.ParkingSlotResponse;

public interface ParkingSlotService {
    ParkingSlotResponse createParkingSlot(Long lotId, ParkingSlotRequest request);
    ParkingSlotResponse updateParkingSlot(Long id, ParkingSlotRequest request);
    void deleteParkingSlot(Long id);
    ParkingSlotResponse getParkingSlotById(Long id);
}
