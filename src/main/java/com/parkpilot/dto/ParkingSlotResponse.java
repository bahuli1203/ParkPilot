package com.parkpilot.dto;

import com.parkpilot.entity.VehicleType;
import com.parkpilot.entity.SlotStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ParkingSlotResponse {
    private Long id;
    private String slotNumber;
    private VehicleType slotType;
    private SlotStatus slotStatus;
    private Long parkingLotId;
}
