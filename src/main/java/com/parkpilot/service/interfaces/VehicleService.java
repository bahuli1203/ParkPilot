package com.parkpilot.service.interfaces;

import com.parkpilot.dto.VehicleRequest;
import com.parkpilot.dto.VehicleResponse;
import java.util.List;

public interface VehicleService {
    VehicleResponse addVehicle(Long userId, VehicleRequest request);
    List<VehicleResponse> getVehiclesByUserId(Long userId);
    void deleteVehicle(Long id);
}
